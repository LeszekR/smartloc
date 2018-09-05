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
// 
//                    step([$class: 'DockerComposeBuilder', 
//                            dockerComposeFile: "$doc_comp_file", 
//                            option: [$class: 'ExecuteCommandInsideContainer', 
//                                command: "'/bin/bash -c \'echo Jestem; sleep 5; echo Koniec\'", 
//                                index: 1, 
//                                privilegedMode: false, 
//                                service: 'dc-test', 
//                                workDir: ''], 
//                            useCustomDockerComposeFile: true])
                    
//                    sh "docker run --name jjtest --volumes-from jenkins zarzur/ubuntu-01 /bin/bash -c 'ls -1F --group-directories-first /var/jenkins_home/workspace/smartloc-local-jenkins_intro/SmartLoc;echo =================;echo Pysznota > /var/jenkins_home/workspace/smartloc-local-jenkins_intro/BULBEC/koniuszek;echo =================';"
                    
                    
                    sh 'docker container ls -a'
                    sh 'sleep 0.5'
                    sh 'docker container ls -a'
                    sh 'sleep 1'
                    sh 'docker container ls -a'
                    sh 'sleep 2'
                    sh 'docker container ls -a'
                    sh 'sleep 2'
                    sh 'docker container ls -a'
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
            
//            echo 'JUnit always'
//            junit '**/test_reports/*.xml'
                    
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
    