#!/bin/bash
echo "Running code formatting check..."
mvn spotless:check
if [ $? -ne 0 ]; then
    echo "Code formatting failed. Running formatter..."
    mvn spotless:apply
    echo "Code formatted. Please review changes and commit again."
    exit 1
fi
echo "Code formatting check passed!"
exit 0