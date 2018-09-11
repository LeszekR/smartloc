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
                            
                            // Too keep concurrent builds separate docker-compose.yml must 
                            // connect to network created for this build.
                            // This cannot be achieved from within docker-compose.yml (version 3.7) 
                            // since the network name is fixed there.
                            // Hence the placeholder is replaced here with actual name of the network:
                            sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" docker-compose.override.yml'
                            
                            sh 'docker-compose run nodetest /usr/local/bin/run.sh cypress:run'
                            sh 'docker-compose down'
                        }
                    }
                }                                                         

                // -------------------------------------------------------------
                stage ('JS unit') {
                    steps {
                        dir ('Docker/compose/js_unit') {
                            sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" docker-compose.override.yml'
                            sh 'docker-compose run nodetest /usr/local/bin/run.sh karma:ci'
                            sh 'docker-compose down'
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