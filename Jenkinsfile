#!/usr/bin/env groovy
pipeline {
    agent any
    
    stages {
        stage('Test') {
            steps {
                script {
                    def doc_comp_file = "Docker/compose/web-compose-ci.yml"
                    step([$class: 'DockerComposeBuilder', 
                            dockerComposeFile: "$doc_comp_file", 
                            option: [$class: 'StartAllServices'], 
                            useCustomDockerComposeFile: true])     
                    sh 'docker ps'
                    sh 'sleep 2'
                    sh 'docker ps'
                    sh 'sleep 2'
                    sh 'docker ps'
                    sh 'sleep 2'
                    sh 'docker ps'
                    sh 'sleep 2'
                    sh 'docker ps'
                    sh 'sleep 2'
                    sh 'docker ps'
                    sh 'sleep 2'
                    sh 'docker ps'

                    sh "docker exec smtl_nodetest_1 /bin/bash -c 'ls /var/www/src'"
                }
            }
        }
    }      
    
    post {
        always {
            script {
                def doc_comp_file = "Docker/compose/web-compose-ci.yml"                        
                step([$class: 'DockerComposeBuilder', 
                        dockerComposeFile: "$doc_comp_file", 
                        option: [$class: 'StopAllServices'], 
                        useCustomDockerComposeFile: true])
            }
            
            echo 'JUnit always'
            junit '**/test_reports/*.xml'
                    
            //            echo 'Wysyłam maile grupie zawsze'
            //            mail bcc: '', 
            //            body: 'Test maila multi address', 
            //            cc: 'zarzur@wp.pl,leszek.rudnicki@rudniccy-magetra.pl', 
            //            from: 'zarzur@wp.pl', 
            //            replyTo: 'zarzur@wp.pl', 
            //            subject: 'Jenkins mail multi'            
        }
        failure {
            echo 'Wysyłam mail po porażce'
            //            echo 'Wysyłam mail autorowi po porażce'
            //            mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
        }
    }
}
    