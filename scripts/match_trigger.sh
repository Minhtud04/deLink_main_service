#!/bin/bash

ENDPOINT="/api/v1/match/admin/trigger"
URL="http://10.1.11.26:8081"
curl -X POST "${URL}${ENDPOINT}"