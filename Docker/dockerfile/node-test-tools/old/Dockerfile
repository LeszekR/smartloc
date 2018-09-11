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
# Section added by: Leszek Rudnicki

# Buiding preconditions: 
#   - copy package.json and package-lock.json form {ROOT}/SmartLoc to {ROOT}/Docker/node-test-tools
#   - the script that keeps the container runnig (not closing) in file 'open' must be in {ROOT}/Docker/node-test-tools

# Lock tools suite with versions as in original package.json.
# Then in 'docker-entrypoint.sh': 
#   1. check whether the mounted project's devDeps match the ones recorded here in the image
#   2. => if they match   -> run the image
#   3. => if they don't   -> abort runnig the image and log|echo message 
ARG LOCAL_PACKAGE_DIR=/var/source_packages
VOLUME $LOCAL_PACKAGE_DIR
COPY package.json ${LOCAL_PACKAGE_DIR}/package.json
COPY package-lock.json ${LOCAL_PACKAGE_DIR}/package-lock.json

# add here entrypoint checking versions of installed deps => and stopping run if versions differ from current
#COPY docker-entrypoint.sh /usr/local/bin/
#RUN ln -s usr/local/bin/docker-entrypoint.sh / # backwards compat
#ENTRYPOINT ["docker-entrypoint.sh"]

# copy run file, which will keep the container running if called as run cmd: ./run
COPY run_tests.sh /usr/local/bin/run_tests.sh
RUN chmod +rx /usr/local/bin/run_tests.sh

# install testing tools as in package.json
COPY package.json /package.json
COPY package-lock.json /package-lock.json
ENV npm_config_loglevel=warn
RUN npm install
RUN node_modules/.bin/cypress verify
RUN node_modules/.bin/cypress --version

# this will keep it alive and open for you to explore
CMD ["tail", "-f", "/dev/null"]

# End of added section
#--------------------------------------------------------------------------------------------------------

# original command from docker-pulled cypress Dockerfile
#CMD ["node_modules/.bin/cypress", "run"]
