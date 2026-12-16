#!/bin/bash
set -euo pipefail

endpoint_url=http://localhost:4566

echo "Create SQS queue"
aws sqs create-queue --queue-name book-event-queue --endpoint-url "$endpoint_url"

echo "Create DynamoDB book table"
aws dynamodb create-table \
    --table-name book \
    --attribute-definitions \
        AttributeName=isbn,AttributeType=S \
        AttributeName=category,AttributeType=S \
        AttributeName=authorLastName,AttributeType=S \
        AttributeName=publisher,AttributeType=S \
    --key-schema \
        AttributeName=isbn,KeyType=HASH \
    --provisioned-throughput \
        ReadCapacityUnits=5,WriteCapacityUnits=5 \
    --endpoint-url "$endpoint_url" \
    --global-secondary-indexes \
    "[
        {
            \"IndexName\": \"category-index\",
            \"KeySchema\": [
                {\"AttributeName\":\"category\",\"KeyType\":\"HASH\"},
                {\"AttributeName\":\"publisher\",\"KeyType\":\"RANGE\"},
                {\"AttributeName\":\"authorLastName\",\"KeyType\":\"RANGE\"}
            ],
            \"Projection\":{
                \"ProjectionType\":\"ALL\"
            },
            \"ProvisionedThroughput\": {
                \"ReadCapacityUnits\": 5,
                \"WriteCapacityUnits\": 5
            }
        },
        {
            \"IndexName\": \"authorLastName-index\",
            \"KeySchema\": [
                {\"AttributeName\":\"authorLastName\",\"KeyType\":\"HASH\"},
                {\"AttributeName\":\"publisher\",\"KeyType\":\"RANGE\"},
                {\"AttributeName\":\"category\",\"KeyType\":\"RANGE\"}
            ],
            \"Projection\":{
                \"ProjectionType\":\"ALL\"
            },
            \"ProvisionedThroughput\": {
                \"ReadCapacityUnits\": 5,
                \"WriteCapacityUnits\": 5
            }
        },
        {
            \"IndexName\": \"publisher-index\",
            \"KeySchema\": [
                {\"AttributeName\":\"publisher\",\"KeyType\":\"HASH\"},
                {\"AttributeName\":\"category\",\"KeyType\":\"RANGE\"},
                {\"AttributeName\":\"authorLastName\",\"KeyType\":\"RANGE\"}
            ],
            \"Projection\":{
                \"ProjectionType\":\"ALL\"
            },
            \"ProvisionedThroughput\": {
                \"ReadCapacityUnits\": 5,
                \"WriteCapacityUnits\": 5
            }
        }
    ]"

echo "Create DynamoDB person table"
aws dynamodb create-table \
    --table-name person \
    --attribute-definitions \
        AttributeName=id,AttributeType=S \
    --key-schema \
        AttributeName=id,KeyType=HASH \
    --provisioned-throughput \
        ReadCapacityUnits=5,WriteCapacityUnits=5 \
    --endpoint-url "$endpoint_url"

stream_arn=$(aws dynamodb describe-table \
    --table-name person \
    --query 'Table.LatestStreamArn' --output text \
    --endpoint-url "$endpoint_url")


echo "Create Parameter Store"
aws ssm put-parameter \
    --name "/config/floci-aws-local/env-value" \
    --value "local" \
    --type String \
    --endpoint-url "$endpoint_url"

# Example of outbox pattern
echo "Create DynamoDB order table"
aws dynamodb create-table \
    --table-name order \
    --attribute-definitions AttributeName=orderId,AttributeType=S \
    --key-schema AttributeName=orderId,KeyType=HASH \
    --provisioned-throughput ReadCapacityUnits=5,WriteCapacityUnits=5 \
    --stream-specification StreamEnabled=true,StreamViewType=NEW_AND_OLD_IMAGES \
    --endpoint-url "$endpoint_url"


aws dynamodb create-table \
    --table-name outboxevent \
    --attribute-definitions \
        AttributeName=eventId,AttributeType=S \
        AttributeName=aggregationTypeStatus,AttributeType=S \
        AttributeName=nextAttemptAt,AttributeType=N \
    --key-schema AttributeName=eventId,KeyType=HASH \
    --provisioned-throughput ReadCapacityUnits=5,WriteCapacityUnits=5 \
    --endpoint-url "$endpoint_url" \
    --global-secondary-indexes \
            "[
                {
                    \"IndexName\": \"aggregationTypeStatus-index\",
                    \"KeySchema\": [
                        {\"AttributeName\":\"aggregationTypeStatus\",\"KeyType\":\"HASH\"},
                        {\"AttributeName\":\"nextAttemptAt\",\"KeyType\":\"RANGE\"}
                    ],
                    \"Projection\":{
                        \"ProjectionType\":\"ALL\"
                    },
                    \"ProvisionedThroughput\": {
                        \"ReadCapacityUnits\": 5,
                        \"WriteCapacityUnits\": 5
                    }
                }
            ]"

echo "Enable TTL on DynamoDB outboxevent table"
aws dynamodb wait table-exists \
    --table-name outboxevent \
    --endpoint-url "$endpoint_url"
aws dynamodb update-time-to-live \
    --table-name outboxevent \
    --time-to-live-specification Enabled=true,AttributeName=ttl \
    --endpoint-url "$endpoint_url"

stream_arn=$(aws dynamodb describe-table \
    --table-name order \
    --query 'Table.LatestStreamArn' --output text \
    --endpoint-url "$endpoint_url")

echo "Create DynamoDB stream destination queue"
queue_url=$(aws sqs create-queue \
    --queue-name from-order-to-payment-queue \
    --query QueueUrl --output text \
    --endpoint-url "$endpoint_url")
queue_arn=$(aws sqs get-queue-attributes \
    --queue-url "$queue_url" \
    --attribute-names QueueArn \
    --query 'Attributes.QueueArn' --output text \
    --endpoint-url "$endpoint_url")

echo "Create EventBridge Pipe from DynamoDB INSERT events to SQS"
aws pipes create-pipe \
    --name order-inserts-to-sqs \
    --desired-state RUNNING \
    --source "$stream_arn" \
    --source-parameters \
        '{
            "DynamoDBStreamParameters": {
                "StartingPosition": "TRIM_HORIZON",
                "BatchSize": 1
            },
            "FilterCriteria": {
                "Filters": [
                    {
                        "Pattern": "{\"eventName\":[\"INSERT\"]}"
                    }
                ]
            }
        }' \
    --target "$queue_arn" \
    --target-parameters \
        '{
            "InputTemplate": "{\"orderId\":<$.dynamodb.NewImage.orderId.S>,\"amount\":<$.dynamodb.NewImage.price.N>}"
        }' \
    --role-arn arn:aws:iam::000000000000:role/order-inserts-to-sqs \
    --endpoint-url "$endpoint_url"

