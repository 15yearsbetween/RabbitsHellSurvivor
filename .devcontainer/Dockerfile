FROM gradle:8.14.3-jdk21 AS gradle
FROM eclipse-temurin:21-jdk-jammy

ENV DEBIAN_FRONTEND=noninteractive
RUN apt-get update && apt-get install -y --no-install-recommends \
    git openssh-client curl unzip zip ca-certificates bash xauth x11-utils mesa-utils \
    libgl1 libgl1-mesa-dri libglx-mesa0 libegl1 libglu1-mesa \
    libx11-6 libxext6 libxrender1 libxrandr2 libxcursor1 libxi6 \
    libxinerama1 libxxf86vm1 libxtst6 libasound2 libasound2-plugins \
    libpulse0 pulseaudio-utils libopenal1 fontconfig fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*
COPY --from=gradle /opt/gradle /opt/gradle
ENV GRADLE_HOME=/opt/gradle
ENV PATH="/opt/gradle/bin:${PATH}"
RUN groupadd --gid 1000 vscode \
    && useradd --uid 1000 --gid vscode --create-home --shell /bin/bash vscode \
    && mkdir -p /home/vscode/.gradle \
    && chown -R vscode:vscode /home/vscode
USER vscode
WORKDIR /workspace
CMD ["sleep", "infinity"]
