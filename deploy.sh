#!/bin/bash

# Configuration
SERVER_IP="79.72.79.205"
SERVER_USER="opc"
SSH_KEY="$HOME/Downloads/ssh-key-2026-01-15.key"
JAR_NAME="job-crawler-1.0-SNAPSHOT.jar"
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "🔨 Building JAR..."
cd "$PROJECT_DIR"
mvn clean package -q

if [ ! -f "target/$JAR_NAME" ]; then
    echo "❌ Build failed - JAR not found"
    exit 1
fi
echo "✅ Build complete"

echo ""
echo "📤 Uploading to server..."
scp -i "$SSH_KEY" "target/$JAR_NAME" "$SERVER_USER@$SERVER_IP:~/"
echo "✅ Upload complete"

echo ""
echo "🚀 Deploying on server..."
ssh -i "$SSH_KEY" "$SERVER_USER@$SERVER_IP" << 'EOF'
    # Kill existing crawler if running
    pkill -f "job-crawler" 2>/dev/null && echo "Stopped old instance" || echo "No existing instance"
    
    # Start new instance (use system Chromium)
    export CHROMIUM_PATH=/usr/bin/chromium-browser
    nohup java -jar ~/job-crawler-1.0-SNAPSHOT.jar > ~/crawler.log 2>&1 &
    
    sleep 2
    
    # Verify it's running
    if pgrep -f "job-crawler" > /dev/null; then
        echo "✅ Crawler started successfully"
        echo "📋 Process:"
        ps aux | grep "[j]ob-crawler"
    else
        echo "❌ Failed to start - check crawler.log"
        tail -20 ~/crawler.log
    fi
EOF

echo ""
echo "🎉 Deploy complete!"
echo ""
echo "Useful commands:"
echo "  View logs:  ssh -i $SSH_KEY $SERVER_USER@$SERVER_IP 'tail -f ~/crawler.log'"
echo "  Stop:       ssh -i $SSH_KEY $SERVER_USER@$SERVER_IP 'pkill -f job-crawler'"

