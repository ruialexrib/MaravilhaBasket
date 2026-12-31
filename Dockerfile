# syntax=docker/dockerfile:1@sha256:572cebbc2b15e6f84c077742952674889cb63cd5e9b80abdffcbe587b6f19183
FROM node:24-bookworm-slim@sha256:57701ab7c5e907b8a28c043c4ae5dad66156fc2016bc05602f07d688cf2c0202 AS node
FROM eclipse-temurin:21-jdk-noble@sha256:94b1944cddd1829ecf6adec6f7b0dd9eb8727320d91309cf053ee9429baf5630
COPY --from=node /usr/local/bin/node /usr/local/bin/node
ENV ANDROID_HOME=/opt/android-sdk
RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates curl unzip zip libstdc++6 zlib1g libgcc-s1 libatomic1 \
    && rm -rf /var/lib/apt/lists/*
# Official Android SDK files for Linux x86-64.
RUN set -eu; cd /tmp; \
    curl -fsSL --retry 4 https://dl.google.com/android/repository/build-tools_r35_linux.zip -o tools.zip; \
    curl -fsSL --retry 4 https://dl.google.com/android/repository/platform-35_r02.zip -o platform.zip; \
    echo 'bd3a4966912eb8b30ed0d00b0cda6b6543b949d5ffe00bea54c04c81e1561d88  tools.zip' | sha256sum -c -; \
    echo '0988cacad01b38a18a47bac14a0695f246bc76c1b06c0eeb8eb0dc825ab0c8e0  platform.zip' | sha256sum -c -; \
    mkdir -p "$ANDROID_HOME/build-tools" "$ANDROID_HOME/platforms"; \
    unzip -q tools.zip; mv android-15 "$ANDROID_HOME/build-tools/35.0.0"; \
    unzip -q platform.zip -d "$ANDROID_HOME/platforms"; rm tools.zip platform.zip; \
    "$ANDROID_HOME/build-tools/35.0.0/aapt" version; node --version; javac -version
# Decode retail barcodes locally with ZXing Core (Apache-2.0).
RUN curl -fsSL --retry 4 https://repo.maven.apache.org/maven2/com/google/zxing/core/3.5.4/core-3.5.4.jar -o /opt/zxing.jar && echo '71de5d89341b5fcf5dd89da7f44e84d825d0e084cdf3ec77c9abe26b0f0ceb13  /opt/zxing.jar' | sha256sum -c -
ENV ZXING_JAR=/opt/zxing.jar
COPY scripts/fcm.lock scripts/fcm.sh /opt/
RUN bash /opt/fcm.sh
WORKDIR /app
COPY android/ android/
COPY tests/ tests/
COPY servidor/ servidor/
COPY scripts/ scripts/
COPY build.sh ./
ENTRYPOINT ["bash","scripts/run.sh"]
CMD ["debug"]
