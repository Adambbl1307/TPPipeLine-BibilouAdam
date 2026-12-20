pipeline {
    agent { docker { image 'my-maven-git' } }
    options { skipDefaultCheckout(true) }
    parameters {
        string(name: 'SLACK_CHANNEL', defaultValue: '#jenkins-ci',
               description: 'Canal Slack du TP ou identifiant du canal')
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
            }
        }
        stage('Archivage') {
            steps { archiveArtifacts artifacts: 'maven/target/*.jar', fingerprint: true }
        }
    }
    post {
        always {
            script {
                def result = currentBuild.currentResult
                def shade = result == 'SUCCESS' ? 'good' : (result == 'FAILURE' ? 'danger' : 'warning')
                slackSend channel: params.SLACK_CHANNEL.trim(),
                          tokenCredentialId: 'slack-token', botUser: true,
                          color: shade, failOnError: true,
                          message: "${result} | ${env.JOB_NAME} #${env.BUILD_NUMBER} | <${env.BUILD_URL}|Voir le build>"
                echo 'Notification Slack envoyée.'
            }
        }
    }
}
