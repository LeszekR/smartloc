#!/usr/bin/env groovy
pipeline {
    agent none
    stages {
        stage('Test') {
            agent any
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
    