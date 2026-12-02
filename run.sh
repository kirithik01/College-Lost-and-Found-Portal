#!/usr/bin/env bash
set -e
if [ ! -f LostFoundPortal.jar ]; then
    ./build.sh
fi
echo "Starting COLLEGE LOST AND FOUND PORTAL on http://localhost:8080 ..."
java -jar LostFoundPortal.jar
