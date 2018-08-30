#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            agent {
                docker {
                    image 'zarzur/node-testools'
                }
            }
            steps {
                echo 'Wykonanie testow - pierwszy i drugi'
                sh 'echo $(pwd)'
                sh 'cd ./SmartLoc'
                sh 'node_modules/.bin/cypress run '
            }
        }
    }
}