#!/usr/bin/env bash
set -euo pipefail

# Start the calculatorServer and Vue.js frontend in background
# Place this script in project root (/home/m-yamana/my_project/java/calculator)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# ポート設定
BACKEND_PORT=${BACKEND_PORT:-8080}
FRONTEND_PORT=${FRONTEND_PORT:-5173}

# If JAVA_HOME is not set, try to detect it from /usr/bin/java
if [ -z "${JAVA_HOME:-}" ]; then
  export JAVA_HOME=$(readlink -f /usr/bin/java | sed "s:/bin/java::")
fi

echo "Using JAVA_HOME=${JAVA_HOME}"
echo "Backend port: ${BACKEND_PORT}, Frontend port: ${FRONTEND_PORT}"

# Check if ports are available
for PORT in "${BACKEND_PORT}" "${FRONTEND_PORT}"; do
  if ss -ltnp 2>/dev/null | grep -q ":[0-9]*:${PORT} \|:${PORT}\b"; then
    echo "Port ${PORT} already in use. Please stop the existing server or set *_PORT to different values." >&2
    ss -ltnp | grep ":${PORT}" || true
    exit 1
  fi
done

# Start backend (Java server)
echo "Starting backend server..."
nohup mvn -DskipTests exec:java -Dexec.mainClass="yamanyy.com.calculatorServer" > backend.log 2>&1 &
BACKEND_PID=$!
echo "$BACKEND_PID" > backend.pid

# Start frontend (Vue.js)
echo "Starting frontend server..."
cd frontend
nohup npm run dev > ../frontend.log 2>&1 &
FRONTEND_PID=$!
echo "$FRONTEND_PID" > ../frontend.pid
cd ..

# Wait briefly and verify processes
sleep 1.5

# Check backend
if ! ps -p "$BACKEND_PID" > /dev/null 2>&1; then
  echo "Backend process (pid $BACKEND_PID) failed to start. Check backend.log:" >&2
  tail -n 100 backend.log >&2
  exit 1
fi

# Check frontend
if ! ps -p "$FRONTEND_PID" > /dev/null 2>&1; then
  echo "Frontend process (pid $FRONTEND_PID) failed to start. Check frontend.log:" >&2
  tail -n 100 frontend.log >&2
  exit 1
fi

# Verify ports are bound
echo "Checking if services are listening..."
sleep 0.5

if ss -ltnp 2>/dev/null | grep -q ":${BACKEND_PORT}\b"; then
  echo "✓ Backend running (pid $BACKEND_PID)"
else
  echo "Backend started but not listening yet. Check backend.log." >&2
  tail -n 100 backend.log >&2
fi

if ss -ltnp 2>/dev/null | grep -q ":${FRONTEND_PORT}\b"; then
  echo "✓ Frontend running (pid $FRONTEND_PID)"
else
  echo "Frontend started but not listening yet. Check frontend.log." >&2
  tail -n 100 frontend.log >&2
fi

echo
echo "Logs:"
echo "- Backend : $SCRIPT_DIR/backend.log"
echo "- Frontend: $SCRIPT_DIR/frontend.log"
echo
echo "URLs:"
echo "- Backend : http://localhost:${BACKEND_PORT}"
echo "- Frontend: http://localhost:${FRONTEND_PORT}"
