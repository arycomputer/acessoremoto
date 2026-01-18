#!/bin/bash
# This script compiles and runs the ScreenServer.

# Set a default password if the environment variable is not set.
# For a more secure setup, please set the REMOTE_ACCESS_PASSWORD environment variable before running this script.
# Example: export REMOTE_ACCESS_PASSWORD="your_super_secret_password"
if [ -z "$REMOTE_ACCESS_PASSWORD" ]; then
  export REMOTE_ACCESS_PASSWORD="password"
  echo "Warning: Using default password 'password'. It is recommended to set a secure REMOTE_ACCESS_PASSWORD environment variable."
fi

mkdir -p out

echo "Compiling server files..."
javac -d out -sourcepath src/main/java src/main/java/com/example/demo/ScreenServer.java

if [ $? -ne 0 ]; then
  echo "Compilation failed. Please check for errors."
  exit 1
fi

echo "Starting server..."
java -cp out com.example.demo.ScreenServer
