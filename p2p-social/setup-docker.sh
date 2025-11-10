#!/bin/bash

# P2P Social - Docker Installation and Setup Script
# This script will install Docker and set up the P2P Social network

set -e  # Exit on error

echo "========================================="
echo "  P2P Social - Docker Setup"
echo "========================================="
echo ""

# Check if running as root
if [ "$EUID" -eq 0 ]; then 
    echo "Please do NOT run this script as root/sudo"
    echo "The script will ask for sudo password when needed"
    exit 1
fi

# Function to check if Docker is installed
check_docker() {
    if command -v docker &> /dev/null; then
        echo "✓ Docker is already installed"
        docker --version
        return 0
    else
        return 1
    fi
}

# Function to install Docker
install_docker() {
    echo "Installing Docker..."
    sudo apt update
    sudo apt install -y docker.io docker-compose
    
    # Start and enable Docker service
    sudo systemctl start docker
    sudo systemctl enable docker
    
    echo "✓ Docker installed successfully"
}

# Function to add user to docker group
setup_docker_permissions() {
    if groups $USER | grep -q '\bdocker\b'; then
        echo "✓ User already in docker group"
    else
        echo "Adding $USER to docker group..."
        sudo usermod -aG docker $USER
        echo "✓ Added to docker group"
        echo ""
        echo "⚠️  IMPORTANT: You need to log out and log back in for docker group changes to take effect!"
        echo "   After logging back in, run this script again to continue."
        exit 0
    fi
}

# Function to create data directories
create_data_dirs() {
    echo "Creating data directories..."
    mkdir -p node1-data node2-data node3-data
    echo "✓ Data directories created"
}

# Function to build and start containers
start_containers() {
    echo ""
    echo "Building and starting P2P Social nodes..."
    echo "This may take a few minutes on first run..."
    docker-compose up --build -d
    
    echo ""
    echo "✓ All nodes started successfully!"
}

# Function to show connection info
show_info() {
    echo ""
    echo "========================================="
    echo "  P2P Social Network Started!"
    echo "========================================="
    echo ""
    echo "Three nodes are now running:"
    echo ""
    echo "  Node 1: 172.25.0.11 (host port 5687)"
    echo "  Node 2: 172.25.0.12 (host port 5688)"
    echo "  Node 3: 172.25.0.13 (host port 5689)"
    echo ""
    echo "To connect to each node, open separate terminals and run:"
    echo ""
    echo "  Terminal 1: docker attach p2p-node1"
    echo "  Terminal 2: docker attach p2p-node2"
    echo "  Terminal 3: docker attach p2p-node3"
    echo ""
    echo "To connect nodes together:"
    echo "  1. Use menu option 6 (Connect IP)"
    echo "  2. Enter IP: 172.25.0.11, 172.25.0.12, or 172.25.0.13"
    echo ""
    echo "To detach without stopping: Ctrl+P then Ctrl+Q"
    echo "To stop all nodes: docker-compose down"
    echo ""
    echo "See DOCKER_SETUP.md for detailed instructions"
    echo "========================================="
}

# Main execution
main() {
    # Check and install Docker if needed
    if ! check_docker; then
        install_docker
        setup_docker_permissions
    else
        # Docker is installed, check permissions
        if ! groups $USER | grep -q '\bdocker\b'; then
            setup_docker_permissions
        fi
    fi
    
    # Create directories
    create_data_dirs
    
    # Start containers
    start_containers
    
    # Show info
    show_info
}

# Run main function
main
