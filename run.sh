#!/bin/bash

# Shortest Path Finder - Build & Run Script

echo ""
echo "==================================="
echo " Shortest Path Finder - Build & Run"
echo "==================================="
echo ""

# Create bin directory
mkdir -p bin

echo "[1/3] Compiling Java files..."
javac -d bin src/main/java/com/pathfinder/*.java

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed!"
    echo "Make sure Java JDK is installed."
    echo ""
    exit 1
fi

echo "[2/3] Compilation successful!"
echo ""
echo "[3/3] Starting server..."
echo ""
echo "==================================="
echo " Server is running!"
echo " Open: http://localhost:8080"
echo "==================================="
echo ""

java -cp bin com.pathfinder.PathFinderServer
