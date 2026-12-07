#!/usr/bin/env bash
# AICLOPS launcher for Linux (local VM / AWS EC2).
#   ./run.sh                      -> menu with ready-made tests
#   ./run.sh <log-file> [options] -> analyse a file directly (same options as the JAR)
set -u
cd "$(dirname "$0")"

if [ ! -f target/aiclops.jar ]; then
    echo "Building AICLOPS for the first time..."
    mvn -q -B package || { echo "Build failed."; exit 1; }
fi

if [ $# -gt 0 ]; then
    exec java -jar target/aiclops.jar "$@"
fi

while true; do
    echo
    echo "=============================================="
    echo " AICLOPS - choose a test"
    echo "=============================================="
    echo " 1  Java application log   (samples/app-errors.log)"
    echo " 2  Server log             (samples/server-issues.log)"
    echo " 3  Healthy log            (samples/clean.log)"
    echo " 4  Paste your own log text"
    echo " 5  Analyse another log file"
    echo " 6  Run the unit tests"
    echo " 7  Rebuild the application"
    echo " q  Quit"
    read -r -p "Your choice: " pick || exit 0
    case "$pick" in
        1) java -jar target/aiclops.jar samples/app-errors.log --max-lines 2 ;;
        2) java -jar target/aiclops.jar samples/server-issues.log --max-lines 2 ;;
        3) java -jar target/aiclops.jar samples/clean.log ;;
        4) java -jar target/aiclops.jar --paste ;;
        5) read -r -p "Path of the log file: " f && java -jar target/aiclops.jar "$f" ;;
        6) mvn -B test ;;
        7) mvn -q -B clean package ;;
        q|Q) exit 0 ;;
        *) echo "Unknown choice." ;;
    esac
    read -r -p "Press Enter to continue..." _ || exit 0
done
