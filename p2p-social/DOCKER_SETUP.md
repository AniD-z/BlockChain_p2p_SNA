# Docker Setup Guide for P2P Social Network

## Overview
This guide will help you run multiple P2P Social nodes using Docker containers on the same machine.

## Network Configuration
- **Docker Network**: `172.25.0.0/16`
- **Node 1**: `172.25.0.11` (exposed on host port 5687)
- **Node 2**: `172.25.0.12` (exposed on host port 5688)
- **Node 3**: `172.25.0.13` (exposed on host port 5689)

Each node runs on **port 5687 internally**, but Docker maps them to different host ports.

---

## Prerequisites

1. **Install Docker & Docker Compose**:
   ```bash
   # Check if Docker is installed
   docker --version
   docker-compose --version
   
   # If not installed, install them:
   sudo apt update
   sudo apt install docker.io docker-compose
   sudo systemctl start docker
   sudo systemctl enable docker
   
   # Add your user to docker group (to run without sudo)
   sudo usermod -aG docker $USER
   # Log out and back in for this to take effect
   ```

---

## Step-by-Step Setup

### 1. Build and Start the Nodes

```bash
# Navigate to project directory
cd /home/somebs/Desktop/p2p-social

# Build and start all nodes
docker-compose up --build -d
```

This will:
- Build the Docker image with Java and all dependencies
- Start 3 nodes in the background
- Create isolated data directories for each node

### 2. Check Running Nodes

```bash
# See all running containers
docker-compose ps

# Should show:
# p2p-node1    Up    5687/tcp
# p2p-node2    Up    5687/tcp
# p2p-node3    Up    5687/tcp
```

### 3. Access Each Node's Interactive Terminal

Open **3 separate terminal windows** and run:

**Terminal 1 - Node 1:**
```bash
docker attach p2p-node1
```

**Terminal 2 - Node 2:**
```bash
docker attach p2p-node2
```

**Terminal 3 - Node 3:**
```bash
docker attach p2p-node3
```

> **Note**: To detach without stopping the container, press `Ctrl+P` then `Ctrl+Q`

---

## Connecting Nodes Together

### Finding Node IP Addresses

Each node has a **fixed IP** in the Docker network:
- **Node 1**: `172.25.0.11`
- **Node 2**: `172.25.0.12`
- **Node 3**: `172.25.0.13`

You can also find IPs by running:
```bash
docker inspect p2p-node1 | grep IPAddress
docker inspect p2p-node2 | grep IPAddress
docker inspect p2p-node3 | grep IPAddress
```

### Connecting Nodes (From Each Node's Menu)

Once you're attached to a node's terminal:

1. **Choose option 6** (Connect IP)
2. **Enter the IP** of another node:
   - From Node 1: Connect to `172.25.0.12` (Node 2) or `172.25.0.13` (Node 3)
   - From Node 2: Connect to `172.25.0.11` (Node 1) or `172.25.0.13` (Node 3)
   - From Node 3: Connect to `172.25.0.11` (Node 1) or `172.25.0.12` (Node 2)

### Example Connection Flow

**On Node 1:**
```
----- Menu -----
1. Create Post
2. Create Private Message
3. Read Messages
4. Read Posts
5. List Peers
6. Connect IP
7. Exit
Enter your choice: 6
Enter recipient: 172.25.0.12
```

**On Node 2:**
```
Enter your choice: 6
Enter recipient: 172.25.0.11
```

Now Node 1 and Node 2 are connected! When you create posts on either node, they'll sync.

---

## Testing the Network

### 1. Create a Post on Node 1
```
Enter your choice: 1
Enter topic: Hello
Enter message: This is my first post on the decentralized network!
```

### 2. Read Posts on Node 2
```
Enter your choice: 4
```
You should see the post from Node 1!

### 3. List Peers
```
Enter your choice: 5
```
See all connected nodes in the network.

---

## Node Identification

### How to Know Which Node You're On:

