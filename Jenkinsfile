#!/usr/bin/env groovy
pipeline {
    agent any

    // =========================================================================
    stages {
        stage('Test') {
            parallel {
                
                // -------------------------------------------------------------
                stage ('JS integration') {
                    steps {
                        dir ('Docker/compose/js_integration') {
                            sh 'docker-compose up'
                            sh 'docker-compose down'
//                            script {
//                                // parallel step id for containers and network
//                                def parall_file = 'ci-names-jsunit.yml'
//                                 def cmd = 'up --no-recreate --remove-orphans'
//                               
//                                def dc_files = "-f docker-compose.yml -f ci-volume.yml -f " + parall_file
//                            
//                                // Too keep concurrent builds separate docker-compose.yml must 
//                                // connect to network created for this build.
//                                // This cannot be achieved from within docker-compose.yml (version 3.7) 
//                                // since the network name is fixed there.
//                                // Hence the placeholder is replaced here with actual name of the network:
//                                sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" ' + parall_file
//                    
//                                // Run tests
//                                sh "docker-compose " + dc_files + " " + cmd  
//                            
//                                // Clean up
//                                // sh "docker-compose " + dc_files + " down"  
//                            }
                        }
                    }
                }                                                         

                // -------------------------------------------------------------
                stage ('JS unit') {
                    steps {
                        dir ('Docker/compose/js_unit') {
                            sh 'docker-compose up'
                            sh 'docker-compose down'
//                            script {
//                                def parall_file = 'ci-names-jsint.yml'
//                                 def cmd = 'up --no-recreate --remove-orphans'
//                               
//                                def dc_files = "-f docker-compose.yml -f ci-volume.yml -f " + parall_file 
//                                sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" ' + parall_file
//                                sh "docker-compose " + dc_files + " " + cmd  
//                                // sh "docker-compose " + dc_files + " down"  
//                            }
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
                sh 'docker volume prune -f'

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