#!/bin/bash

: WORKSPACE="${WORKSPACE:=/mnt/src}"

cd "${WORKSPACE}"/SmartLoc;
/node_modules/.bin/cypress run;

tail -f /dev/null;