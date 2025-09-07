#!/bin/bash

# Script untuk menjalankan JavaApp dengan Java 24

# Set JAVA_HOME dan PATH
export JAVA_HOME="/Users/ferdinandtj/Documents/Java/Oracle_JDK-24.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

# Change to project directory
cd /Users/ferdinandtj/Desktop/Coding/JavaApp

echo "🚀 Starting JavaApp with Java 24..."
echo "Java Version:"
java -version
echo ""
echo "Running application..."

# Run the application with MySQL JDBC Driver
java -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" org.Ferdinand.JavaApp.JavaApp
