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
                    echo 'ZACZYNAM teksty ponownie'

                    withEnv(['TEXT_1=Macierek Chwinia', 'MONIO=Stefania BUŁA-RAK' ]) {
                        echo "$TEXT_1"
                        echo "${MONIO}"
                        
                    }
                }, 
                duzoRoznychRzeczy: {
                    echo 'DUŻO RZECZY'
 
                    echo 'Przed wrapem'
                    wrap([$class: 'TimestamperBuildWrapper']) {
                        echo 'Wewnatrz wrapa'
                        
                        sh 'echo `pwd`'
                        dir ('SmartLoc') {
                            sh 'echo `pwd`'
                            
                            script {
                                echo 'SKRYPT początek'
                                def zmienna = 153
                                echo "zmienna w SKRYPCIE to: $zmienna"
                                echo 'SKRYPT koniec'
                            }
//                            sh '/node_modules/.bin/cypress run '
                            sh 'make check || true' 
                        }
                    }
                },
                failFast: false
            }
            post {
                always {
                    echo 'post:always: ZAWSZE NA KONIEC TESTU'
                    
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
                    echo 'post:failure GDY PORAŻKA'
                    
                    echo 'JUnit w akcji'
                    junit '**/build/test-reports/*.xml'
                    echo 'Wysyłam maile po porażce'
                    mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
                }
            }
        }
    }    
}