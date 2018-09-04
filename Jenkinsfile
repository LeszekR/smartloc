#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            steps {
                dir ('SmartLoc') {                
                    script {
                        def doc_comp_file = "../Docker/compose/web-compose.yml"
//                        step([$class: 'DockerComposeBuilder', 
//                                dockerComposeFile: "$doc_comp_file", 
//                                option: [$class: 'StartAllServices'], 
//                                useCustomDockerComposeFile: true])     
                        
                        step([$class: 'DockerComposeBuilder', 
                                dockerComposeFile: 'docker/web-compose.yml', 
                                option: [$class: 'ExecuteCommandInsideContainer', 
                                    command: '/usr/local/bin/script/cypress-open-ci.sh', 
                                    index: 1, 
                                    privilegedMode: false, 
                                    service: 'nodetest', 
                                    workDir: ''], 
                                useCustomDockerComposeFile: true])

                        step([$class: 'DockerComposeBuilder', 
                                dockerComposeFile: "$doc_comp_file", 
                                option: [$class: 'StopAllServices'], 
                                useCustomDockerComposeFile: true])
                    }
                }
            }
        }
    }      
    
    post {
        always {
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
    