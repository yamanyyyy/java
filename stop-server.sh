#!/usr/bin/env bash
set -euo pipefail

# Stop both calculator server and Vue.js frontend if they are running
# Place this script in project root (/home/m-yamana/my_project/java/calculator)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Function to stop a service
stop_service() {
  local pidfile=$1
  local name=$2
  local port=$3
  
  if [ ! -f "$pidfile" ]; then
    echo "⚠ $name not running (no $pidfile found)"
    echo "If service is still running, find it with: ss -ltnp | grep ':$port'"
    return 0
  fi

  local pid
  pid=$(cat "$pidfile")
  if ! ps -p "$pid" > /dev/null 2>&1; then
    echo "⚠ $name (pid $pid) not running (process not found)"
    rm -f "$pidfile"
    return 0
  fi

  echo "Stopping $name (pid $pid)..."
  kill "$pid"
  rm -f "$pidfile"
  echo "✓ $name stopped"
}

# Stop both services
stop_service "backend.pid" "Backend server" "8080"
stop_service "frontend.pid" "Frontend server" "5173"

echo "All services stopped"
