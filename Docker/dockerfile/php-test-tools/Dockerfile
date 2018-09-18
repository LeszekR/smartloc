FROM ubuntu:16.04

RUN apt-get update && \
#    apt-get dist-upgrade -y && \
    apt-get install -y \
#      apache2 \
      php7.0 \
      php7.0-cli \
#      libapache2-mod-php7.0 \
#      php-apcu \
#      php-xdebug \
      php7.0-gd \
      php7.0-json \
      php7.0-ldap \
      php7.0-mbstring \
#      php7.0-mysql \
      php7.0-pgsql \
#      php7.0-sqlite3 \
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
      php7.0-pdo-pgsql 
#      curl

# Building preconditions: 
#   - copy composer.json and composer.lock form ~/SmartLoc to ~/Docker/apache-php7

# IMPORTANT! Remove '^' from versions.
# This way rebuild of the image will never change versions.
# Version update (through docker build) should be performed always when you
# update dependencies in SmartLoc by puttning new versions in Dockerfile and
# rebuild of the image (do not install-commit since it will unnecessarily 
# increase the number of layers in the image).
RUN composer global require \
    phpunit/phpunit:6

# Lock tools suite with versions as in original composer.json.
# Then in 'docker-entrypoint.sh': 
#   1. check whether the mounted project's devDeps match the ones recorded here in the image
#   2. => if they match   -> run the image
#   3. => if they don't   -> print warning and install updated deps and run the image afterwards
ARG LOCAL_PACKAGE_DIR="/var/source_packages"
VOLUME "$LOCAL_PACKAGE_DIR"
COPY composer.json "${LOCAL_PACKAGE_DIR}"/composer.json
COPY composer.lock "${LOCAL_PACKAGE_DIR}"/composer.lock

# create configuration of global run for phpunit with sources in ${WORKSPACE}
COPY docker-phpunit.xml /phpunit.xml
COPY docker-bootstrap.php /bootstrap.php

# copy scripts which will run tests
ARG SCRIPT_DIR="/usr/local/bin"
COPY docker-entrypoint.sh "${SCRIPT_DIR}"/
COPY wait-for-postgres.sh "${SCRIPT_DIR}"/
COPY run-php-tests.sh "${SCRIPT_DIR}"/

# prepare everything to run
RUN chmod +x \
    "${SCRIPT_DIR}"/docker-entrypoint.sh \
    "${SCRIPT_DIR}"/wait-for-postgres.sh \
    "${SCRIPT_DIR}"/run-php-tests.sh \
    \
    && chmod +r /phpunit.xml /bootstrap.php

## add 'smartloc' to www servers
#COPY apache_default /etc/apache2/sites-available/000-default.conf
#COPY phpinfo.php /var/www/phpinfo/phpinfo.php

## Turn off the frienly warning from apache on start
#RUN chmod +rx /var/www/phpinfo/phpinfo.php \
#    && printf "\n\n# ================================\nServerName localhost\n" >> /etc/apache2/apache2.conf

ENTRYPOINT ["docker-entrypoint.sh"]

# this will keep it alive and open for you to explore
CMD ["tail", "-f", "/dev/null"]

# End of added section
#-------------------------------------------------------------------------------

#RUN a2enmod rewrite
#
#EXPOSE 80
#EXPOSE 443

#CMD ["/usr/local/bin/run"]
