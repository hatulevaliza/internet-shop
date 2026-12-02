pipeline {
    agent any

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'test'], description: 'Выберите окружение')
    }

    stages {
        stage('Check Structure') {
            steps {
                bat 'if exist pom.xml (echo pom.xml found) else (exit 1)'
                bat 'if exist Jenkinsfile (echo Jenkinsfile found) else (exit 1)'
                bat 'if exist src (echo src found) else (exit 1)'
            }
        }
        stage('Build') {
            steps {
                bat 'mvn compile'
            }
        }
        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }
        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }
        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }
        stage('Check Secret') {
            steps {
                withCredentials([string(credentialsId: 'test-secret', variable: 'APP_SECRET')]) {
                    bat "java -Dapp.config=config/${params.ENVIRONMENT}.properties -Dapp.secret=%APP_SECRET% -jar target/internet-shop-1.0-SNAPSHOT-default.jar"
                }
            }
        }
    }
}