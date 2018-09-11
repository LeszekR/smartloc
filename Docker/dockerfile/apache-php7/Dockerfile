FROM ubuntu:16.04
MAINTAINER Alexander Schenkel <alex@alexi.ch>

VOLUME ["/var/www/html"]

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
# dodatkowe dla smartloc
#      openssl \
#      libssh2-1 php-ssh2\
      php7.0-curl \
      php7.0-intl \
      php7.0-mcrypt \
      php7.0-pdo-pgsql

COPY apache_default /etc/apache2/sites-available/000-default.conf
COPY phpinfo.php /var/www/phpinfo/phpinfo.php
COPY run /usr/local/bin/run
RUN chmod +x /usr/local/bin/run
RUN a2enmod rewrite

# Turn off the frienly warning from apache on start
RUN printf "\n\n# ================================\nServerName localhost\n" >> /etc/apache2/apache2.conf

EXPOSE 80
EXPOSE 443

CMD ["/usr/local/bin/run"]