#!/bin/bash

# Configuration
DOCKER_CONTAINER="deLink-postgres"
DB_NAME=$DELINK_DB_NAME
DB_USER=$DELINK_DB_USERNAME
SQL_DIR="$HOME/App/deLink/deLink_main_service/src/main/resources"

# Run SQL files
echo "Running Clean_Match_Data.SQL..."
docker exec -i $DOCKER_CONTAINER psql -U $DB_USER -d $DB_NAME < "$SQL_DIR/Clean_Match_Data.SQL"

echo "Running Mock_Data.SQL..."
docker exec -i $DOCKER_CONTAINER psql -U $DB_USER -d $DB_NAME < "$SQL_DIR/Mock_Data.SQL"

echo "Done."
