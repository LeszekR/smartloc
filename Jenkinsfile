#!/usr/bin/env groovy
pipeline {
    agent any
    
    stages {
        stage('Test') {
            steps {
                sh 'if [ -z "$(docker network ls -f name=${JOB_NAME} -q)" ]; then docker network create ${JOB_NAME}; fi;'

                sh 'docker run -d --rm \
                    -e "PASS_DB=${PASS_DB}" \
                    -e "WORKSPACE=${WORKSPACE}" \
                    --mount "source=jenkins_work,target=/mnt/jenkins_workspace,type=volume,ro=false" \
                    --network "${JOB_NAME}" \
                    -p 5434:5432 \
                    --network-alias postgres \
                    --name postgres \
                     zarzur/postgres \
                     postgres'
                
                sh 'docker run -d --rm \
                    -e PHP_ERROR_REPORTING="E_ALL & ~E_STRICT" \
                    -e "PASS_DB=${PASS_DB}" \
                    -e "WORKSPACE=${WORKSPACE}" \
                    --mount "source=jenkins_work,target=/mnt/jenkins_workspace,type=bind,ro=false" \
                    --network "${JOB_NAME}" \
                    -p 9080:80 -p 9443:443 \
                    --name smartloc \
                    zarzur/apache-php7.0'
                
                sh 'docker run -d --rm \
                    -e "WORKSPACE=${WORKSPACE}" \
                    --mount "source=jenkins_work,target=/mnt/jenkins_workspace,type=bind,ro=false" \
                    --network "${JOB_NAME}" \
                    --name nodetest \
                    zarzur/node-testools'
                
//                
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
                //                sh 'docker stop nodetest smartloc postgres'
                
                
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
        }
        failure {
            echo 'Wysyłam mail po porażce'
            //            echo 'Wysyłam mail autorowi po porażce'
            mail bcc: '', body: 'Test maila single address - no "from"', cc: '', replyTo: '', subject: 'Jenkins mail single - no from', to: 'zarzur@wp.pl'
        }
    }
}    