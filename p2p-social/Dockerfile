# Dockerfile for P2P Social Node
FROM eclipse-temurin:17-jdk-jammy

# Install necessary tools
RUN apt-get update && apt-get install -y \
    iputils-ping \
    net-tools \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy the entire project
COPY . /app/

# Create data directory
RUN mkdir -p /app/data

# Compile Java classes
RUN javac -cp "/app/lib/*" \
    /app/src/main/backend/blockchain/*.java \
    /app/src/main/backend/crypt/*.java \
    /app/src/main/analytics/*.java \
    /app/src/main/network/*.java

# Expose the P2P port
EXPOSE 5687

# Run the application
CMD ["java", "-cp", "/app/lib/*:/app/src/main", "network.ServerUI"]
