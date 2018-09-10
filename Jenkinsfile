#!/usr/bin/env groovy
pipeline {
    agent any

    // =========================================================================
    stages {
        stage('Test') {
            parallel {
                
                // -------------------------------------------------------------
                stage ('JS integration tests') {
                    steps {
                        dir ('SmartLoc/Docker/compose') {
                            script {
                                // parallel step id for containers and network
                                def parall = 'jsunit'
                                def cmd = 'up'
                                
                                def dcfiles = "-f docker-compose.yml -f ci-volume.yml -f ci-names-" + parall + ".yml"
                            
                                // Too keep concurrent builds separate docker-compose.yml must 
                                // connect to network created for this build.
                                // This cannot be achieved from within docker-compose.yml (version 3.7) 
                                // since the network name is fixed there.
                                // Hence the placeholder is replaced here with actual name of the network:
                                sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" ci-names-' + parall + '.yml'                
                    
                                // Run tests
                                sh "docker-compose " + dcfiles + " " + cmd + " -d"  
                            
                                // Clean up
                                sh "docker-compose " + dcfiles + " down"  
                            }
                        }
                    }
                }                                                         

                // -------------------------------------------------------------
                stage ('JS unit tests') {
                    steps {
                        dir ('SmartLoc/Docker/compose') {
                            script {                                
                                def parall = 'jsint'
                                def cmd = 'up'
                                
                                def dcfiles = "-f docker-compose.yml -f ci-volume.yml -f ci-names-" + parall + ".yml"
                                sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" ci-names-' + parall + '.yml'                
                                sh "docker-compose " + dcfiles + " " + cmd + " -d"  
                                sh "docker-compose " + dcfiles + " down"  
                            }
                        }
                    }
                }
            }
        }    
    }    

    // =========================================================================
    post {
        always {
            script {
                junit '**/test_reports/**/*.xml'            
                
                //                mail bcc: '', 
                //                    to: 'zarzur@wp.pl', cc: '', replyTo: '', 
                //                    subject: 'Jenkins report',
                //                    body: "This is automatic mail, do not reply. Repo: laptop-leszka, build: ${BUILD_TAG} ==> GREEN"
            }
        }
        //        failure {
        //            mail bcc: '', 
        //                to: 'zarzur@wp.pl', cc: '', replyTo: '', 
        //                subject: 'Jenkins report',
        //                body: "This is automatic mail, do not reply. Repo: laptop-leszka, build: ${BUILD_TAG} ==> RED"
        //        }
    }
}