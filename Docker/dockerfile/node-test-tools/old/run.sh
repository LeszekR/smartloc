#!/bin/bash

: WORKSPACE="${WORKSPACE:=/mnt/jenkins_workspace}"
cd "${WORKSPACE}"/SmartLoc;

TESTING_CMD_AND_ARGS="$@"

/node_modules/.bin/$@;
