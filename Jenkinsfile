#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            steps {
                dir ('SmartLoc') {                
                    echo pwd()
                    sh 'echo; echo $(ls -aF --group-directories-first) && echo'
                    script {
                        def job = "-p '${JOB_NAME}'-${BUILD_ID}"
                        sh "docker-compose ${job} up"
                        sh "docker-compose ${job} down"
                    }
                }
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
    