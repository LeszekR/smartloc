#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            steps {
                script {
                    def job = "-f Docker/compose/web-compose.yml -p '${JOB_NAME}'-${BUILD_ID}"
                    sh "docker-compose ${job} up"
                    sh "docker-compose ${job} down"
                }
                
                //                dir ('SmartLoc') {
                //                script {                   
                //                    step([$class: 'DockerComposeBuilder', 
                //                            dockerComposeFile: 'Docker/web-compose.yml', 
                //                            option: [$class: 'StartAllServices'], 
                //                            useCustomDockerComposeFile: true])
                //
                //                    step([$class: 'DockerComposeBuilder', 
                //                            dockerComposeFile: 'Docker/web-compose.yml', 
                //                            option: [$class: 'StopAllServices'], 
                //                            useCustomDockerComposeFile: true])

                    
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
                //            }
            }
        }
    }      
    
    post {
        always {
            echo 'JUnit always'
            junit '**/build/test-reports/*.xml'
                    
            //            echo 'Wysyłam maile grupie zawsze'
            //            mail bcc: '', 
            //            body: 'Test maila multi address', 
            //            cc: 'zarzur@wp.pl,leszek.rudnicki@rudniccy-magetra.pl', 
            //            from: 'zarzur@wp.pl', 
            //            replyTo: 'zarzur@wp.pl', 
            //            subject: 'Jenkins mail multi'            
        }
        failure {
            echo 'JUnit porażka'
            junit '**/build/test-reports/*.xml'
            //            echo 'Wysyłam mail autorowi po porażce'
            //            mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
        }
    }
}
    