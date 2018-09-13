#!/bin/bash

# COMPOSE_VERSION=1.22.0;

#apk add --update --no-cache \
#    python \
#    py-pip \
#  && pip install --no-cache-dir docker-compose==$COMPOSE_VERSION \
#  && rm -rf /var/cache/apk/*

apk update \
  && apk upgrade --no-cache docker \
  && apk add --no-cache python py-pip \
  && pip install --no-cache-dir docker-compose \
  && rm -rf /var/cache/apk/*

