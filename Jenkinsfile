#!/usr/bin/env groovy
pipeline {
    agent any
    stages {
        stage('Test') {
            agent {
                docker {
                    alwaysPull false
                    image 'zarzur/node-testools:latest'
                }
            }
            steps {
                parallel firstBranch: {
                    echo 'Parallel one'
                    echo 'Wykonanie testow - ZACZYNAM'
                    echo pwd()
                    dir ('SmartLoc') {
                        echo pwd()
                        sh 'ls'
                        sh '/node_modules/.bin/cypress run '
                        sh 'make check || true' 
                    }
                    wrap([$class: 'TimestamperBuildWrapper']) {
                        echo '"WRAP" timestamping'
                        writeFile file: 'build/write-file-test.txt', text: 'Krótka historyjka krwawego starcia'
                        echo 'koniec wrapa'
                    }
                    junit '**/build/test-reports/*.xml'
                    mail bcc: '', body: 'Test maila single address', cc: '', from: 'Jenkins', replyTo: '', subject: 'Jenkins mail', to: 'zarzur@wp.pl'
                    mail bcc: '', 
                        body: 'Test maila multi address', 
                        cc: 'zarzur@wp.pl,leszek.rudnicki@rudniccy-magetra.pl', 
                        from: 'Jenkins', 
                        replyTo: '', 
                        subject: 'Jenkins mail'
                }, secondBranch: {
                    echo 'Parallel two'
                    withEnv(['TEXT_1=ziutek', 'MONIO=kiszka' ]) {
                        echo "$TEXT_1"
                        echo "${MONIO}"
                    }
                },
                failFast: false
            }
        }
    }
}