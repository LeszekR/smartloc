#!/bin/bash

: WORKSPACE="${WORKSPACE:=/mnt/jenkins_workspace}"
cd "${WORKSPACE}"/SmartLoc;

npm run $1;
