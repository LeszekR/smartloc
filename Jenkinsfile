#!/usr/bin/env groovy
pipeline {
    agent none
    stages {
        stage ('Local SCM Checkout') {
            agent any
            steps {
                checkout scm
                echo 'Repo pobrane'
            }
        }
        stage('Test') {
            agent {
                docker {
                    alwaysPull false
                    image 'zarzur/node-testools:latest'
                }
            }
            steps {
                parallel tekstyMaile: {
                    // teksty
                    echo 'TESKSTY I MAILE'
                    withEnv(['TEXT_1=ziutek', 'MONIO=kiszka' ]) {
                        echo "$TEXT_1"
                        echo "${MONIO}"
                        
                    }
                }, duzoRoznychRzeczy: {
                    echo 'TU SIE NIE UDA'
                    echo 'Wykonanie testow - ZACZYNAM'

                    wrap([$class: 'TimestamperBuildWrapper']) {
                        echo '"WRAP" timestamping'
                        writeFile file: 'build/write-file-test.txt', text: 'Krótka historyjka krwawego starcia'
                        echo 'koniec wrapa'
                    }
    
                    sh 'pwd'
                    dir ('SmartLoc') {
                        sh 'pwd'
                        sh '/node_modules/.bin/cypress run '
                        sh 'make check || true' 
                    }
                },
                failFast: false
            }
        }
    }
    
    post {
        always {
            echo 'post:always: KONIEC TESTU'
            
            junit '**/build/test-reports/*.xml'
            
            // maile
            mail bcc: '', 
                body: 'Test maila multi address', 
                cc: 'zarzur@wp.pl,leszek.rudnicki@rudniccy-magetra.pl', 
                from: 'Jenkins', 
                replyTo: '', 
                subject: 'Jenkins mail'            
        }
        failure {
            mail bcc: '', body: 'Test maila single address', cc: '', from: 'Jenkins', replyTo: '', subject: 'Jenkins mail', to: 'zarzur@wp.pl'
        }
    }
}