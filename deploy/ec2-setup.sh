#!/bin/bash
# ============================================
# EC2 Instance Setup Script
# Run this on a fresh Amazon Linux 2023 or Ubuntu 22.04 EC2 instance
# Usage: chmod +x ec2-setup.sh && ./ec2-setup.sh
# ============================================

set -e

echo "=========================================="
echo "  StudentHub - EC2 Instance Setup"
echo "=========================================="

# Detect OS
if [ -f /etc/os-release ]; then
    . /etc/os-release
    OS=$ID
fi

echo "[1/4] Updating system packages..."
if [ "$OS" = "amzn" ] || [ "$OS" = "rhel" ]; then
    sudo yum update -y
elif [ "$OS" = "ubuntu" ] || [ "$OS" = "debian" ]; then
    sudo apt-get update -y && sudo apt-get upgrade -y
fi

echo "[2/4] Installing Docker..."
if ! command -v docker &> /dev/null; then
    if [ "$OS" = "amzn" ]; then
        sudo yum install -y docker
        sudo systemctl start docker
        sudo systemctl enable docker
        sudo usermod -aG docker $USER
    elif [ "$OS" = "ubuntu" ] || [ "$OS" = "debian" ]; then
        sudo apt-get install -y ca-certificates curl gnupg
        sudo install -m 0755 -d /etc/apt/keyrings
        curl -fsSL https://download.docker.com/linux/$OS/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
        sudo chmod a+r /etc/apt/keyrings/docker.gpg
        echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/$OS $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
        sudo apt-get update -y
        sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
        sudo usermod -aG docker $USER
    fi
    echo "Docker installed successfully!"
else
    echo "Docker already installed."
fi

echo "[3/4] Installing Docker Compose..."
if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    if [ "$OS" = "amzn" ]; then
        sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
        sudo chmod +x /usr/local/bin/docker-compose
    fi
    echo "Docker Compose installed!"
else
    echo "Docker Compose already installed."
fi

echo "[4/4] Installing Git..."
if ! command -v git &> /dev/null; then
    if [ "$OS" = "amzn" ] || [ "$OS" = "rhel" ]; then
        sudo yum install -y git
    elif [ "$OS" = "ubuntu" ] || [ "$OS" = "debian" ]; then
        sudo apt-get install -y git
    fi
fi

echo ""
echo "=========================================="
echo "  Setup Complete!"
echo "=========================================="
echo ""
echo "IMPORTANT: Log out and log back in for Docker group changes to take effect."
echo ""
echo "Next steps:"
echo "  1. Clone your project: git clone <your-repo-url>"
echo "  2. cd into the project directory"
echo "  3. Create .env file with your AWS credentials:"
echo "     cp .env.example .env && nano .env"
echo "  4. Start the application:"
echo "     docker compose up -d --build"
echo "  5. Access at: http://<EC2_PUBLIC_IP>:8080"
echo ""
echo "Make sure your EC2 Security Group allows inbound traffic on port 8080!"
echo "=========================================="
