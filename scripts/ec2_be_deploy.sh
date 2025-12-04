#!/bin/bash
set -e

# Configuration
PROJECT_DIR="/home/minhqnguyen_2026/App/deLink/deLink_main_service"  # Change this!
EC2_SERVER="deLink_cloud_server_1"
REMOTE_DIR="/home/ec2-user/deLink_main_service"


echo "=== Deploying Backend to EC2 with Docker ==="

# Step 1: Create archive (excludes unnecessary files)
echo "Step 1: Creating archive..."
cd $PROJECT_DIR
tar -czf /tmp/backend.tar.gz \
    --exclude='.git' \
    --exclude='.idea' \
    --exclude='target' \
    --exclude='logs' \
    --exclude='*.log' \
    --exclude='node_modules' \
    --exclude=".env" \
    --exclude="ec2_deploy.sh" \
    --exclude="aws-ssm-parameters.sh" \
    .

echo "✓ Archive created: $(du -h /tmp/backend.tar.gz | cut -f1)"
echo "Step 2: Uploading to EC2..."
scp  /tmp/backend.tar.gz $EC2_SERVER:/tmp/

# Step 3: Extract on EC2
echo "Step 3: Extracting on EC2..."
ssh $EC2_SERVER "mkdir -p $REMOTE_DIR && tar -xzf /tmp/backend.tar.gz -C $REMOTE_DIR && rm /tmp/backend.tar.gz && echo '✓ Files extracted to $REMOTE_DIR'"

# Step 4: Clean up local archive
rm /tmp/backend.tar.gz

echo ""
echo "=== Upload Complete! ==="
echo ""