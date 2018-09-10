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
                        dir ('SmartLoc') {
                            // Too keep concurrent builds separate docker-compose.yml must 
                            // connect to network created for this build.
                            // This cannot be achieved from within docker-compose.yml (version 3.7) 
                            // since the network name is fixed there.
                            // Hence the placeholder is replaced here with actual name of the network:
                            sh 'sed -i "s/local/${BUILD_NUMBER}-jsint/g" docker-comps-override.yml'                
                    
                            // Second compose file replaces workspace address for Jenkins run
                            sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml up -d'  
                            sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml down'  
                        }
                    }
                }                                                         

                // -------------------------------------------------------------
                stage ('JS unit tests') {
                    steps {
                        dir ('SmartLoc') {
                            sh 'sed -i "s/local/${BUILD_NUMBER}-jsunit/g" docker-comps-override.yml'                
                            sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml up -d'  
                            sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml down'  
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