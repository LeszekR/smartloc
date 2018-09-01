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
                    wrap([$class: 'TimestamperBuildWrapper']) {
                        withEnv(['TEXT_1=Macierek Chwinia', 'MONIO=Stefania BUŁA-RAK' ]) {
                            echo "$TEXT_1"
                            echo "${MONIO}"                        
                        }
                    }
                }, 
                duzoRoznychRzeczy: {
                    dir ('SmartLoc') {
                        script {
//                            sh '/node_modules/.bin/cypress run || true'
                            sh '/node_modules/.bin/cypress run'
                        }
                    }
                },
                failFast: false
            }
            post {
                always {
                    echo 'JUnit always'
                    junit '**/build/test-reports/*.xml'
                    
                    echo 'Wysyłam maile grupie zawsze'
                    mail bcc: '', 
                    body: 'Test maila multi address', 
                    cc: 'zarzur@wp.pl,leszek.rudnicki@rudniccy-magetra.pl', 
                    from: 'zarzur@wp.pl', 
                    replyTo: 'zarzur@wp.pl', 
                    subject: 'Jenkins mail multi'            
                }
                failure {
                    echo 'JUnit porażka'
                    junit '**/build/test-reports/*.xml'
                    echo 'Wysyłam mail autorowi po porażce'
                    mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
                }
            }
        }
    }    
}