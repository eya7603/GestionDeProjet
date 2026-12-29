#!/usr/bin/env bash
# =============================================================
#  Installation des outils sur la VM Ubuntu 22.04
#  (lancé automatiquement par Vagrant, ou à la main : sudo bash install-vm.sh)
# =============================================================
set -euo pipefail
export DEBIAN_FRONTEND=noninteractive

echo "=== 1. Paquets de base + Java 17 ==="
apt-get update -y
apt-get install -y ca-certificates curl gnupg git unzip fontconfig openjdk-17-jdk

echo "=== 2. Node.js 22 (pour Angular 22) ==="
curl -fsSL https://deb.nodesource.com/setup_22.x | bash -
apt-get install -y nodejs

echo "=== 3. Docker Engine + plugin Compose ==="
install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
  > /etc/apt/sources.list.d/docker.list
apt-get update -y
apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
usermod -aG docker vagrant

echo "=== 4. Jenkins (LTS) ==="
curl -fsSL https://pkg.jenkins.io/debian-stable/jenkins.io-2023.key -o /usr/share/keyrings/jenkins-keyring.asc
echo "deb [signed-by=/usr/share/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/" \
  > /etc/apt/sources.list.d/jenkins.list
apt-get update -y
apt-get install -y jenkins
usermod -aG docker jenkins          # Jenkins doit pouvoir lancer "docker build"
systemctl enable --now jenkins
systemctl restart jenkins

echo "=== 5. Réglage noyau exigé par SonarQube (Elasticsearch) ==="
sysctl -w vm.max_map_count=524288
sysctl -w fs.file-max=131072
echo "vm.max_map_count=524288" >  /etc/sysctl.d/99-sonarqube.conf
echo "fs.file-max=131072"      >> /etc/sysctl.d/99-sonarqube.conf

echo "=== Versions installées ==="
java -version 2>&1 | head -1
node -v ; npm -v
docker --version ; docker compose version
echo "Mot de passe initial Jenkins :"
cat /var/lib/jenkins/secrets/initialAdminPassword || true
