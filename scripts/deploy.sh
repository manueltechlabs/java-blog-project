#!/usr/bin/env bash
set -euo pipefail

APP_DIR="/opt/java-blog-project"
cd "$APP_DIR"

echo "[$(date)] Pulling latest code..."
git pull origin main

echo "[$(date)] Writing secrets from environment..."
mkdir -p secrets
echo -n "$MYSQL_ROOT_PASSWORD" > secrets/mysql_root_password.txt
echo -n "$MYSQL_DATABASE" > secrets/mysql_database.txt
echo -n "$MYSQL_USER" > secrets/mysql_user.txt
echo -n "$MYSQL_PASSWORD" > secrets/mysql_password.txt
echo -n "$MAIL_USER" > secrets/mail_user.txt
echo -n "$MAIL_PASSWORD" > secrets/mail_password.txt
chmod 600 secrets/*.txt

echo "[$(date)] Building and restarting containers..."
export DOCKER_GID=$(stat -c '%g' /var/run/docker.sock)
docker compose up -d --build

echo "[$(date)] Pruning old images..."
docker image prune -f

echo "[$(date)] Deployment complete."
docker compose ps