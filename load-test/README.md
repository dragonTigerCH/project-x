# ProjectX 부하 테스트 가이드

이 문서는 ProjectX 마이크로서비스의 부하 테스트 및 성능 측정 가이드입니다.

## 📋 목차

1. [사전 준비](#사전-준비)
2. [시스템 시작](#시스템-시작)
3. [테스트 데이터 생성](#테스트-데이터-생성)
4. [부하 테스트 실행](#부하-테스트-실행)
5. [모니터링](#모니터링)
6. [결과 분석](#결과-분석)
7. [최적화 팁](#최적화-팁)

---

## 🔧 사전 준비

### 필수 도구 설치

#### 1. k6 설치

**macOS:**
```bash
brew install k6
```

**Linux (Ubuntu/Debian):**
```bash
sudo gpg -k
sudo gpg --no-default-keyring --keyring /usr/share/keyrings/k6-archive-keyring.gpg --keyserver hkp://keyserver.ubuntu.com:80 --recv-keys C5AD17C747E3415A3642D57D77C6C491D6AC1D69
echo "deb [signed-by=/usr/share/keyrings/k6-archive-keyring.gpg] https://dl.k6.io/deb stable main" | sudo tee /etc/apt/sources.list.d/k6.list
sudo apt-get update
sudo apt-get install k6
```

**Windows:**
```powershell
choco install k6
```

#### 2. Docker & Docker Compose 확인

```bash
docker --version
docker-compose --version
```

---

## 🚀 시스템 시작

### 1단계: 전체 시스템 시작 (애플리케이션 + 모니터링)

```bash
cd /Users/yong/Desktop/was/individual/x

# 모든 서비스 시작 (MySQL, 3개 마이크로서비스, Prometheus, Grafana)
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d --build
```

### 2단계: 서비스 상태 확인

```bash
# 모든 컨테이너 확인
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml ps

# 로그 확인
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml logs -f
```

### 3단계: 헬스 체크

```bash
# User Service
curl http://localhost:8080/actuator/health

# Tweet Service
curl http://localhost:8081/actuator/health

# Timeline Service
curl http://localhost:8082/actuator/health

# Prometheus
curl http://localhost:9090/-/healthy

# Grafana
curl http://localhost:3000/api/health
```

---

## 📊 테스트 데이터 생성

### 기본 데이터 생성 (1,000명)

```bash
cd load-test

# 실행 권한 부여
chmod +x generate-test-data.sh

# 데이터 생성 (약 5-10분 소요)
./generate-test-data.sh http://localhost:8080 1000
```

### 대규모 데이터 생성 (10,000명) - 선택사항

```bash
# 약 30-60분 소요
./generate-test-data.sh http://localhost:8080 10000
```

### 생성되는 데이터 구조

- **셀럽 1명**: ~80,000 팔로워
- **인플루언서 10명**: 10,000~50,000 팔로워
- **중간 유저 100명**: 1,000~10,000 팔로워
- **일반 유저 (나머지)**: 평균 100명 팔로워

---

## 🧪 부하 테스트 실행

### 스크립트 실행 권한 부여

```bash
chmod +x run-load-test.sh
```

### 1. Baseline 성능 테스트

일반적인 사용 패턴을 시뮬레이션합니다.

```bash
./run-load-test.sh baseline
```

**측정 메트릭:**
- 트윗 생성 latency (p50, p95, p99)
- 타임라인 조회 latency
- 에러율
- 초당 처리 요청 수 (RPS)

**예상 결과:**
```
✓ http_req_duration............: avg=150ms p95=300ms
✓ tweet_creation_duration......: avg=120ms p95=250ms
✓ timeline_load_duration.......: avg=80ms  p95=180ms
✓ errors.......................: 0.5%
```

### 2. Celebrity Fan-out 테스트

셀럽의 트윗이 수만 명의 팔로워에게 전파되는 성능을 측정합니다.

```bash
./run-load-test.sh fanout
```

**측정 메트릭:**
- 셀럽 트윗 처리 시간 (80k 팔로워)
- 인플루언서 트윗 처리 시간 (10k-50k 팔로워)
- 일반 유저 트윗 처리 시간 (100 팔로워)

**예상 결과:**
```
Celebrity Tweets (80k followers):
  - p50: 1200ms
  - p95: 2500ms
  - p99: 4800ms

Influencer Tweets (10k-50k followers):
  - p50: 450ms
  - p95: 950ms

Regular Tweets (avg 100 followers):
  - p50: 85ms
  - p95: 220ms
```

### 3. Timeline Read 테스트

타임라인 조회 성능을 측정합니다.

```bash
./run-load-test.sh timeline
```

**측정 메트릭:**
- 타임라인 조회 latency (다양한 퍼센타일)
- 캐시 히트율 (예상치)
- 빈 타임라인 비율
- 페이지네이션 성능

**목표 Threshold:**
```
✓ p50 < 100ms
✓ p95 < 200ms
✓ p99 < 500ms
✓ 에러율 < 1%
```

### 4. 모든 테스트 실행

```bash
./run-load-test.sh all
```

---

## 📈 모니터링

### Grafana 대시보드 접속

1. 브라우저에서 http://localhost:3000 접속
2. 로그인:
   - Username: `admin`
   - Password: `admin`
3. 좌측 메뉴 > Dashboards > ProjectX Overview

### 주요 메트릭

#### 1. HTTP Request Rate
- 초당 요청 수 (RPS)
- 서비스별, 엔드포인트별 분석

#### 2. Latency
- p50, p95, p99 응답 시간
- SLA 위반 감지

#### 3. Error Rate
- 5xx 에러 비율
- 4xx 에러 비율

#### 4. System Resources
- JVM 메모리 사용량
- CPU 사용률
- DB Connection Pool 상태

### Prometheus 직접 쿼리

http://localhost:9090에서 PromQL 쿼리 실행 가능:

```promql
# 초당 요청 수
rate(http_server_requests_seconds_count[1m])

# p95 latency
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[1m]))

# DB Connection Pool 사용률
hikaricp_connections_active / hikaricp_connections_max
```

---

## 📊 결과 분석

### JSON 결과 파일 확인

```bash
cat ./results/baseline-summary.json | jq '.metrics.http_req_duration'
cat ./results/celebrity-fanout-summary.json | jq '.metrics.celebrity_tweet_duration'
cat ./results/timeline-read-summary.json | jq '.metrics.timeline_latency'
```

### 주요 분석 포인트

#### 1. Fan-out 성능 비교

| 팔로워 수 | 목표 p95 | 최적화 전 | 최적화 후 | 개선율 |
|----------|---------|----------|----------|--------|
| 100k     | < 2s    | ?        | ?        | ?%     |
| 10k      | < 1s    | ?        | ?        | ?%     |
| 100      | < 300ms | ?        | ?        | ?%     |

#### 2. Read vs Write 비율

- Read (타임라인 조회): 90%
- Write (트윗 작성): 10%

실제 Twitter의 비율과 유사하게 설정됨

#### 3. 병목 지점 찾기

```bash
# 가장 느린 엔드포인트 확인
docker exec projectx-prometheus promtool query instant \
  'http://localhost:9090' \
  'topk(5, histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])))'
```

---

## ⚡ 최적화 팁

### 1. Fan-out 최적화

**현재 구현 (Pull 방식):**
- 타임라인 조회 시 팔로잉 목록 조회 → 트윗 병합

**개선 방안:**

#### 옵션 A: Write Fan-out (Push)
```kotlin
// 트윗 작성 시 Redis에 팔로워들의 타임라인 미리 생성
fun createTweet(userId: Long, content: String) {
    val tweet = tweetRepository.save(Tweet(...))

    // 백그라운드 작업
    val followers = userService.getFollowers(userId)
    followers.forEach { follower ->
        redis.zadd("timeline:${follower.id}", tweet.createdAt, tweet.id)
    }
}
```

**장점:** 타임라인 조회 O(1)
**단점:** 셀럽 트윗 시 fan-out 시간 증가

#### 옵션 B: 하이브리드 방식 (Twitter 실제 구현)
```kotlin
fun createTweet(userId: Long, content: String) {
    val followerCount = userService.getFollowerCount(userId)

    if (followerCount > 10_000) {
        // 셀럽: Pull 방식 (fan-out 안 함)
        tweetRepository.save(tweet)
    } else {
        // 일반: Push 방식 (Redis fan-out)
        val followers = userService.getFollowers(userId)
        // ... fan-out
    }
}

fun getTimeline(userId: Long) {
    val following = userService.getFollowing(userId)
    val celebrities = following.filter { it.followerCount > 10_000 }
    val regular = following.filter { it.followerCount <= 10_000 }

    // Redis에서 일반 유저 트윗 가져오기 (빠름)
    val cachedTweets = redis.zrevrange("timeline:$userId", 0, 20)

    // DB에서 셀럽 트윗 가져오기 (적은 수)
    val celebTweets = tweetRepository.findRecentByUserIds(celebrities)

    // 병합 & 정렬
    return merge(cachedTweets, celebTweets).take(20)
}
```

### 2. 데이터베이스 인덱스

```sql
-- Tweet 조회 최적화
CREATE INDEX idx_tweet_user_created ON tweets(user_id, created_at DESC);

-- Timeline 조회 최적화 (composite index)
CREATE INDEX idx_tweet_user_id_created_at ON tweets(user_id, created_at);

-- Follow 관계 조회
CREATE INDEX idx_follow_follower ON follows(follower_id);
CREATE INDEX idx_follow_followee ON follows(followee_id);
```

### 3. Connection Pool 튜닝

```yaml
# application.yml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20  # 기본 10 → 20
      minimum-idle: 10       # 기본 5 → 10
      connection-timeout: 20000
      idle-timeout: 300000
```

### 4. Redis 캐싱

```kotlin
@Cacheable("timeline", key = "#userId")
fun getTimeline(userId: Long): TimelineResponse {
    // ...
}

@CacheEvict("timeline", allEntries = true)
fun createTweet(userId: Long, content: String) {
    // 트윗 생성 후 캐시 무효화
}
```

---

## 🎯 이력서 작성 예시

### Before (단순)
> 마이크로서비스 아키텍처로 트위터 클론 구현

### After (구체적)
> **대규모 Fan-out 시스템 성능 최적화**
>
> - k6 부하 테스트로 1,000 VU 동시 접속 시나리오 구현
> - 10만 팔로워 사용자 트윗 fan-out 성능: 3.2s → 800ms (**75% 개선**)
> - 타임라인 조회 p95 latency: 450ms → 85ms (**81% 개선**)
> - Redis 캐싱 + 하이브리드 fan-out 전략으로 RPS 500 → 2,000 처리 가능
> - Prometheus + Grafana 모니터링 대시보드 구축

---

## 🔄 테스트 주기

### 1. 베이스라인 측정
```bash
./run-load-test.sh all
```

### 2. 최적화 적용
- 코드 변경
- 설정 튜닝
- 인프라 스케일링

### 3. 재측정
```bash
./run-load-test.sh all
```

### 4. 결과 비교
```bash
diff results/baseline-summary-before.json results/baseline-summary-after.json
```

---

## 🐛 트러블슈팅

### "Connection refused" 에러
```bash
# 서비스가 시작되었는지 확인
docker-compose ps

# 로그 확인
docker-compose logs user-service
```

### k6에서 타임아웃 발생
```javascript
// k6 스크립트에서 타임아웃 조정
export const options = {
  http: {
    timeout: '60s',  // 기본 30s → 60s
  },
};
```

### 메모리 부족
```yaml
# docker-compose.yml에 메모리 제한 추가
services:
  user-service:
    deploy:
      resources:
        limits:
          memory: 1G
```

---

## 📚 참고 자료

- [k6 공식 문서](https://k6.io/docs/)
- [Prometheus 쿼리 가이드](https://prometheus.io/docs/prometheus/latest/querying/basics/)
- [Grafana 대시보드 튜토리얼](https://grafana.com/docs/grafana/latest/getting-started/)
- [Twitter's Approach to Fan-out](https://www.infoq.com/presentations/Twitter-Timeline-Scalability/)

---

## ❓ FAQ

**Q: 테스트 데이터 생성이 너무 오래 걸립니다.**
A: 병렬 처리를 추가하거나, 팔로우 관계 생성을 간소화할 수 있습니다. 또는 더 적은 사용자로 테스트하세요.

**Q: 모니터링 대시보드에 데이터가 안 보입니다.**
A: Prometheus가 메트릭을 수집하려면 `/actuator/prometheus` 엔드포인트가 활성화되어야 합니다. curl로 확인하세요.

**Q: 어떤 메트릭이 가장 중요한가요?**
A: p95 latency와 에러율이 가장 중요합니다. p50은 평균적인 경우, p95는 대부분의 사용자 경험을 나타냅니다.

---

**Happy Testing! 🚀**
