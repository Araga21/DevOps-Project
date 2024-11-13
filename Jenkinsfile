pipeline {
    agent any

    tools {
        jdk 'Java_17'
        maven 'M2_HOME'
    }

    environment {
        SONAR_HOST_URL = 'http://192.168.1.50:9000'
        SONAR_TOKEN = credentials('sonar')
    }



    stages {
        stage('Checkout') {
            steps {
                git branch: 'Adel-Baccouche',
                    credentialsId: 'araga21',
                    url: 'https://github.com/Araga21/DevOps-Project.git'
            }
        }


        stage('Compile') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube-Server') {
                    sh 'mvn sonar:sonar -Dsonar.projectKey=DevOps-Project -Dsonar.host.url=$SONAR_HOST_URL -Dsonar.token=$SONAR_TOKEN'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }

        stage('Deploy to Nexus') {
            steps {
                sh 'mvn deploy -DskipTests -DaltDeploymentRepository=deploymentRepo::default::http://192.168.1.50:8081/repository/maven-releases/'
            }
        }

        stage('Build Docker Image') {
            steps {
                // Compile and package the application, if not already done
                sh 'mvn clean package -DskipTests'
                // Verify that the .jar file exists
                sh 'ls target'
                // Build Docker image using the Docker CLI command
                sh "docker build -t araga21/gestion-station-ski:1.0.0 . "
            }
        }

        stage('Push Docker Image') {
            steps {
                script {
                    // Login to Docker Hub using Jenkins credentials
                    withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials-id', passwordVariable: 'DOCKER_PASSWORD', usernameVariable: 'DOCKER_USERNAME')]) {
                        sh "echo \$DOCKER_PASSWORD | docker login -u \$DOCKER_USERNAME --password-stdin"
                    }
                    // Push the image to Docker Hub
                    sh 'docker push araga21/gestion-station-ski:1.0.0'
                }
            }
        }

         stage('Deploy with Docker Compose') {
            steps {
              script {
              sh 'docker compose down'
              // List the contents of the current directory to confirm the presence of docker-compose.yml
              //sh 'ls -la'
              // Run Docker Compose to bring up services from the file in the repository
              sh 'docker-compose up -d --build'
                }
            }
        }
        stage('Send Email Notification') {
                    steps {
                        script {
                            // Envoi d'un email de notification
                            mail to: 'adel.baccouche21@gmail.com',
                                 subject: 'Jenkins Notification: Docker Image Pushed',
                                 body: 'A new Docker image has been successfully pushed to DockerHub.'
                        }
                    }
                }
                }
                            stage('Check and Start Prometheus') {
                                steps {
                                    script {
                                        def prometheusRunning = sh(script: 'docker ps -q -f name=prometheus', returnStdout: true).trim()
                                        if (prometheusRunning) {
                                            echo 'Prometheus is already running.'
                                        } else {
                                            echo 'Starting Prometheus container...'
                                            sh 'docker start prometheus'
                                      }
                                  }
                              }
                          }

                             stage('Check and Start Grafana') {
                                    steps {
                                        script {
                                            def grafanaRunning = sh(script: 'docker ps -q -f name=grafana', returnStdout: true).trim()
                                            if (grafanaRunning) {
                                                echo 'Grafana is already running.'
                                            } else {
                                                echo 'Starting Grafana container...'
                                                sh 'docker start grafana'
                                            }
                                        }
                                    }
                                }
    }

    post {
        always {
            cleanWs()  // Nettoyage de l'espace de travail après l'exécution du pipeline
        }
    }
}
