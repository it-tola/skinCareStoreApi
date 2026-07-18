pipeline {
    agent any
    environment {
        APP_NAME = "skin-care-store-api"
        IMAGE_NAME = "skin-care-store-api"
    }
    stages {
        stage('Checkout') {
            steps {
                echo "Pull source code"
                checkout scm
            }
        }
        stage('Build Spring Boot') {
            steps {
                echo "Building Spring Boot application"

                sh '''
                    chmod +x mvnw
                    ./mvnw clean package -DskipTests
                '''
            }
        }
        stage('Run Tests') {
            steps {
                echo "Running tests"

                sh '''./mvnw test'''
            }
        }
        stage('Build Docker Image') {
            steps {
                echo "Building Docker image"

                sh '''
                    docker build -t $IMAGE_NAME .
                '''
            }
        }
        stage('Stop Old Container') {
            steps {
                sh '''
                    docker stop $APP_NAME || true
                    docker rm $APP_NAME || true
                '''
            }
        }
        stage('Deploy Container') {
            steps {
                echo "Starting new container"
                sh '''
                    docker run -d \
                    --name $APP_NAME \
                    -p 8080:8080 \
                    --restart always \
                    $IMAGE_NAME
                '''
            }
        }
    }
    post {
        success {
            echo "Deployment successful"
        }
        failure {
            echo "Deployment failed "
        }
    }
}