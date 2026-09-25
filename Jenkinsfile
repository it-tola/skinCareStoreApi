pipeline {
    agent any

    tools {
        jdk 'JDK-25'
    }

    environment {
        DOCKER_IMAGE = 'skincare-store-api:latest'
        CONTAINER_NAME = 'skincare-store-api'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                        credentialsId: 'github-creds',
                        url: 'https://github.com/genz-Dev-dev/skinCareStoreApi.git'
            }
        }

        stage('Build Spring Boot') {
            steps {
                echo 'Building Spring Boot application'
                sh 'chmod +x mvnw'
                sh './mvnw clean package -DskipTests'
            }
        }

        stage('Run Tests') {
            steps {
                echo 'Running tests'
                sh './mvnw test'
            }
        }

        stage('Build Docker Image') {
            steps {
                echo 'Building Docker image'
                sh "docker build -t ${DOCKER_IMAGE} ."
            }
        }

        stage('Stop Old Container') {
            steps {
                sh "docker rm -f ${CONTAINER_NAME} || true"
            }
        }

        stage('Deploy Container') {
            steps {
                sh "docker run -d --name ${CONTAINER_NAME} -p 8080:8080 ${DOCKER_IMAGE}"
            }
        }
    }

    post {
        success {
            echo 'Deployment completed successfully!'
        }
        failure {
            echo 'Deployment failed'
        }
    }
}