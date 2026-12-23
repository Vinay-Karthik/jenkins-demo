
pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    stages {

        stage('Display Parameters') {
            steps {
                echo "Environment: ${params.ENVIRONMENT}"
                echo "Version: ${params.VERSION}"
                echo "Run Tests: ${params.RUN_TESTS}"
            }
        }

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
                        docker login -u "$DOCKER_USER" -p "$DOCKER_PASS"

                        docker tag jenkins-demo:latest "$DOCKER_USER/jenkins-demo:latest"

                        docker push "$DOCKER_USER/jenkins-demo:latest"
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
