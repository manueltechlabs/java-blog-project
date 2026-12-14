#!/usr/bin/env bash
set -euo pipefail

# ─── Config ───────────────────────────────────────────────────────────────────
APP_DIR="/opt/java-blog-project"
SECRETS_DIR="$APP_DIR/secrets"
# ─────────────────────────────────────────────────────────────────────────────

echo "=== Updating system ==="
sudo apt-get update && sudo apt-get upgrade -y

echo "=== Installing Docker ==="


# Add Docker's official GPG key:
sudo apt update
sudo apt install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

# Add the repository to Apt sources:
sudo tee /etc/apt/sources.list.d/docker.sources <<EOF
Types: deb
URIs: https://download.docker.com/linux/ubuntu
Suites: $(. /etc/os-release && echo "${UBUNTU_CODENAME:-$VERSION_CODENAME}")
Components: stable
Architectures: $(dpkg --print-architecture)
Signed-By: /etc/apt/keyrings/docker.asc
EOF

sudo apt update

sudo apt install docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Verify Docker is running
if ! sudo systemctl is-active docker; then
    sudo systemctl start docker
fi

sudo docker run --rm hello-world   

# Allow ubuntu user to run docker without sudo
# Create the docker group (-f = no error if it already exists)
sudo groupadd -f docker
# Add my user to the docker group.
sudo usermod -aG docker $USER

echo "⚠️  Log out and back in (or run 'newgrp docker') for group changes to take effect."

echo "=== Creating app directory ==="
sudo mkdir -p "$APP_DIR"
sudo chown $USER:$USER "$APP_DIR"

echo "=== Creating secrets directory ==="
sudo mkdir -p "$SECRETS_DIR"
sudo chown $USER:$USER "$SECRETS_DIR"
chmod 700 "$SECRETS_DIR"
echo "⚠️  You must now place your secret files in $SECRETS_DIR/:"
echo "   mysql_root_password.txt, mysql_database.txt, mysql_user.txt,"
echo "   mysql_password.txt, mail_user.txt, mail_password.txt"

echo "=== Creating Docker volumes ==="
sudo docker volume create db-vol
sudo docker volume create static-vol
sudo docker volume create templates-vol

echo "=== Opening firewall for port 8080 ==="
# Oracle Cloud Ubuntu images have a restrictive iptables rule at the end.
# We INSERT before the REJECT rule.
sudo iptables -I INPUT -p tcp --dport 8080 -j ACCEPT
sudo apt-get install -y netfilter-persistent
sudo netfilter-persistent save

echo ""
echo "=== DONE ==="
echo "Next steps:"
echo "  1. Log out and back in (for docker group)"
echo "  2. Place secret files in $SECRETS_DIR/"
echo "  3. Clone your repo: git clone <your-repo-url> $APP_DIR"
echo "  4. Test locally: cd $APP_DIR && DOCKER_GID=\$(stat -c '%g' /var/run/docker.sock) docker compose up"
echo ""
echo "⚠️  ALSO: In the Oracle Cloud Console, add an Ingress Rule to your"
echo "   VCN Security List allowing TCP port 8080 from 0.0.0.0/0"