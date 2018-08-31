#!/usr/bin/env groovy
pipeline {
//    agent {
//        docker {
//            image 'alpine:3.8'
//        }
//    }
    stages {
        stage('Test') {
            agent {
                docker {
                    image 'zarzur/node-testools'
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