1. **Container Name**: Check your terminal title or run:
   ```bash
   hostname
   ```
   Shows: `node1`, `node2`, or `node3`

2. **IP Address**: In the node menu, option 5 shows your node's IP

3. **Data Directory**: Each node has separate data:
   - Node 1: `./node1-data/`
   - Node 2: `./node2-data/`
   - Node 3: `./node3-data/`

---

## Useful Docker Commands

### View Logs
```bash
# See all logs
docker-compose logs

# Follow logs in real-time
docker-compose logs -f

# Logs for specific node
docker logs p2p-node1
```

### Start/Stop Nodes
```bash
# Stop all nodes
docker-compose down

# Start nodes (without rebuilding)
docker-compose up -d

# Restart a specific node
docker-compose restart node1

# Stop a specific node
docker-compose stop node1
```

### Execute Commands in a Node
```bash
# Open a bash shell in a running node
docker exec -it p2p-node1 /bin/bash

# Check IP inside container
docker exec -it p2p-node1 hostname -I

# List files in data directory
docker exec -it p2p-node1 ls -la /app/data
```

### Clean Up
```bash
# Stop and remove all containers
docker-compose down

# Remove containers and volumes (clears all data)
docker-compose down -v

# Remove the built image
docker rmi p2p-social_node1
```

---

## Troubleshooting

### Issue: Cannot connect nodes
**Solution**: Ensure both nodes are running and use the correct Docker network IPs (`172.25.0.x`)

### Issue: Terminal is frozen
**Solution**: The application might be waiting for input. Try pressing Enter or use `Ctrl+C` to interrupt.

### Issue: "Address already in use"
**Solution**: Another process is using the port. Stop it with:
```bash
sudo lsof -i :5687
sudo kill -9 <PID>
```

### Issue: Permission denied
**Solution**: Add your user to docker group:
```bash
sudo usermod -aG docker $USER
# Log out and back in
```

---

## Network Topology Visualization

```
┌─────────────────────────────────────────────────┐
│          Docker Network (172.25.0.0/16)         │
│                                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │   Node 1     │  │   Node 2     │  │   Node 3     │  │
│  │ 172.25.0.11  │  │ 172.25.0.12  │  │ 172.25.0.13  │  │
│  │ Port: 5687   │  │ Port: 5687   │  │ Port: 5687   │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│         │                 │                 │          │
│         └─────────────────┴─────────────────┘          │
│              P2P Blockchain Network                    │
└─────────────────────────────────────────────────────────┘
         │              │              │
    Host:5687      Host:5688      Host:5689
```

---

## Quick Reference

| Node | Container Name | Docker IP     | Host Port |
|------|---------------|---------------|-----------|
| 1    | p2p-node1     | 172.25.0.11   | 5687      |
| 2    | p2p-node2     | 172.25.0.12   | 5688      |
| 3    | p2p-node3     | 172.25.0.13   | 5689      |

**Connect to Node Terminal**: `docker attach p2p-node1`  
**Detach (keep running)**: `Ctrl+P` then `Ctrl+Q`  
**Stop container**: `Ctrl+C` (when attached)

---

## Advanced: Add More Nodes

To add a 4th node, edit `docker-compose.yml`:

```yaml
  node4:
    build: .
    container_name: p2p-node4
    hostname: node4
    networks:
      p2p-network:
        ipv4_address: 172.25.0.14
    volumes:
      - ./node4-data:/app/data
    stdin_open: true
    tty: true
    environment:
      - NODE_NAME=Node4
    ports:
      - "5690:5687"
```

Then run:
```bash
docker-compose up -d node4
docker attach p2p-node4
```

---

## Summary

1. **Build & Start**: `docker-compose up --build -d`
2. **Access Nodes**: `docker attach p2p-node1` (in separate terminals)
3. **Connect Nodes**: Use menu option 6 with IPs `172.25.0.11`, `172.25.0.12`, `172.25.0.13`
4. **Test**: Create posts on one node, read on another
5. **Stop**: `docker-compose down`

Happy testing! 🚀
