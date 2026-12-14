#!/bin/sh
# Compile and start the FreshMart GUI (requires JDK 17+).
cd "$(dirname "$0")"
javac -d out $(find src -name '*.java') && java -cp out freshmart.Main
