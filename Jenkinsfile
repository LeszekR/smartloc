#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Build') {
            steps {
                // Docker network allows for custom (not docker-created) network aliases. That makes it possible
                // for php to use the same config (file with db creds) for dev machine and jenkins container,
                // both connect to apache server: 'smartloc'
                sh 'if [ -z "$(docker network ls -f name=${JOB_NAME} -q)" ]; then docker network create ${JOB_NAME}; fi;'

                // Envs are used inside the containers 
                // PASS_DB     database pass for php server
                // WORKSPACE   name of current run's dir in jenkins workspace,
                // it is:  mnt/jenkins_workspace/{subfolder for this job and build No}
                
                // network alias for php database connection defined in ../conf/smartloc.ini
                sh 'docker run -d --rm \
                    -e "PASS_DB=${PASS_DB}" \
                    -e "WORKSPACE=${WORKSPACE}" \
                    --mount "source=jenkins_work,target=/mnt/jenkins_workspace,type=volume,ro=false" \
                    --network "${JOB_NAME}" \
                    --network-alias postgres \
                    --name postgres \
                    zarzur/postgres \
                    postgres'
                
                // rw access to src required by apache (why?)
                sh 'docker run -d --rm \
                    -e PHP_ERROR_REPORTING="E_ALL & ~E_STRICT" \
                    -e "PASS_DB=${PASS_DB}" \
                    -e "WORKSPACE=${WORKSPACE}" \
                    --mount "source=jenkins_work,target=/mnt/jenkins_workspace,type=volume,ro=false" \
                    --network "${JOB_NAME}" \
                    --network-alias smartloc \
                    --name smartloc \
                    zarzur/apache-php7.0'
                
                // rw access necessary for recording test reports
                sh 'docker run -d --rm \
                    -e "WORKSPACE=${WORKSPACE}" \
                    --mount "source=jenkins_work,target=/mnt/jenkins_workspace,type=volume,ro=false" \
                    --network "${JOB_NAME}" \
                    --name nodetest \
                    zarzur/node-testools \
                    /bin/bash c- \'echo \"===> All containers ready <===\"\''
                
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

    stage('Test') {
        steps {
            sh 'docker exec nodetest /usr/loca/bin/open.sh'
        }
    }

    post {
        always {
            script {
                // removing dangling volumes and network created for this pipeline
                sh 'docker volume prune -f'
                sh 'docker network prune -f'

                //                echo 'Tu należy usunąć kontenery po compose'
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
            mail bcc: '', 
                to: 'zarzur@wp.pl', cc: '', replyTo: '', 
                subject: 'Jenkins report',
                body: "This is automatic mail, do not reply. Repo: laptop-leszka, build: ${BUILD_TAG} ==> GREEN"
            }
        }
        failure {
            mail bcc: '', 
                to: 'zarzur@wp.pl', cc: '', replyTo: '', 
                subject: 'Jenkins report',
                body: "This is automatic mail, do not reply. Repo: laptop-leszka, build: ${BUILD_TAG} ==> RED"
        }
    }
}    