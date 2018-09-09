#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            parallel {
                
                stage ('JS unit tests') {
                    steps {
                        dir ('SmartLoc') {
                            // Docker network allows for custom (not docker-created) network aliases. That makes it possible
                            // for php to use the same config (file with db creds) for dev machine and jenkins container,
                            // both connect to apache server: 'smartloc'
                            sh 'if [ -z "$(docker network ls -f name=${BUILD_TAG} -q)" ]; then docker network create ${BUILD_TAG}; fi;'
                    
                            // Too keep concurrent builds separate docker-compose.yml must connect to network created for this build.
                            // This cannot be achieved from within docker-compose.yml (version 3.7) since network name is fixed there.
                            // Hence the placeholder inside is replaced here with actual name of the network:
                            sh 'sed -i "s/..placeholder../${BUILD_TAG}/g" docker-comps-override.yml'                
                    
                            // Second compose file replaces workspace address for Jenkins run
                            sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml up'  
                        }
                    }
                }                 
                post {
                    always {
                        script {
                            dir ('SmartLoc') {
                                sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml down'
                            }
    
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
                            
            stage ('JS integration tests') {
                steps {
                    dir ('SmartLoc') {
                        sh 'if [ -z "$(docker network ls -f name=${BUILD_TAG} -q)" ]; then docker network create ${BUILD_TAG}; fi;'
                        sh 'sed -i "s/..placeholder../${BUILD_TAG}/g" docker-comps-override.yml'                
                        sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml up'  
                    }
                }
            }                 
            post {
                always {
                    script {
                        dir ('SmartLoc') {
                            sh 'docker-compose -f docker-compose.yml -f docker-comps-override.yml down'
                        }    
                        junit '**/test_reports/**/*.xml'            
                    }
                }
            }
        }    
    }    
}