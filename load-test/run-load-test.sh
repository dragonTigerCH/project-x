#!/bin/bash

# k6 부하 테스트 실행 스크립트

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 결과 디렉토리 생성
mkdir -p ./results

# 환경 변수 설정
export USER_SERVICE_URL=${USER_SERVICE_URL:-"http://localhost:8080"}
export TWEET_SERVICE_URL=${TWEET_SERVICE_URL:-"http://localhost:8081"}
export TIMELINE_SERVICE_URL=${TIMELINE_SERVICE_URL:-"http://localhost:8082"}
export CELEB_USER_ID=${CELEB_USER_ID:-"1"}

# 테스트 종류 선택
TEST_TYPE=${1:-"all"}

echo "=================================================="
echo -e "${GREEN}k6 부하 테스트 시작${NC}"
echo "=================================================="
echo "Environment:"
echo "  - User Service: $USER_SERVICE_URL"
echo "  - Tweet Service: $TWEET_SERVICE_URL"
echo "  - Timeline Service: $TIMELINE_SERVICE_URL"
echo "  - Celebrity User ID: $CELEB_USER_ID"
echo ""

# k6 설치 확인
if ! command -v k6 &> /dev/null; then
    echo -e "${RED}Error: k6가 설치되어 있지 않습니다.${NC}"
    echo ""
    echo "설치 방법:"
    echo "  macOS: brew install k6"
    echo "  Linux: sudo gpg -k && sudo gpg --no-default-keyring --keyring /usr/share/keyrings/k6-archive-keyring.gpg --keyserver hkp://keyserver.ubuntu.com:80 --recv-keys C5AD17C747E3415A3642D57D77C6C491D6AC1D69 && echo 'deb [signed-by=/usr/share/keyrings/k6-archive-keyring.gpg] https://dl.k6.io/deb stable main' | sudo tee /etc/apt/sources.list.d/k6.list && sudo apt-get update && sudo apt-get install k6"
    echo "  Windows: choco install k6"
    echo ""
    exit 1
fi

# 서비스 헬스 체크
echo -e "${YELLOW}[1/4] 서비스 헬스 체크...${NC}"
check_service() {
    local url=$1
    local name=$2

    if curl -s -f -o /dev/null "$url/actuator/health" 2>/dev/null || \
       curl -s -f -o /dev/null "$url" 2>/dev/null; then
        echo -e "  ✓ $name: ${GREEN}OK${NC}"
        return 0
    else
        echo -e "  ✗ $name: ${RED}FAILED${NC}"
        return 1
    fi
}

all_healthy=true
check_service "$USER_SERVICE_URL" "User Service" || all_healthy=false
check_service "$TWEET_SERVICE_URL" "Tweet Service" || all_healthy=false
check_service "$TIMELINE_SERVICE_URL" "Timeline Service" || all_healthy=false

if [ "$all_healthy" = false ]; then
    echo -e "\n${RED}Error: 일부 서비스가 응답하지 않습니다. docker-compose up -d를 실행했는지 확인하세요.${NC}"
    exit 1
fi

echo ""

# 테스트 함수
run_test() {
    local test_file=$1
    local test_name=$2

    echo -e "${GREEN}Starting: $test_name${NC}"
    echo "  File: $test_file"
    echo "  Time: $(date '+%Y-%m-%d %H:%M:%S')"
    echo ""

    k6 run "$test_file"

    echo ""
    echo -e "${GREEN}Completed: $test_name${NC}"
    echo "=================================================="
    echo ""
}

# 테스트 실행
case $TEST_TYPE in
    "baseline")
        echo -e "${YELLOW}[2/4] Baseline 테스트 실행${NC}"
        run_test "./k6/baseline-test.js" "Baseline Performance Test"
        ;;

    "fanout")
        echo -e "${YELLOW}[2/4] Celebrity Fan-out 테스트 실행${NC}"
        run_test "./k6/celebrity-fanout-test.js" "Celebrity Fan-out Test"
        ;;

    "timeline")
        echo -e "${YELLOW}[2/4] Timeline Read 테스트 실행${NC}"
        run_test "./k6/timeline-read-test.js" "Timeline Read Performance Test"
        ;;

    "all")
        echo -e "${YELLOW}[2/4] 모든 테스트 순차 실행${NC}"
        echo ""

        run_test "./k6/baseline-test.js" "1. Baseline Performance Test"
        sleep 10  # 테스트 간 쿨다운

        run_test "./k6/celebrity-fanout-test.js" "2. Celebrity Fan-out Test"
        sleep 10

        run_test "./k6/timeline-read-test.js" "3. Timeline Read Performance Test"
        ;;

    *)
        echo -e "${RED}Error: 알 수 없는 테스트 타입: $TEST_TYPE${NC}"
        echo ""
        echo "사용법: $0 [baseline|fanout|timeline|all]"
        echo ""
        echo "예시:"
        echo "  $0 baseline  # Baseline 테스트만 실행"
        echo "  $0 fanout    # Fan-out 테스트만 실행"
        echo "  $0 timeline  # Timeline 테스트만 실행"
        echo "  $0 all       # 모든 테스트 실행 (기본값)"
        exit 1
        ;;
esac

echo ""
echo "=================================================="
echo -e "${GREEN}모든 테스트 완료!${NC}"
echo "=================================================="
echo ""
echo "결과 파일:"
ls -lh ./results/*.json 2>/dev/null || echo "  (결과 파일 없음)"
echo ""
echo "다음 단계:"
echo "  1. ./results/*.json 파일에서 상세 메트릭 확인"
echo "  2. Grafana 대시보드에서 실시간 메트릭 확인 (http://localhost:3000)"
echo "  3. 최적화 후 테스트 재실행하여 개선 효과 측정"
echo ""
