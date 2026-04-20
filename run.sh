#!/bin/bash

mvn clean package

docker build -t currency-rate-provider:latest ./currency-rate-provider
docker build -t rate-printer:latest ./rate-printer

docker-compose up -d