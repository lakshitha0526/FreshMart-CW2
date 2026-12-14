#!/bin/sh
# Compile and run the automated tests (requires JDK 17+).
cd "$(dirname "$0")"
javac -d out $(find src test -name '*.java') && java -cp out freshmart.FreshMartTests
