#!/usr/bin/env groovy
pipeline {
    agent none
    stages {
        stage('Test') {
            agent any
            //            agent {
            //                docker {
            //                    alwaysPull false
            //                    image 'zarzur/node-testools:latest'
            //                }
            //            }
            //            steps {
            //                parallel teksty: {
            //                    wrap([$class: 'TimestamperBuildWrapper']) {
            //                        withEnv(['TEXT_1=Macierek Chwinia', 'MONIO=Stefania BUŁA-RAK' ]) {
            //                            echo "$TEXT_1"
            //                            echo "${MONIO}"                        
            //                        }
            //                    }
            //                }, 
            //                duzoRoznychRzeczy: {
            steps {                
                dir ('SmartLoc') {
                    script {
                        step([$class: 'DockerComposeBuilder', 
                                dockerComposeFile: 'docker-compose.yml', 
                                option: [
                                    $class: 'ExecuteCommandInsideContainer', 
                                    command: 'up', 
                                    index: 1, 
                                    privilegedMode: false, 
                                    service: 'dockomp', 
                                    workDir: ''], 
                                useCustomDockerComposeFile: false])                        
                    }
                }
                v        }
            //                failFast: false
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
    
