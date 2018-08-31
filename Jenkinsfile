#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            agent {
                docker {
                    alwaysPull false
                    image 'zarzur/node-testools:latest'
                }
            }
            steps {
                echo 'Wykonanie testow - pierwszy i drugi'
                sh 'pwd'
                sh 'cd ./SmartLoc'
                sh 'echo $(pwd)'
                sh 'pwd'
                sh 'echo $(ls)'
                sh '/node_modules/.bin/cypress run '
            }
        }
    }
}