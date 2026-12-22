pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }
        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar'
            }
        }
        stage('Docker Image') {
            steps {
                sh 'docker build -t shopcalc-150:$BUILD_NUMBER .'
            }
        }
        stage('Approval') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: 'Deploy this build?', ok: 'Deploy'
                }
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f shopcalc-150 || true
                    docker run -d --name shopcalc-150 --restart unless-stopped \
                        -e REG_NO=SP23-BSE-150 -p 8150:8080 shopcalc-150:$BUILD_NUMBER
                '''
            }
        }
        stage('Smoke Test') {
            steps {
                sh '''
                    for x in 5 10; do
                        expected=$((x * 8 + 7))
                        actual=$(curl -fsS --retry 10 --retry-delay 2 --retry-all-errors \
                            "http://localhost:8150/score?x=$x")
                        echo "x=$x expected=$expected actual=$actual"
                        [ "$actual" = "$expected" ] || exit 1
                    done
                '''
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: shopcalc-150 deployed and verified.'
        }
        failure {
            echo 'FAILURE: check the red stage in the console output.'
        }
        always {
            sh 'docker image prune -af'
        }
    }
}