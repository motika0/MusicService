
pipeline {

    agent any

    parameters {
        choice(
            name: 'APP_ENV',
            choices: ['dev', 'test'],
            description: 'Выберите окружение приложения'
        )
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile'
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

        stage('Validate') {
            steps {
                bat 'mvn validate'
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }

        stage('Configuration Check') {
            steps {
                script {
                    if (!(params.APP_ENV in ['dev', 'test'])) {
                        error("Unsupported environment: ${params.APP_ENV}")
                    }
                }

                withCredentials([
                    string(
                        credentialsId: 'music-service-test-secret',
                        variable: 'ACCOUNT_SETTINGS_SECRET'
                    )
                ]) {
                    bat "mvn -Dapp.config=config/${params.APP_ENV}.properties -Dexec.mainClass=music.config.ConfigurationCheck exec:java"
                }
            }
        }
    }

    post {
        success {
            echo 'MusicService Pipeline completed successfully'
        }

        failure {
            echo 'MusicService Pipeline failed. Check Console Output.'
        }
    }
}
