# Project X - 트위터 클론 분산 시스템

MSA(Microservices Architecture) 기반의 트위터 클론 프로젝트

## 프로젝트 목표

- MySQL로 시작하여 성능 병목을 직접 경험
- 실제 트래픽 증가에 따른 NoSQL 마이그레이션 시점 학습
- 마이크로서비스 아키텍처 패턴 이해 및 구현

## 프로젝트 구조

```
x/
├── services/
│   └── user-service/      # Phase 1: 사용자 관리 서비스 ✅
│       ├── src/
│       ├── build.gradle.kts
│       └── README.md
├── docker-compose.yml     # 인프라 설정 (MySQL, Redis, Kafka 등)
├── architecture.md        # 전체 시스템 아키텍처 설계
├── PHASE1.md             # Phase 1 상세 구현 계획
└── README.md             # 이 파일
```

## 기술 스택

### Backend
- **언어**: Kotlin
- **프레임워크**: Spring Boot 4.0.3
- **빌드 도구**: Gradle Kotlin DSL
- **Java**: 21

### 인프라 (Phase별 추가)
- **Database**: MySQL 8.0 (Phase 1)
- **Cache**: Redis (Phase 3)
- **Message Queue**: Apache Kafka (Phase 3)
- **Search**: Elasticsearch (Phase 4)
- **Container**: Docker & Docker Compose

## 구현 단계

### ✅ Phase 1: User Service (완료)
- [x] 사용자 CRUD
- [x] 팔로우/언팔로우
- [x] 팔로워/팔로잉 목록 조회
- [x] REST API
- [x] 전역 예외 처리

**상세 내용**: [PHASE1.md](./PHASE1.md) 참조
**서비스 문서**: [services/user-service/README.md](./services/user-service/README.md)

### 🔜 Phase 2: Tweet & Timeline Service
- [ ] Tweet CRUD
- [ ] 타임라인 생성 (Pull 방식)
- [ ] JWT 인증 추가
- [ ] 서비스 간 통신

### 🔜 Phase 3: 캐싱 및 메시징
- [ ] Redis 캐싱 전략
- [ ] Kafka 이벤트 기반 통신
- [ ] Fan-out 서비스
- [ ] 성능 측정 및 모니터링

### 🔜 Phase 4: 검색 및 확장
- [ ] Elasticsearch 통합
- [ ] 검색 기능 구현
- [ ] API Gateway 추가
- [ ] 부하 테스트

### 🔜 Phase 5-6: 최적화
- [ ] NoSQL 마이그레이션 (DynamoDB)
- [ ] 성능 최적화
- [ ] 모니터링 대시보드 (Prometheus + Grafana)

## 빠른 시작

### 1. MySQL 컨테이너 실행

```bash
docker-compose up -d
```

### 2. User Service 실행

```bash
cd services/user-service
./gradlew bootRun
```

### 3. API 테스트

```bash
# 사용자 생성
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "password123",
    "bio": "Software Engineer"
  }'

# 사용자 조회
curl http://localhost:8080/api/v1/users/1
```

더 많은 테스트는 [services/user-service/api-test.http](./services/user-service/api-test.http) 참조

## 아키텍처

전체 시스템 아키텍처는 [architecture.md](./architecture.md) 참조

### 주요 설계 결정

1. **MySQL 우선 접근**
   - 복잡도 최소화
   - 병목 지점 직접 경험
   - NoSQL 마이그레이션 학습

2. **마이크로서비스 분리**
   - User Service: 사용자 관리, 인증
   - Tweet Service: 트윗 생성/조회
   - Timeline Service: 타임라인 생성
   - Search Service: 검색 기능
   - Notification Service: 실시간 알림

3. **단계적 복잡도 증가**
   - Phase 1-2: 기본 기능 + MySQL
   - Phase 3: 캐싱 + 메시징
   - Phase 4-5: 검색 + NoSQL 마이그레이션

## NoSQL 마이그레이션 기준

다음 지표가 관찰되면 NoSQL 마이그레이션 검토:

- Timeline p99 latency > 500ms (팔로우 500명 이상)
- Write TPS > 5,000
- Fan-out time > 5s (팔로워 10,000명 이상)
- DB CPU > 80% (지속 시간 30분+)

## 모니터링

Phase 6에서 구현 예정:
- Prometheus: 메트릭 수집
- Grafana: 대시보드
- ELK Stack: 로그 수집 및 분석

## 개발 환경

- macOS / Linux
- Docker Desktop
- IntelliJ IDEA (권장)
- Postman / HTTP Client

## 라이선스

이 프로젝트는 학습 목적으로 만들어졌습니다.

## 참고 자료

- [System Design Interview Vol.1 & 2](https://www.amazon.com/System-Design-Interview-insiders-Second/dp/B08CMF2CQF)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
