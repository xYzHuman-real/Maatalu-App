# Stage 1: Build Maatalu Android APK and execute JVM + Robolectric test suite
FROM eclipse-temurin:21-jdk-jammy AS builder

ENV ANDROID_SDK_ROOT=/opt/android-sdk
ENV ANDROID_HOME=/opt/android-sdk
ENV GRADLE_VERSION=9.3.1
ENV GRADLE_HOME=/opt/gradle/gradle-${GRADLE_VERSION}
ENV PATH=${GRADLE_HOME}/bin:${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin:${ANDROID_SDK_ROOT}/platform-tools:${PATH}

# Install build prerequisites, Gradle 9.3.1, and Android SDK Command-Line Tools
RUN apt-get update && apt-get install -y --no-install-recommends \
        ca-certificates \
        curl \
        unzip \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p /opt/gradle ${ANDROID_SDK_ROOT}/cmdline-tools \
    && curl -fsSL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o /tmp/gradle.zip \
    && unzip -q /tmp/gradle.zip -d /opt/gradle \
    && rm /tmp/gradle.zip \
    && curl -fsSL "https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip" -o /tmp/cmdline-tools.zip \
    && unzip -q /tmp/cmdline-tools.zip -d ${ANDROID_SDK_ROOT}/cmdline-tools \
    && mv ${ANDROID_SDK_ROOT}/cmdline-tools/cmdline-tools ${ANDROID_SDK_ROOT}/cmdline-tools/latest \
    && rm /tmp/cmdline-tools.zip \
    && yes | sdkmanager --licenses > /dev/null \
    && sdkmanager --install "platform-tools" "platforms;android-36" "platforms;android-36.1" "build-tools;36.0.0"

WORKDIR /workspace
COPY . /workspace

# Generate a standard debug keystore in the disposable builder image if one is absent.
# This key is for debug APK signing only, not a production release.
RUN if [ ! -f debug.keystore ]; then \
        keytool -genkeypair -v -keystore debug.keystore -storepass android -alias androiddebugkey \
        -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"; \
    fi

# Run unit & Robolectric tests and assemble the debug APK
RUN gradle --no-daemon --no-configuration-cache :app:testDebugUnitTest :app:assembleDebug

# Stage 2: Serve freshly compiled APK, HTML test report, and Reviewer Portal
FROM nginx:1.27-alpine AS runtime

COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
COPY docker/index.html /usr/share/nginx/html/index.html
COPY --from=builder /workspace/app/build/outputs/apk/debug/app-debug.apk /usr/share/nginx/html/maatalu-debug.apk
COPY --from=builder /workspace/app/build/reports/tests/testDebugUnitTest /usr/share/nginx/html/test-report

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=5s --start-period=5s --retries=3 \
    CMD wget -qO- http://127.0.0.1:80/health || exit 1
