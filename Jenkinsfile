
pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Source code checked out from GitHub'
            }
        }

        stage('Build and Test') {
            steps {
                withMaven(maven: 'Maven') {
                    sh 'mvn clean package'
                }
            }
        }

        stage('Docker Build') {
            steps {
                script {
                    docker.build('jenkins-demo:latest')
                }
            }
        }

        stage('Docker Run') {
            steps {
                sh 'docker run -d --name jenkins-demo-app -p 8081:8080 jenkins-demo:latest'
            }
        }

            stage('Push Docker Image') {
                steps {
                    withCredentials([
                        usernamePassword(
                            credentialsId: 'dockerhub-creds',
                            usernameVariable: 'DOCKER_USER',
                            passwordVariable: 'DOCKER_PASS'
                        )
                    ]) {
                        sh '''
                            set +x

                            IMAGE="$DOCKER_USER/jenkins-demo:latest"

                            echo "$DOCKER_PASS" | docker login \
                                -u "$DOCKER_USER" \
                                --password-stdin

                            docker tag jenkins-demo:latest "$IMAGE"

                            docker push "$IMAGE"

                            docker logout
                        '''
                    }
                }
            }


        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed. Check console output.'
        }
    }
}
