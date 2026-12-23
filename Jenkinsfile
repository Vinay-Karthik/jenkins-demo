
pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    stages {

        stage('Build and Test') {
            steps {
                withMaven(maven: 'Maven') {sh 'mvn clean package'}
            }
        }

        stage('Docker Build') {
            steps {
                script {
                    def image = docker.build('jenkins-demo:latest')
                }
            }
        }

        stage('Docker Run') {
            steps {
                script {
                    docker.image('jenkins-demo:latest')
                    .inside {sh 'java -version'}
                }
            }
        }
    }
}
