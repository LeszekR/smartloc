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
                sh 'cd SmartLoc'
                sh 'pwd'
                sh 'ls'
                sh '/node_modules/.bin/cypress run '
            }
        }
    }
}