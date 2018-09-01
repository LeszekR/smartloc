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
                parallel teksty: {
                    echo 'CRON => ZACZYNAM teksty ponownie'

                    withEnv(['TEXT_1=Macierek Chwinia', 'MONIO=Stefania BUŁA-RAK' ]) {
                        echo "$TEXT_1"
                        echo "${MONIO}"
                        
                    }
                }, 
                duzoRoznychRzeczy: {
                    echo 'CRON => DUŻO RZECZY'
 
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
                    mail bcc: '', body: 'Test 2', cc: '', from: 'zarzur@wp.pl', replyTo: 'leszek.rudnicki@rudniccy-magetra.pl', subject: 'Jenkins trial mail', to: 'zarzur@wp.pl'
                    mail bcc: '', body: 'Test maila single address - contains "from"', cc: '', from: 'zarzur@wp.pl', replyTo: '', subject: 'Jenkins mail single-from', to: 'zarzur@wp.pl'
                    mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
                }
            }
        }
    }    
}