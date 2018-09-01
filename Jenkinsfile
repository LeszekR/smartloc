#!/usr/bin/env groovy
pipeline {
    agent none
    stages {
        stage('Test') {
            agent {
                docker {
                    alwaysPull false
                    image 'zarzur/node-testools:latest'
                }
            }
            steps {
                parallel tekstyMaile: {
                    echo 'TESKSTY I MAILE'
                    echo 'ZACZYNAM teksty'

                    withEnv(['TEXT_1=Macierek Gęsty', 'MONIO=Stefania BUŁA' ]) {
                        echo "$TEXT_1"
                        echo "${MONIO}"
                        
                    }
                }, 
                duzoRoznychRzeczy: {
                    echo 'DUŻO RZECZY'
                    echo 'ZACZYNAM jeszcze raz'

                    wrap([$class: 'TimestamperBuildWrapper']) {
                        echo '"WRAP" timestamping'
                        writeFile file: 'build/write-file-test.txt', text: 'Krótka historyjka krwawego starcia'
                        echo 'koniec wrapa'
    
                        sh 'pwd'
                        dir ('SmartLoc') {
                            sh 'pwd'
                            sh '/node_modules/.bin/cypress run '
                            sh 'make check || true' 
                        }
                    }
                },
                failFast: false
            }
            post {
                always {
                    echo 'post:always: KONIEC TESTU'
                    
                    junit '**/build/test-reports/*.xml'
                    
                    // maile
                    echo 'Wysyłam maile zawsze'
                        mail bcc: '', 
                        body: 'Test maila multi address', 
                        cc: 'zarzur@wp.pl,leszek.rudnicki@rudniccy-magetra.pl', 
                        from: 'zarzur@wp.pl', 
                        replyTo: 'zarzur@wp.pl', 
                        subject: 'Jenkins mail multi'            
                }
                failure {
                    echo 'Wysyłam maile po porażce'
                    mail bcc: '', body: 'Test maila single address - contains "from"', cc: '', from: 'zarzur@wp.pl', replyTo: '', subject: 'Jenkins mail single-from', to: 'zarzur@wp.pl'
                    mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
                }
            }
        }
    }    
}