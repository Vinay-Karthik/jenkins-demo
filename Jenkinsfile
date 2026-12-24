
pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        timestamps()
    }

    tools {
        maven 'Maven'
    }

    environment {
        DOCKERHUB_USER = 'vinaykarthikk'
        IMAGE_NAME = 'jenkins-demo'
        MAVEN_OPTS = '-Dmaven.repo.local=/var/jenkins_home/.m2/repository'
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

        stage('Build Maven Project') {
            steps {
                withMaven(maven: 'Maven') {
                    sh 'mvn clean verify'
                }
            }
        }

        stage('Parallel Checks') {
            parallel {
//                 stage('Unit Tests') {
//                     steps {
//                         withMaven(maven: 'Maven') {
//                             sh 'mvn test'
//                         }
//                     }
//                 }

                stage('Code Quality Check') {
                    steps {
                        echo 'Running code quality check...'
                    }
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    withMaven(maven: 'Maven') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                            -Dsonar.projectKey=jenkins-demo \
                            -Dsonar.projectName="Jenkins Demo" \
                            -Dsonar.token="$SONAR_AUTH_TOKEN" \
                            -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                        '''
                    }
                }
            }
        }


        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts(
                    artifacts: 'target/*.jar',
                    fingerprint: true
                )
            }
        }

//         stage('Run Tests') {
//             when {
//                 expression { params.RUN_TESTS }
//             }
//             steps {
//                 withMaven(maven: 'Maven') {
//                     sh 'mvn test'
//                 }
//             }
//             post {
//                 always {
//                     junit 'target/surefire-reports/*.xml'
//                 }
//             }
//         }

//         stage('Docker Build') {
//             steps {
//                 script {
//                     docker.build(
//                         "${DOCKERHUB_USER}/${IMAGE_NAME}:${params.VERSION}"
//                     )
//                 }
//             }
//         }

            stage('Docker Build') {
                steps {
                    script {
                        withEnv(['DOCKER_BUILDKIT=1']) {
                            docker.build(
                                "${DOCKERHUB_USER}/${IMAGE_NAME}:${params.VERSION}"
                            )
                        }
                    }
                }
            }

        stage('Production Approval') {
            when {
                expression {
                    params.ENVIRONMENT == 'prod'
                }
            }
            steps {
                input message: 'Approve production deployment?',
                      ok: 'Deploy to Production'
            }
        }

        stage('Docker Run') {
            steps {
                script {
                    def port = [dev: '8081', qa: '8082', prod: '8083'][params.ENVIRONMENT]

                    sh """
                        docker rm -f jenkins-demo-${params.ENVIRONMENT} || true
                        docker run -d --name jenkins-demo-${params.ENVIRONMENT} -p ${port}:8080 ${DOCKERHUB_USER}/${IMAGE_NAME}:${params.VERSION}
                    """
                }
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
                        echo "$DOCKER_PASS" | docker login \
                        -u "$DOCKER_USER" --password-stdin

                        docker push ${DOCKERHUB_USER}/${IMAGE_NAME}:${VERSION}

                        docker logout
                    '''
                }
            }
        }

        stage('Deployment') {
            steps {
                echo "Deployment environment: ${params.ENVIRONMENT}"
                echo "Docker image version: ${params.VERSION}"
            }
        }
    }

    post {
        always {
            echo "Pipeline execution completed."
        }

        success {
            echo "SUCCESS: Application built and deployed successfully!"
        }

        failure {
            echo "FAILURE: Please check the Jenkins console logs."
        }

        aborted {
            echo "Pipeline was aborted."
        }
    }
}

