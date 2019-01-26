#!/bin/bash

#cp -f /mnt/jenkins_workspace/SmartLoc_TruckAndroid/build.gradle /home/gradle/persistent/dependencies/root/build.gradle
#cp -f /mnt/jenkins_workspace/SmartLoc_TruckAndroid/app/build.gradle /home/gradle/persistent/dependencies/app/build.gradle

#rsync -qrupEAXtm --delete --force /mnt/jenkins_workspace/SmartLoc_TruckAndroid/build /home/gradle/persistent/build/root/build/
#rsync -qrupEAXtm --delete --force /mnt/jenkins_workspace/SmartLoc_TruckAndroid/app/build /home/gradle/persistent/build/app/build/

# dependencies comparator
function compareDeps() {

}

# create disposable container to check current dependencies

# subtract dependencies from both build.gradle files

# compare build-app.gradle with new one

# compare build.gradle with new one

# if dependencies have not changed - exit

# if dependencies have changed 
# run zarzur/gradle-base

# IN ZARZUR/GRADLE-BASE: copy new dependencies to /dependencies
# IN ZARZUR/GRADLE-BASE: remove local.properties (host android-sdk address)
# IN ZARZUR/GRADLE-BASE: run "gradle assembleDebug"

# tag zarzur/gradle as zarzur/gradle-<current date>
# commit zarzur/gradle-base as zarzur/gradle


exit 0