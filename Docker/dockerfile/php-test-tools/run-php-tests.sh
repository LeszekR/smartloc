#!/bin/bash
set -e

# ------------------------------------------------------------------------------
# wait for postgres and database
WAIT_FOR_DB_CMD="php ${WORKSPACE}/SmartLoc/src/php/ci/is_db_ready.php"
. /usr/local/bin/wait-for-postgres.sh

# ------------------------------------------------------------------------------
# set workspace location for this run
sed -i "s|WORKSP|${WORKSPACE}|g" /phpunit.xml

# ------------------------------------------------------------------------------
# run tests
CMD="/root/.composer/vendor/bin/$@"
exec "${CMD[@]}"