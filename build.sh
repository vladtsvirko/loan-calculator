#!/bin/bash

echo "Building Credit Calculator Application..."

# Build backend
echo "Building backend..."
./gradlew build -x test

# Check if Node.js is available
if command -v node &> /dev/null; then
    echo "Building frontend..."
    cd frontend
    
    # Install dependencies if node_modules doesn't exist
    if [ ! -d "node_modules" ]; then
        echo "Installing frontend dependencies..."
        npm install
    fi
    
    # Build frontend
    npm run build
    
    # Copy built frontend to backend static resources
    echo "Copying frontend build to backend..."
    mkdir -p ../src/main/resources/static
    cp -r build/* ../src/main/resources/static/
    
    cd ..
    
    # Rebuild backend with frontend included
    echo "Rebuilding backend with frontend..."
    ./gradlew build -x test
else
    echo "Node.js not found. Skipping frontend build."
    echo "Please install Node.js to build the frontend, or use Docker."
fi

echo "Build complete!"
echo "Run './gradlew bootRun' to start the application."
