#!/bin/bash
# ================================================================
#  Student Management System — Linux Startup Script
#  Installs Java + Maven if needed, then runs the project.
#  Data stored in smsdb.db (SQLite, no extra app needed).
# ================================================================

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
CYAN='\033[0;36m'
NC='\033[0m'

PORT=8080
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_FILE="/tmp/sms-app.log"

echo ""
echo "================================================================"
echo "  Student Management System — Linux Setup"
echo "  Database: SQLite (data saved in smsdb.db)"
echo "================================================================"
echo ""

# ── Step 1: Install Java 17 if missing ──────────────────────────
if ! command -v java &>/dev/null || ! java -version 2>&1 | grep -q "17\|21"; then
    echo -e "${YELLOW}[INFO] Java 17 not found. Installing...${NC}"

    if command -v apt-get &>/dev/null; then
        sudo apt-get update -qq
        sudo apt-get install -y -qq openjdk-17-jdk
    elif command -v dnf &>/dev/null; then
        sudo dnf install -y java-17-openjdk-devel
    elif command -v pacman &>/dev/null; then
        sudo pacman -Sy --noconfirm jdk17-openjdk
    else
        echo -e "${RED}[ERROR] Cannot auto-install Java. Please install Java 17 manually.${NC}"
        exit 1
    fi
    echo -e "${GREEN}[OK] Java installed.${NC}"
else
    echo -e "${GREEN}[OK] Java found: $(java -version 2>&1 | head -1)${NC}"
fi

# ── Step 2: Install Maven if missing ────────────────────────────
if ! command -v mvn &>/dev/null; then
    echo -e "${YELLOW}[INFO] Maven not found. Installing...${NC}"

    if command -v apt-get &>/dev/null; then
        sudo apt-get install -y -qq maven
    elif command -v dnf &>/dev/null; then
        sudo dnf install -y maven
    elif command -v pacman &>/dev/null; then
        sudo pacman -Sy --noconfirm maven
    else
        echo -e "${RED}[ERROR] Cannot auto-install Maven. Please install Maven manually.${NC}"
        exit 1
    fi
    echo -e "${GREEN}[OK] Maven installed.${NC}"
else
    echo -e "${GREEN}[OK] Maven found: $(mvn -version 2>&1 | head -1)${NC}"
fi

# ── Step 3: Install curl if missing (for health check) ──────────
if ! command -v curl &>/dev/null; then
    sudo apt-get install -y -qq curl 2>/dev/null || true
fi

# ── Step 4: Kill any process already using port 8080 ────────────
if command -v fuser &>/dev/null; then
    fuser -k ${PORT}/tcp 2>/dev/null || true
elif command -v lsof &>/dev/null; then
    kill $(lsof -t -i:${PORT}) 2>/dev/null || true
fi

# ── Step 5: Build and start the application ──────────────────────
echo ""
echo -e "${YELLOW}[INFO] Starting the application...${NC}"
echo "       First run takes 3-5 minutes (downloading dependencies)."
echo "       Logs: $LOG_FILE"
echo ""

cd "$SCRIPT_DIR"
nohup mvn spring-boot:run > "$LOG_FILE" 2>&1 &
APP_PID=$!
echo $APP_PID > /tmp/sms-app.pid
echo -e "${CYAN}[INFO] App PID: $APP_PID${NC}"

# ── Step 6: Wait for app to be ready ────────────────────────────
echo -e "${YELLOW}[INFO] Waiting for application to start...${NC}"
WAITED=0
while true; do
    if curl -s "http://localhost:${PORT}/api/admin/students" &>/dev/null; then
        break
    fi
    sleep 3
    WAITED=$((WAITED + 3))
    echo "       Still starting... (${WAITED}s elapsed)"
    if [ $WAITED -ge 180 ]; then
        echo -e "${RED}[WARN] Timeout. Check logs: tail -50 $LOG_FILE${NC}"
        break
    fi
done

# ── Step 7: Done ─────────────────────────────────────────────────
echo ""
echo "================================================================"
echo -e "${GREEN}  Application is RUNNING!${NC}"
echo "================================================================"
echo ""
echo -e "  Admin Panel  :  ${CYAN}http://localhost:${PORT}${NC}"
echo -e "  Swagger UI   :  ${CYAN}http://localhost:${PORT}/swagger-ui.html${NC}"
echo -e "  All Students :  ${CYAN}http://localhost:${PORT}/api/admin/students${NC}"
echo -e "  All Courses  :  ${CYAN}http://localhost:${PORT}/api/admin/courses${NC}"
echo ""
echo "  Login          :  admin / admin123"
echo "  Database file  :  $SCRIPT_DIR/smsdb.db  (SQLite)"
echo ""
echo "----------------------------------------------------------------"
echo "  To view live logs:   tail -f $LOG_FILE"
echo "  To stop the app:     kill \$(cat /tmp/sms-app.pid)"
echo "                  OR:  fuser -k ${PORT}/tcp"
echo "----------------------------------------------------------------"
echo ""

# Try to open browser (works on desktop Linux)
if command -v xdg-open &>/dev/null; then
    xdg-open "http://localhost:${PORT}" &>/dev/null &
fi
