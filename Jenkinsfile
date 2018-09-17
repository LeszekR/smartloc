#!/usr/bin/env groovy
pipeline {
    agent any

    // *************************************************************************
    stages {
        // =====================================================================
        stage('Build') {
            parallel {                
                // -------------------------------------------------------------
                stage ('Build JS integration') {
                    steps {
                        dir ('Docker/compose/js_integration') {                            
                            // Too keep concurrent builds separate docker-compose.yml must use different 
                            // names for containers and networks in separate builds.
                            // Change of network name cannot be achieved from within docker-compose.yml (version 3.7) 
                            // since the network name is fixed there.
                            // Hence the placeholder is replaced here with actual name of the network:
                            sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" docker-compose.override.yml'                            
                            sh 'docker-compose up --no-start'
                        }
                    }
                }
                // -------------------------------------------------------------
                stage ('Build JS unit') {
                    steps {
                        dir ('Docker/compose/js_unit') {
                            sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" docker-compose.override.yml'
                            sh 'docker-compose up --no-start'
                        }
                    }
                }
                // -------------------------------------------------------------
                stage ('Build PHP unit') {
                    steps {
                        dir ('Docker/compose/php_unit') {
                            sh 'sed -i "s/BUILD/${BUILD_NUMBER}/g" docker-compose.override.yml'
                            sh 'docker-compose up --no-start'
                        }
                    }
                }
            }
        }
        // =====================================================================
        stage('Test') {
            parallel {
                
                // -------------------------------------------------------------
                stage ('Test JS integration') {
                    steps {
                        dir ('Docker/compose/js_integration') {
                            sh 'docker-compose run nodetest run_tests.sh cypress run'
                        }
                    }
                }                                                         

                // -------------------------------------------------------------
                stage ('Test JS & PHP unit') {
                    parallel { 
                        // -----------------------------------------------------
                        stage ('Test JS unit') {                            
                            steps {
                                dir ('Docker/compose/js_unit') {
                                    sh 'docker-compose run nodetest run_tests.sh karma start karma.conf.ci.js'
                                }
                            }
                        }
                        // -----------------------------------------------------
                        stage ('Test PHP unit') {                            
                            steps {
                                dir ('Docker/compose/php_unit') {
                                    sh 'docker-compose run smartloc run_tests.sh phpunit'
                                }
                            }
                        }
                    }
                }
            }
        }    
    }    

    // *************************************************************************
    post {
        always {
            dir ('Docker/compose/js_integration') {
                sh 'docker-compose down'
            }
            dir ('Docker/compose/js_unit') {
                sh 'docker-compose down'
            }
            dir ('Docker/compose/php_unit') {
                sh 'docker-compose down'
            }
            script {
                junit 'SmartLoc/test/test_reports/**/*.xml'   
                sh 'docker volume prune -f'

                //                mail bcc: '', 
                //                    to: 'zarzur@wp.pl', cc: '', replyTo: '', 
                //                    subject: 'Jenkins report',
                //                    body: "This is automatic mail, do not reply. Repo: laptop-leszka, build: ${BUILD_TAG} **> GREEN"
            }
        }
        //        failure {
        //            mail bcc: '', 
        //                to: 'zarzur@wp.pl', cc: '', replyTo: '', 
        //                subject: 'Jenkins report',
        //                body: "This is automatic mail, do not reply. Repo: laptop-leszka, build: ${BUILD_TAG} **> RED"
        //        }
    }
}