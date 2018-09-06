#!/usr/bin/env groovy
pipeline {
    agent any
    
    stages {
        stage('Test') {
            steps {
                sh 'docker run -d --rm -a STDOUT -a STDERR \
                    -e "PASS_DB=$Env:PASS_DB" \
                    --name postgres \
                     zarzur/postgres \
                     postgres'
                
//                script {
//                    def doc_comp_file = "Docker/compose/web-compose-ci.yml"
//                    //                    step([$class: 'DockerComposeBuilder', 
//                    //                            dockerComposeFile: "$doc_comp_file", 
//                    //                            option: [$class: 'StartAllServices'], 
//                    //                            useCustomDockerComposeFile: true])     
//                    sh "docker-compose -p smtl -f $doc_comp_file up"
//                    
//                    //                    sh "docker run --name jjtest --volumes-from jenkins zarzur/ubuntu-01 /bin/bash -c 'ls -1F --group-directories-first /var/jenkins_home/workspace/smartloc-local-jenkins_intro/SmartLoc;echo =================;echo Pysznota > /var/jenkins_home/workspace/smartloc-local-jenkins_intro/BULBEC/koniuszek;echo =================';"
//                    
//                    
//                    sh 'docker container ls -a'
//                }
            }
        }
    }      

    post {
        always {
            script {
                echo 'Tu należy usunąć kontenery po compose'
                sh 'docker stop nodetest smartloc postgres'
                //                def doc_comp_file = "Docker/compose/web-compose-ci.yml"
                //                step([$class: 'DockerComposeBuilder', 
                //                        dockerComposeFile: "$doc_comp_file", 
                //                        option: [$class: 'StopAllServices'], 
                //                        useCustomDockerComposeFile: true])
                //            }
            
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
                mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
            }
        }
    }
}    