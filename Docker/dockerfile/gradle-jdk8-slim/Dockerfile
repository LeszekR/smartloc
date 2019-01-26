FROM openjdk:8-jdk-slim

CMD ["gradle"]

ENV GRADLE_VERSION 4.10.2
ARG GRADLE_DOWNLOAD_SHA256=b49c6da1b2cb67a0caf6c7480630b51c70a11ca2016ff2f555eaeda863143a29
#ENV GRADLE_VERSION 4.6
#ARG GRADLE_DOWNLOAD_SHA256=98bd5fd2b30e070517e03c51cbb32beee3e2ee1a84003a5a5d748996d4b1b915

ENV GRADLE_HOME /opt/gradle

RUN apt-get update \
	&& apt-get install -y --no-install-recommends \
		unzip \
		wget \
                rsync \
	&& rm -rf /var/lib/apt/lists/*

RUN set -o errexit -o nounset \
	&& echo "Downloading Gradle" \
	&& wget --no-verbose --output-document=gradle.zip "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" \
	\
	&& echo "Checking download hash" \
	&& echo "${GRADLE_DOWNLOAD_SHA256} *gradle.zip" | sha256sum --check - \
	\
	&& echo "Installing Gradle" \
	&& unzip gradle.zip \
	&& rm gradle.zip \
	&& mv "gradle-${GRADLE_VERSION}" "${GRADLE_HOME}/" \
	&& ln --symbolic "${GRADLE_HOME}/bin/gradle" /usr/bin/gradle \
	\
	&& echo "Adding gradle user and group" \
	&& groupadd --system --gid 1000 gradle \
	&& useradd --system --gid gradle --uid 1000 --shell /bin/bash --create-home gradle \
	&& mkdir /home/gradle/.gradle \
	&& chown --recursive gradle:gradle /home/gradle \
	\
	&& echo "Symlinking root Gradle cache to gradle Gradle cache" \
	&& ln -s /home/gradle/.gradle /root/.gradle

# ==============================================================================
# This is where both build.gradle files from their original locations will be
# copied to this image.
# 
# All the dependencies have to be installed here to quicken up start of this 
# container.
#
# At every run the image the deps should be compared with current ones - if they have
# changed new ones should be installed the containier should replace the old one.
#
# If no script to perform the following exists then to create final gradle image:
# 1. run this image with SmartLoc sources and android_home mounted 
# 2. copy for future reference:
#   - ../SmartLoc_TruckAndroid/build.gradle to /dependencies/root-build.gradle
#   - ../SmartLoc_TruckAndroid/app/build.gradle to /dependencies/app-build.gradle
# 3. run "gradle assembleDebug" to install all dependencies in /home/gradle/.gradle/
# 4. commit this container as zarzur/gradle (tag previous one first to sth else)
#
#USER root
#RUN mkdir /dependencies /dependencies/app /dependencies/root /android-sdk \
#    && chown gradle -R /dependencies /android-sdk
VOLUME "/android-sdk"

ENV ANDROID_HOME /android-sdk
# ==============================================================================

# Create Gradle directory
USER gradle
#VOLUME "/home/gradle/.gradle"
WORKDIR /home/gradle

RUN set -o errexit -o nounset \
	&& echo "Testing Gradle installation" \
	&& gradle --version