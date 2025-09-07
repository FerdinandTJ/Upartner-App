#!/bin/bash

# Script untuk compile JavaApp dengan Java 24

# Set JAVA_HOME dan PATH
export JAVA_HOME="/Users/ferdinandtj/Documents/Java/Oracle_JDK-24.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

# Change to project directory
cd /Users/ferdinandtj/Desktop/Coding/JavaApp

echo "🔨 Compiling JavaApp with Java 24..."
echo "Java Version:"
java -version
echo ""
echo "Compiling source files..."

# Create target directories
mkdir -p target/classes

# Compile all Java files with MySQL JDBC Driver
javac -d target/classes -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" src/main/java/org/Ferdinand/JavaApp/**/*.java

if [ $? -eq 0 ]; then
    echo "✅ Compilation successful!"
    echo "Use ./run_app.sh to run the application"
else
    echo "❌ Compilation failed!"
    exit 1
fi
