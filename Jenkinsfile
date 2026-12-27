pipeline {
    agent any

    triggers {
        githubPush()
    }

    parameters {
        choice(name: 'DEPLOY_TARGET', choices: ['les-deux', 'compose', 'kubernetes'], description: 'Où déployer la nouvelle version')
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '15'))
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
    }

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    environment {
        TAG         = "${BUILD_NUMBER}"
        IMAGE_BACK  = 'frouhz/mejrifethi-4act-gestionprojets-backend'
        IMAGE_FRONT = 'frouhz/mejrifethi-4act-gestionprojets-frontend'
    }

    stages {
        stage('GIT') {
            steps {
                git branch: 'main', url: 'https://github.com/flouhy/4ACT-mejri.git'
            }
        }

        stage('Build') {
            steps {
                dir('backend') { sh 'mvn clean compile' }
            }
        }

        stage('Tests') {
            steps {
                dir('backend') { sh 'mvn test' }
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=4ACT-mejri -Dsonar.projectName=4ACT-mejri'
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

        stage('Package') {
            steps {
                dir('backend') { sh 'mvn package -DskipTests' }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker compose build'
            }
        }

        stage('Push DockerHub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin'
                    sh 'docker compose push'
                    sh 'docker tag $IMAGE_BACK:$TAG $IMAGE_BACK:latest'
                    sh 'docker tag $IMAGE_FRONT:$TAG $IMAGE_FRONT:latest'
                    sh 'docker push $IMAGE_BACK:latest'
                    sh 'docker push $IMAGE_FRONT:latest'
                }
            }
        }

        stage('Deploy') {
            when { expression { params.DEPLOY_TARGET != 'kubernetes' } }
            steps {
                sh 'docker compose -p 4act-mejri up -d --no-build'
            }
        }

        stage('Deploy Kubernetes') {
            when { expression { params.DEPLOY_TARGET != 'compose' } }
            steps {
                sh '''
                    kubectl apply -f k8s/mysql.yaml
                    sed "s#${IMAGE_BACK}:latest#${IMAGE_BACK}:${TAG}#" k8s/backend.yaml | kubectl apply -f -
                    sed "s#${IMAGE_FRONT}:latest#${IMAGE_FRONT}:${TAG}#" k8s/frontend.yaml | kubectl apply -f -
                    kubectl rollout status deployment/backend -n devops --timeout=300s
                    kubectl rollout status deployment/frontend -n devops --timeout=180s
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
            sh 'docker logout || true'
            sh '''
                docker image prune -f
                docker images "frouhz/*" --format "{{.Repository}}:{{.Tag}}" | grep -vE ":(latest|${TAG})$" | xargs -r docker rmi || true
            '''
        }
        success {
            archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            emailext(
                to: 'mejriftouuh@gmail.com',
                subject: "[SUCCES] ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                mimeType: 'text/html',
                body: """<h2 style="color:#15803d">Build réussi</h2>
<p><b>Job :</b> ${env.JOB_NAME}<br><b>Build :</b> #${env.BUILD_NUMBER}<br><b>Durée :</b> ${currentBuild.durationString.replace(' and counting', '')}<br><b>Déploiement :</b> ${params.DEPLOY_TARGET ?: 'les-deux'}<br><b>Image backend :</b> ${IMAGE_BACK}:${TAG}</p>
<p><a href="${env.BUILD_URL}">Voir le build dans Jenkins</a></p>"""
            )
        }
        failure {
            emailext(
                to: 'mejriftouuh@gmail.com',
                subject: "[ECHEC] ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                mimeType: 'text/html',
                attachLog: true,
                body: """<h2 style="color:#b91c1c">Build échoué</h2>
<p><b>Job :</b> ${env.JOB_NAME}<br><b>Build :</b> #${env.BUILD_NUMBER}<br><b>Durée :</b> ${currentBuild.durationString.replace(' and counting', '')}</p>
<p>Le journal complet du build est en pièce jointe.</p>
<p><a href="${env.BUILD_URL}console">Voir la console dans Jenkins</a></p>"""
            )
        }
    }
}
