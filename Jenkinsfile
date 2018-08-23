pipeline {
  agent any
  stages {
    stage('Test') {
      steps {
        echo 'Test jenkins pipeline'
        timestamps() {
          echo 'Timestamp task?'
        }

        sh 'npm --prefix SmartLoc/ test'
      }
    }
  }
}