FROM cypress/base:8

ARG FIREFOX_VERSION=57.0.2

USER root

RUN node --version
RUN echo "force new chrome here"

# install Chromebrowser
RUN \
  wget -q -O - https://dl-ssl.google.com/linux/linux_signing_key.pub | apt-key add - && \
  echo "deb http://dl.google.com/linux/chrome/deb/ stable main" > /etc/apt/sources.list.d/google.list && \
  apt-get update && \
  apt-get install -y dbus-x11 google-chrome-stable && \
  rm -rf /var/lib/apt/lists/*

# "fake" dbus address to prevent errors
# https://github.com/SeleniumHQ/docker-selenium/issues/87
ENV DBUS_SESSION_BUS_ADDRESS=/dev/null

# install Firefox browser
RUN wget --no-verbose -O /tmp/firefox.tar.bz2 https://download-installer.cdn.mozilla.net/pub/firefox/releases/$FIREFOX_VERSION/linux-x86_64/en-US/firefox-$FIREFOX_VERSION.tar.bz2 \
  && tar -C /opt -xjf /tmp/firefox.tar.bz2 \
  && rm /tmp/firefox.tar.bz2 \
  && ln -fs /opt/firefox/firefox /usr/bin/firefox

# Add zip utility - it comes in very handy
RUN apt-get update && apt-get install -y zip

# versions of local tools
RUN node -v
RUN npm -v
RUN yarn -v
RUN google-chrome --version
RUN firefox --version
RUN zip --version
RUN git --version

# a few environment variables to make NPM installs easier
# good colors for most applications
ENV TERM xterm
# avoid million NPM install messages
ENV npm_config_loglevel warn
# allow installing when the main user is root
ENV npm_config_unsafe_perm true


#--------------------------------------------------------------------------------------------------------
# Buiding preconditions: 
#   - this Dockerfile must be built from {PROJECT ROOT}/Docker 
#   - running script put in file 'run' must be in {PROJECT ROOT}/Docker
#   - the project itself must be in {PROJECT ROOT}/SmartLoc
#
# Lock tools suite with versions as in original package.json.
# Then in 'run' script called in final command do:
#
#  starting the image with 'image run ...'
#   1. mount SmartLoc dir from the source
#
#  in the 'run' script which will be called from the image in 'CMD'
#   2. check whether the mounted project's devDeps match the ones recorded here in the image
#   3. if they match   -> run the image
#   4. if they don't   -> abort runnig the image and log|echo message 

ARG HOST_DOCKER_DIR=.
ARG HOST_PACKAGE_DIR=.
ARG LOCAL_PACKAGE_DIR=/var/source_packages

VOLUME $LOCAL_PACKAGE_DIR

COPY ${HOST_PACKAGE_DIR}/package.json ${LOCAL_PACKAGE_DIR}/package.json
COPY ${HOST_PACKAGE_DIR}/package-lock.json ${LOCAL_PACKAGE_DIR}/package-lock.json
#RUN  echo;echo "SmartLoc DevDeps in package.json: ";cat ${HOST_PACKAGE_DIR}/package.json;echo;

# install testing tools as in package.json
COPY ${HOST_PACKAGE_DIR}/package.json /package.json
COPY ${HOST_PACKAGE_DIR}/package-lock.json /package-lock.json

ENV npm_config_loglevel=warn
RUN npm install

#RUN node_modules/.bin/cypress verify
#RUN node_modules/.bin/cypress --version


# prepare running node-operated tools
RUN PATH=$PATH:node_modules/.bin

# prepare running smartloc tests
ARG RUN_DIR=/usr/local/bin
ARG RUN_FILE=${RUN_DIR}/run_smartloc
RUN PATH=$PATH:$RUN_DIR
COPY ${HOST_DOCKER_DIR}/run $RUN_FILE
RUN chmod +x $RUN_FILE

CMD [$RUN_FILE]
#CMD ["tail", "-f", "/dev/null"]
#--------------------------------------------------------------------------------------------------------

# CMD ["node_modules/.bin/cypress", "run"]
