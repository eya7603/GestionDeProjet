// =====================================================================
//  Pipeline CI/CD - Application GestionDeProjet (Spring Boot + Angular)
//  Chaîne : GitHub -> Jenkins -> Tests/JaCoCo -> SonarQube -> Nexus
//           -> Docker Hub -> Déploiement docker compose -> Prometheus/Grafana
// =====================================================================
pipeline {
    agent any

    environment {
        DOCKERHUB_USER = 'eyabayar'          // <-- À REMPLACER par votre identifiant Docker Hub
        TAG            = "${env.BUILD_NUMBER}"
        NEXUS_URL      = 'http://192.168.50.4:8081'
        BACKEND_IMAGE  = "${DOCKERHUB_USER}/gestion-projets-backend"
        FRONTEND_IMAGE = "${DOCKERHUB_USER}/gestion-projets-frontend"
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 45, unit: 'MINUTES')
    }

    triggers {
        // Vérifie GitHub toutes les 5 minutes (remplaçable par un webhook GitHub)
        pollSCM('H/5 * * * *')
    }

    stages {

        stage('1. Checkout (GitHub)') {
            steps {
                checkout scm
                sh 'git log -1 --oneline'
            }
        }

        stage('2. Backend : compilation') {
            steps {
                dir('backend') {
                    sh 'chmod +x mvnw'
                    sh './mvnw -B clean compile'
                }
            }
        }

        stage('3. Backend : tests unitaires + JaCoCo') {
            steps {
                dir('backend') {
                    // JUnit 5 + Mockito ; H2 en mémoire => pas besoin de MySQL
                    sh './mvnw -B test'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                    jacoco execPattern: 'backend/target/jacoco.exec',
                           classPattern: 'backend/target/classes',
                           sourcePattern: 'backend/src/main/java'
                }
            }
        }

        stage('4. Analyse SonarQube') {
            steps {
                dir('backend') {
                    // "sonarqube" = nom du serveur déclaré dans
                    // Administrer Jenkins > System > SonarQube servers
                    withSonarQubeEnv('sonarqube') {
                        sh './mvnw -B sonar:sonar'
                    }
                }
            }
        }

        stage('5. Quality Gate') {
            steps {
                // Nécessite le webhook SonarQube -> http://<IP_VM>:8080/sonarqube-webhook/
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('6. Backend : packaging (.jar)') {
            steps {
                dir('backend') {
                    sh './mvnw -B package -DskipTests'
                }
                archiveArtifacts artifacts: 'backend/target/gestion-projets-backend.jar', fingerprint: true
            }
        }

        stage('7. Publication du .jar dans Nexus') {
            steps {
                dir('backend') {
                    withCredentials([usernamePassword(credentialsId: 'nexus-credentials',
                                                      usernameVariable: 'NEXUS_USER',
                                                      passwordVariable: 'NEXUS_PASS')]) {
                        sh './mvnw -B deploy -DskipTests -s ../ci/maven-settings.xml -Dnexus.url=${NEXUS_URL}'
                    }
                }
            }
        }

        stage('8. Frontend : install + tests + build') {
            steps {
                dir('frontend') {
                    sh 'npm ci --no-audit --no-fund'
                    sh 'npx ng test --watch=false'
                    sh 'npx ng build --configuration production'
                }
            }
        }

        stage('9. Construction des images Docker') {
            steps {
                sh "docker build -t ${BACKEND_IMAGE}:${TAG}  -t ${BACKEND_IMAGE}:latest  backend"
                sh "docker build -t ${FRONTEND_IMAGE}:${TAG} -t ${FRONTEND_IMAGE}:latest frontend"
            }
        }

        stage('10. Push vers Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh 'echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin'
                    sh "docker push ${BACKEND_IMAGE}:${TAG}  && docker push ${BACKEND_IMAGE}:latest"
                    sh "docker push ${FRONTEND_IMAGE}:${TAG} && docker push ${FRONTEND_IMAGE}:latest"
                }
            }
        }

        stage('11. Déploiement (docker compose)') {
            steps {
                // DOCKERHUB_USER et TAG sont lus par docker-compose.yml
                sh 'docker compose up -d --no-build --remove-orphans'
                sh 'docker compose ps'
            }
        }

        stage('12. Supervision (Prometheus + Grafana)') {
            steps {
                sh 'docker compose -f monitoring/docker-compose.monitoring.yml up -d'
                // Smoke test : le backend répond et expose ses métriques
                sh '''
                  for i in $(seq 1 30); do
                    curl -sf http://localhost:8089/actuator/health && break
                    echo "Backend pas encore prêt ($i/30)..."; sleep 5
                  done
                  curl -sf http://localhost:8089/actuator/prometheus | head -n 5
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
        success {
            echo "Pipeline OK : application sur http://<IP_VM>:4200 - Grafana sur http://<IP_VM>:3000"
        }
        failure {
            echo 'Pipeline en échec : consulter la Console Output.'
        }
        // Notification mail (plugin Email Extension + SMTP configuré dans Jenkins)
        changed {
            emailext subject: "Jenkins - ${env.JOB_NAME} #${env.BUILD_NUMBER} : ${currentBuild.currentResult}",
                     body: "Résultat : ${currentBuild.currentResult}\nDétails : ${env.BUILD_URL}",
                     to: 'eyabayar082@gmail.com'
        }
    }
}
