#!/bin/bash

# ------------------------------------------------------------------------------
# wait for postgres and database
WAIT_FOR_DB_CMD="curl -s http://smartloc/php/ci/is_db_ready.php"
. /usr/local/bin/wait-for-postgres.sh

# ------------------------------------------------------------------------------
# run tests
cd "${WORKSPACE}"/SmartLoc;
CMD="/node_modules/.bin/$@"
${CMD[@]}
