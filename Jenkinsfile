#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            steps {
                //                echo "====> ZMIENNE ŚRODOWISKOWE <===="
                //                echo "ZMIENNE ENV: Running ${env.BUILD_ID} on ${env.JENKINS_URL}"
                //                echo "PROJEKT: ${env.JOB_NAME}"
                //                echo "CHANGE_AUTHOR: ${env.CHANGE_AUTHOR}"
                //                echo "JOB_BASE_NAME: ${env.JOB_BASE_NAME}"
                //                echo "NODE_NAME: ${env.NODE_NAME}"
                //                echo "WORKSPACE: ${env.WORKSPACE}"
                //                echo "JOB_URL: ${env.JOB_URL}"
                //                echo '---- moje zmienne ----'
                //                echo "MOJA_ZMIENNA_ENV: ${MOJA_ZMIENNA_ENV}"
                
                //                dir ('SmartLoc') {
                script {
                    step([$class: 'DockerComposeBuilder', 
                            dockerComposeFile: 'Docker/web-compose.yml', 
                            option: [$class: 'StartAllServices'], 
                            useCustomDockerComposeFile: true])

                    step([$class: 'DockerComposeBuilder', 
                            dockerComposeFile: 'Docker/web-compose.yml', 
                            option: [$class: 'StopAllServices'], 
                            useCustomDockerComposeFile: true])

                    
//                            step([$class: 'DockerComposeBuilder', 
//                            dockerComposeFile: 'Docker/web-compose.yml', 
//                            option: [
//                                $class: 'ExecuteCommandInsideContainer', 
//                                command: 'up', 
//                                index: 1, 
//                                privilegedMode: false, 
//                                service: 'nodetest', 
//                                workDir: ''], 
//                            useCustomDockerComposeFile: false])                        
//
//                    step([$class: 'DockerComposeBuilder', 
//                            dockerComposeFile: 'Docker/web-compose.yml', 
//                            option: [
//                                $class: 'ExecuteCommandInsideContainer', 
//                                command: 'down', 
//                                index: 1, 
//                                privilegedMode: false, 
//                                service: 'nodetest', 
//                                workDir: ''], 
//                            useCustomDockerComposeFile: false])                        
//                    }
                }
            }
        }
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
    