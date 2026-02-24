#!/bin/bash
cd "$(dirname "$0")"

echo "🗑️  Clearing state..."
rm -f seen_jobs.json crawled_sites.json

echo "🔨 Building..."
mvn clean package -q

if [ $? -ne 0 ]; then
    echo "❌ Build failed"
    exit 1
fi

echo "🚀 Running crawler once..."
echo ""
java -jar target/job-crawler-1.0-SNAPSHOT.jar --once

