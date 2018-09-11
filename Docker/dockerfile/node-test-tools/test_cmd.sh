#!/bin/bash

: WORKSPACE="${WORKSPACE:=/mnt/jenkins_workspace}"
cd "${WORKSPACE}"/SmartLoc;

CMD="/node_modules/.bin/$@"

${CMD[@]}
