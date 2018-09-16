FROM ubuntu:16.04
MAINTAINER Alexander Schenkel <alex@alexi.ch>

VOLUME ["/var/www/html", "/var/www/phpinfo", "/var/www/smartloc"]

RUN apt-get update && \
    apt-get dist-upgrade -y && \
    apt-get install -y \
      apache2 \
      php7.0 \
      php7.0-cli \
      libapache2-mod-php7.0 \
      php-apcu \
      php-xdebug \
      php7.0-gd \
      php7.0-json \
      php7.0-ldap \
      php7.0-mbstring \
      php7.0-mysql \
      php7.0-pgsql \
      php7.0-sqlite3 \
      php7.0-xml \
      php7.0-xsl \
      php7.0-zip \
      php7.0-soap \
      php7.0-opcache \
      composer \
#-------------------------------------------------------------------------------
# Section added by: Leszek Rudnicki
# dodatkowe dla smartloc
#      openssl \
#      libssh2-1 php-ssh2\
      php7.0-curl \
      php7.0-intl \
      php7.0-mcrypt \
      php7.0-pdo-pgsql \
      curl

# Buiding preconditions: 
#   - copy composer.json and composer.lock form {ROOT}/SmartLoc to {ROOT}/Docker/node-test-tools
#   - the script that keeps the container runnig (not closing) in file 'open' must be in {ROOT}/Docker/node-test-tools

# Lock tools suite with versions as in original composer.json.
# Then in 'docker-entrypoint.sh': 
#   1. check whether the mounted project's devDeps match the ones recorded here in the image
#   2. => if they match   -> run the image
#   3. => if they don't   -> print warning and install updated deps
ARG LOCAL_PACKAGE_DIR=/var/source_packages
VOLUME $LOCAL_PACKAGE_DIR
COPY composer.json ${LOCAL_PACKAGE_DIR}/composer.json
COPY composer.lock ${LOCAL_PACKAGE_DIR}/composer.lock

# IMPORTANT! Remove '^' from versions.
# This way rebuild of the image will never change versions.
# Version update (through docker build) should be performed always when you
# update dependencies in SmartLoc. Remember to remove '^' when putting new
# versions here.
RUN composer global require \
    phpunit/phpunit:6

# add 'smartloc' to www servers
COPY apache_default /etc/apache2/sites-available/000-default.conf
COPY phpinfo.php /var/www/phpinfo/phpinfo.php
RUN chmod +rx /var/www/phpinfo/phpinfo.php

# copy running scripts
ARG SCRIPT_DIR="/usr/local/bin"
COPY docker-entrypoint.sh "${SCRIPT_DIR}"/
COPY run_tests.sh "${SCRIPT_DIR}"/
RUN chown $(whoami) "${SCRIPT_DIR}"/docker-entrypoint.sh "${SCRIPT_DIR}"/run_tests.sh \
    && chmod +x "${SCRIPT_DIR}"/docker-entrypoint.sh "${SCRIPT_DIR}"/run_tests.sh \
    && ln -s "${SCRIPT_DIR}"/docker-entrypoint.sh /docker-entrypoint.sh \
    && ln -s "${SCRIPT_DIR}"/run_tests.sh /run_tests.sh

# create configuration of global run for phpunit with sources in ${WORKSPACE}
COPY docker-phpunit.xml /phpunit.xml
COPY docker-bootstrap.php /bootstrap.php
RUN chmod +r /phpunit.xml /bootstrap.php

# Turn off the frienly warning from apache on start
RUN printf "\n\n# ================================\nServerName localhost\n" >> /etc/apache2/apache2.conf

ENTRYPOINT ["docker-entrypoint.sh"]

LABEL '2018-09-16 apache-php with PHPUnit ready to run from /'

# End of added section
#-------------------------------------------------------------------------------

RUN a2enmod rewrite

EXPOSE 80
EXPOSE 443

#CMD ["/usr/local/bin/run"]
