HOST=${HEALTH_HOST:-localhost}
PORT=${SERVER_PORT:-8080}
TOKEN_ENDPOINT=${TOKEN_ENDPOINT:-/api/token/generate}
HEALTH_ENDPOINT=${HEALTH_ENDPOINT:-/actuator/health}

TOKEN=$(curl -s http://$HOST:$PORT$TOKEN_ENDPOINT | jq -r '.token')
STATUS=$(curl -s -o /dev/null -w "%{http_code}" -H "Authorization: Bearer $TOKEN" http://$HOST:$PORT$HEALTH_ENDPOINT)

if [ "$STATUS" -eq 200 ]; then
    exit 0
else
    exit 1
fi