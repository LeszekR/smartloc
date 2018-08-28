#!/usr/bin/env groovy
pipeline {
  agent {
    docker {
      image '8.11.4-alpine'
    }

  }
  stages {
    stage('Test') {
      steps {
        echo 'Przejscie do folderu WebApp: SmartLoc'
        sh 'cd ./SmartLoc'
        echo 'Wykonanie testow'
        sh 'node ./rozne/jenkinsTest.js'
      }
    }
  }
}