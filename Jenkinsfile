pipeline {
    agent {
        docker {
            image 'my-maven-git'
            args '--network ci-network'
        }
    }
    options { skipDefaultCheckout(true) }
    environment {
        SONAR_HOST_URL = 'http://sonarqube:9000'
    }
    stages {
        stage('Clone') {
            steps { checkout scm }
        }
        stage('Build Maven') {
            steps {
                dir('maven') {
                    sh 'mvn -B -ntp clean package'
                    sh 'java -jar target/maven-1.1.1-SNAPSHOT.jar'
                }
                archiveArtifacts artifacts: 'maven/target/*.jar', fingerprint: true
            }
        }
        stage('Analyse SAST SonarQube') {
            steps {
                dir('maven') {
                    withCredentials([string(credentialsId: 'sonar-sast-token', variable: 'SONAR_TOKEN')]) {
                        sh '''
                            mvn -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
                            -Dsonar.projectKey=SonarQubePipeLine-BibilouAdam \
                            -Dsonar.host.url=$SONAR_HOST_URL \
                            -Dsonar.sources=src/main/java \
                            -Dsonar.qualitygate.wait=false
                        '''
                    }
                }
            }
        }
    }
}
