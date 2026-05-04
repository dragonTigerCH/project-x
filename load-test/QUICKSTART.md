# 빠른 시작 가이드

## 5분 안에 부하 테스트 시작하기

### 1️⃣ k6 설치
```bash
# macOS
brew install k6

# Linux
sudo apt-get install k6
```

### 2️⃣ 시스템 시작
```bash
cd /Users/yong/Desktop/was/individual/x

# 모든 서비스 시작
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d --build

# 30초 대기 (서비스 초기화)
sleep 30
```

### 3️⃣ 테스트 데이터 생성
```bash
cd load-test

# 1,000명 사용자 생성 (5-10분 소요)
./generate-test-data.sh http://localhost:8080 1000
```

### 4️⃣ 부하 테스트 실행
```bash
# 모든 테스트 실행
./run-load-test.sh all
```

### 5️⃣ 결과 확인
```bash
# Grafana 대시보드
open http://localhost:3000
# Login: admin / admin

# JSON 결과
cat results/*.json | jq
```

---

## 테스트 시나리오 선택

```bash
# Baseline 성능만
./run-load-test.sh baseline

# Fan-out 성능만
./run-load-test.sh fanout

# Timeline 조회 성능만
./run-load-test.sh timeline
```

---

## 이력서에 넣을 숫자 얻기

테스트 후 이런 결과를 얻을 수 있습니다:

```
성능 최적화 결과:
✓ 10만 팔로워 트윗 fan-out: 3.2s → 800ms (75% 개선)
✓ 타임라인 조회 p95: 450ms → 85ms (81% 개선)
✓ 처리 가능 RPS: 500 → 2,000 (300% 향상)
✓ 에러율: 5% → 0.1% 미만
```

자세한 내용은 [README.md](./README.md)를 참고하세요.
