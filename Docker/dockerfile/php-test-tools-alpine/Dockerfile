FROM alpine:3.8

LABEL maintainer="Jorge Arco <jorge.arcoma@gmail.com>"

RUN apk update && apk add -U \
    tini \
    php7 \
    php7-dev \
    php7-common \
    php7-apcu \
    php7-bcmath \
    php7-xmlwriter \
    php7-ctype \
    php7-curl \
    php7-exif \
    php7-iconv \
    php7-intl \
    php7-json \
    php7-mbstring \
    php7-opcache \
    php7-openssl \
    php7-pcntl \
    php7-pdo \
#    php7-mysqlnd \
#    php7-pdo_mysql \
    php7-pdo_pgsql \
    php7-pdo_sqlite \
    php7-gd \
    php7-phar \
    php7-posix \
    php7-session \
    php7-xml \
    php7-simplexml \
    php7-mcrypt \
    php7-xsl \
    php7-zip \
    php7-zlib \
    php7-dom \
    php7-redis \
    php7-fpm \
    php7-tokenizer \
    composer \
    \
    && rm -rf /var/cache/apk/*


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
ARG LOCAL_PACKAGE_DIR=/var/source_packages
VOLUME $LOCAL_PACKAGE_DIR
COPY composer.json ${LOCAL_PACKAGE_DIR}/composer.json
COPY composer.lock ${LOCAL_PACKAGE_DIR}/composer.lock

## add 'smartloc' to www servers
#COPY apache_default /etc/apache2/sites-available/000-default.conf
#COPY phpinfo.php /var/www/phpinfo/phpinfo.php

# copy running scripts
ARG SCRIPT_DIR="/usr/local/bin"
COPY docker-entrypoint.sh "${SCRIPT_DIR}"/
COPY run_tests.sh "${SCRIPT_DIR}"/

# create configuration of global run for phpunit with sources in ${WORKSPACE}
COPY docker-phpunit.xml /phpunit.xml
COPY docker-bootstrap.php /bootstrap.php

# prepare everything to run
#RUN chmod +rx /var/www/phpinfo/phpinfo.php \
#    && chmod +x "${SCRIPT_DIR}"/docker-entrypoint.sh "${SCRIPT_DIR}"/run_tests.sh \
#    && chmod +r /phpunit.xml /bootstrap.php
#    # Turn off the frienly warning from apache on start
#    && printf "\n\n# ================================\nServerName localhost\n" >> /etc/apache2/apache2.conf
RUN chmod +x "${SCRIPT_DIR}"/docker-entrypoint.sh "${SCRIPT_DIR}"/run_tests.sh \
    && chmod +r /phpunit.xml /bootstrap.php

ENTRYPOINT ["docker-entrypoint.sh"]

#EXPOSE 80
#EXPOSE 443
