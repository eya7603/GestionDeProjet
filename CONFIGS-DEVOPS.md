# Fichiers de configuration DevOps — GestionDeProjet

| Fichier | Rôle | Étape du document |
|---|---|---|
| `infra/Vagrantfile` | VM Ubuntu 22.04, IP 192.168.56.10, 8 Go RAM | Étape 1 |
| `infra/install-vm.sh` | Installe Java 17, Node 22, Docker, Jenkins + réglage SonarQube | Étape 1 |
| `.gitignore` | Fichiers exclus de Git | Étape 2 |
| `backend/pom.xml` | + Actuator, Micrometer Prometheus, H2 (tests), JaCoCo, Sonar, Nexus | Étapes 3, 5, 6, 10 |
| `backend/src/main/resources/application.properties` | Variables d'env DB + exposition /actuator/prometheus | Étapes 3, 10 |
| `backend/src/test/resources/application.properties` | H2 en mémoire pour les tests | Étape 3 |
| `backend/src/test/java/.../service/*Test.java` | Tests unitaires JUnit 5 + Mockito (4 services) | Étape 3 |
| `backend/src/test/java/.../ActuatorPrometheusTest.java` | Test d'intégration de l'endpoint Prometheus | Étapes 3, 10 |
| `frontend/src/app/services/*.service.ts` | URL d'API relative `/api/...` | Étape 7 |
| `frontend/proxy.conf.json` + `angular.json` | Proxy `/api` → `localhost:8080` en développement | Étape 7 |
| `frontend/src/app/app.spec.ts` | Test corrigé (l'ancien cherchait un titre inexistant) | Étape 7 |
| `infra/docker-compose.tools.yml` | SonarQube (9000) + Nexus (8081) | Étapes 5, 6 |
| `ci/maven-settings.xml` | Identifiants Nexus lus depuis les credentials Jenkins | Étape 6 |
| `backend/Dockerfile`, `backend/.dockerignore` | Image du backend (JRE 17, utilisateur non-root) | Étape 7 |
| `frontend/Dockerfile`, `frontend/nginx.conf`, `frontend/.dockerignore` | Image multi-stage Node → Nginx + reverse proxy `/api` | Étape 7 |
| `docker-compose.yml`, `.env.example` | Déploiement MySQL + backend (8089) + frontend (4200) | Étape 8 |
| `Jenkinsfile` | Pipeline complet en 12 étapes | Étape 9 |
| `monitoring/docker-compose.monitoring.yml` | Prometheus, Grafana, Node Exporter, cAdvisor, Alertmanager | Étape 10 |
| `monitoring/prometheus/prometheus.yml` | Cibles : backend, Jenkins, VM, conteneurs | Étape 10 |
| `monitoring/prometheus/alert.rules.yml` | 6 règles d'alerte | Étape 11 |
| `monitoring/alertmanager/alertmanager.yml` | Envoi des alertes par e-mail | Étape 11 |
| `monitoring/grafana/provisioning/**` | Source Prometheus + chargement auto des dashboards | Étape 10 |
| `monitoring/grafana/dashboards/gestion-projets.json` | Dashboard « GestionDeProjet - Supervision » (20 panneaux) | Étape 10 |

## Ports sur la VM (192.168.56.10)

| Service | Port |
|---|---|
| Jenkins | 8080 |
| Nexus | 8081 |
| SonarQube | 9000 |
| Frontend (Angular/Nginx) | 4200 |
| Backend (Spring Boot) | 8089 |
| MySQL | 3307 |
| Prometheus | 9090 |
| Grafana | 3000 |
| Alertmanager | 9093 |
| Node Exporter | 9100 |
| cAdvisor | 8085 |
