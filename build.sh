#!/usr/bin/env bash
set -e
echo "Building COLLEGE LOST AND FOUND PORTAL..."

mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
rm -f sources.txt

jar cfe LostFoundPortal.jar com.lostfound.Main -C out .
echo "Build successful: LostFoundPortal.jar"
