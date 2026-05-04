Project X - 트위터 클론 분산 시스템 설계

 1. 엔티티 구성

 - User: 사용자 정보 (id, username, email, bio, 프로필 이미지)
 - Tweet: 트윗 정보 (id, userId, content, mediaUrls, timestamp)
 - Follow: 팔로우 관계 (followerId, followeeId, timestamp)
 - Like: 좋아요 정보 (userId, tweetId, timestamp)
 - Retweet: 리트윗 정보 (userId, tweetId, timestamp)
 - DirectMessage: DM (senderId, receiverId, content, timestamp)

 2. 기능적 요구사항

 - 사용자 등록 및 인증
   - 사용자는 사용자 이름, 이메일, 비밀번호 등 필수 정보를 입력하여 새 계정을 생성할 수 있어야합니다.

 - 트윗 생성
   - 사용자는 최대 글자 수(280자)로 정해진 짧은 메시지를 작성할 수 있어야 합니다.
   - 트윗 에는 텍스트, 해시태그, 다른 사용를 언급하는 멘션이나 이미지, 동영상 같은 미디어를 첨부할 수 있습니다.
   - 트윗당 입력 가능한 글자 수 제한을 지키도록 하며, 트윗을 빠르게 저장하고 불러올 수 있어야합니다.

 - 팔로우/언팔로우
   - 사용자는 다른 사용자를 팔로우해서 해당 사용자의 트윗을 타임라인에서 볼 수 있어야합니다.
   - 사용자 관계를 나타내는 팔로우 그래프는 관리할 수 있어야 합니다.
   - 사용자는 언제든지 다른 사용자를 언팔로우해서 해당 사용자의 트윗이 자신의 타임라인에 나타나지 않도록 할 수 있어야합니다.

 - 타임라인 조회 (홈/사용자)
   - 타임라인은 사용자가 팔로우하는 계정의 트윗을 시간 순서대로 보여 주는 핵심 기능입니다.
   - 사용자의 트윗 생성 시간과 선호도를 반영하여 각 사용자에게 맞는 내용을 효율적으로 생성해서 타임라인에 표시해야 합니다.

 - 검색
   - 사용자는 키워드, 해시태그, 사용자 이름을 기반으로 트윗이나 다른 사용자를 검색할 수 있어야합니다.
   - 검색 기능은 연관성, 인기, 최신성을 고려하여 가장 적절하고 정확한 결과를 보여 주어야합니다.
   - 트윗과 사용자 데이터를 효율적으로 인덱싱하고 저장하여 빠르고 확장 가능한 검색이 가능하도록 해야 합니다.

 - 좋아요/리트윗
   - 사용자는 다른 사용자의 트윗을 자신의 팔로워에게 공유할 수 있는 리트윗 기능을 사용 할 수 있어야 합니다.

 - DirectMessage (DM)
   - 사용자끼리 서로 개인적으로 소통할 수 있도록 다이렉트 메시지 기능이 있어야 합니다.
   - 사용자는 공개 트윗 피드와는 별도로 다이렉트 메시지를 주고받을 수 있어야 합니다.
   - 다이렉트 메시지 내에 포함된 사생활을 보호할 수 있는 적절한 접근 제어와 암호화가 필요합니다.


 3. 비기능적 요구사항

확장성

많은 사용자와 트윗을 처리할 수 있도록 시스템을 설계해야 하며, 사용자 수가 늘거나 트래픽이 몰리는 상황에서도 문제없이 대응할 수 있어야 합니다.

가용성

서비스를 안정적으로 제공할 수 있도록 다운타임을 최소화하고, 장애가 발생하더라도 빠르게 복구할 수 있어야 합니다.

신뢰성 

데이터가 모든 구성요소에서 정확하고 일관되게 유지되도록 설계해야 합니다.

지연 시간

원활한 사용자 경험을 위해 실시간 업데이트와 빠른 응답 속도를 유지해야 합니다.

 - 트래픽 추정:
   - 전체 사용자 수: 1억명
   - 하루 평균 활성 사용자 수: 2000만 명
   - 트윗당 평균 크기: 200 바이트
   - 전체 트윗의 20%는 미디어(평균 크기 1MB)를 포함
   - 트윗 보관 기간:5년
   - 읽기:쓰기 = 100:1
   
 - 성능 목표:
   - 타임라인 조회: < 200ms (p99)
   - 트윗 작성: < 500ms
   - 검색: < 1s
 - 저장소 규모
   - 트윗 저장소
   - 일별 트윗 저장 용량: 하루 활성 사용자 2000만명 * 1인당 5개 트윗 * 트윗당 200바이트 = 20gb/일
   - 미디어 저장소
   - 사용자 저장소

 - 대역폭
   - 일별 대역폭 - TODO
   - TODO

- 처리 요구사항
  - TODO

- 캐시 크기
  - 일별 트윗 조회 수: 일별 활성 사용자 2000만명 * 1인당 하루 평균 타임라인 100번 조회 = 20억 건/일
  - 캐시 크기: 하루 20억 건 * 캐시 적중률 80% * 트윗당 200바이트 = 약 320gb


**X 앱과 유사한 서비스를 구축하는데 대략 추산해보고 있음 인프라는 학습용이므로 대략적으로 추산 및 TODO**

 4. 데이터 모델 설계

- Mysql (Database)

  - User

    - id(pk)
    - username
    - email
    - password_hash
    - created_at
    - profile_picture_url
    - bio
    - location
    - website

  - DirectMessage

    - id(pk)
    - sender_id(fk)
    - recipient_id(fk)
    - content
    - created_at

  - Like

    - user_id(fk)
    - tweet_id(fk)
    - created_at

  - Tweet

    - id(pk)
    - user_id(fk)
    - content
    - created_at
    - media_url
    - location
    - retweet_count
    - like_count

  - Follow

    - follower_id(fk)
    - followee_id(fk)
    - created_at

  - Retweet

    - tweet_id(fk)
    - retweeted_by_user_id(fk)
    - created_at

Redis (Cache Layer)
Elasticsearch (Search)

 5. 시스템 아키텍처

 마이크로서비스 구성:

  1. API Gateway (Spring Cloud Gateway)
  2. User Service - 사용자 서비스
      1. 사용자 등록, 인증, 프로필 정보를 관리
      2. 사용자 데이터를 데이터베이스에 저장
      3. 팔로우와 언팔로우 기능을 처리하며, 팔로워-팔로잉 관계를 유지

  3. Tweet Service - 트윗 서비스
      1. 트윗 생성, 조회, 삭제 처리
      2. 트윗 데이터를 데이터베이스에 저장, 미디어 파일은 객체 저장소 보관
      3. 새로운 트윗을 메시지 큐에 전달하여 다른 서비스가 처리할 수 있도록 합니다.

  4. Timeline Service - 타임라인 서비스
      1. 사용자가 팔로우한 계정의 트윗을 모아 타임라인을 생성하고 제공합니다.
      2. 메시지 큐에서 새로운 트윗을 받아 사용자 타임라인을 최신 상태로 업데이트합니다.
      3. 타임라인 데이터를 캐시에 저장하여 빠르게 조회할 수 있도록 처리 합니다.

  5. Fanout Service - 트윗 배포
  6. Search Service - 검색 기능
      1. 키워드, 해시태그, 기타 조건을 기준으로 트윗 및 사용자를 검색할 수 있도록 합니다.
      2. 트윗과 사용자 데이터를 효율적으로 검색할 수 있도록 인덱싱합니다.
      3. 검색 결과를 연관성이나 인기도에 따라 순위별로 정렬하여 제공합니다.

  7. Notification Service - 실시간 알림
  8. Media Service - 이미지/비디오 처리

캐싱 

- 시간 기반 슬라이딩 윈도우 캐싱
  - 최근 N시간(24시간) 이내에 게시된 트윗을 캐시에 유지합니다.
  - 새로운 트윗이 추가되면 캐시에 저장하고, 지정된 시간을 초과한 트윗은 캐시에 삭제합니다.
  - 이렇게 하면 항상 최신 트윗이 캐시에 포함되도록 관리할 수 있습니다.
- 인기도 기반 캐싱
  - 좋아요, 리트윗, 댓글 같은 사용자 반응 데이터를 활용하여 트윗 점수를 계산합니다.
  - 점수가 일정 기준을 넘는 트윗만 캐시에 저장
  - 주기적으로 점수를 다시 계산하여 캐시 업데이트
- 하이브리드 캐싱
  - 시간 기반과 인기도 기반을 함께 사용하는 방식
  - 최근 몇 시간(2시간) 이내에 작성된 트윗은 인기도와 상관없이 모두 캐시에 저장
  - 일정 시간이 지난 트윗은 인기도 기준을 충족하는 경우에만 캐시에 유지
- 예측 기반 캐싱
  - 머신 러닝 모델을 활용하여 어떤 트윗이 인기를 끌 가능성이 높은지 예측합니다.
  - 예측 결과를 바탕으로 인기도가 높을 것으로 예상되는 트윗을 미리 캐시에 저장합니다.
- 사용자 기반 캐싱
  - 팔로워 수가 많거나 공식 계정으로 확인된 사용자가 올린 최신 트윗을 캐시에 저장
  - 이런 방식은 사람들이 유명하거나 영향력 있는 사용자의 트윗을 더 많이 볼 가능성이 높다는 점을 감안한다.

**우리 X 앱은 는 인기도, 시간 기반 슬아이딩 윈도우, 사용자 기반 캐싱을 사용할 것이다.**

 기술 스택:

 - Backend: Kotlin + Spring Boot 3.x
 - API: GraphQL (Netflix DGS)
 - Message Queue: Apache Kafka
 - Cache: Redis
 - DB: Mysql
 - Search: Elasticsearch
 - WebSocket: Spring WebFlux

 Local Development:

 - Docker Compose로 전체 스택 구성
 - MinIO (S3 대체)
 - LocalStack (AWS 서비스 에뮬레이션)



6. 모니터링 및 로깅

프로메테우스나 그라파나 같은 도구를 사용하여 요청 지연 시간, 오류율, 자원 사용량 등 주요 지표 수집하여 시각화
ELK 스택 처럼 중앙 집중형 로깅 프로그램을 사용
**프로메테우스 그라파나 사용할 것**



7. 구현 순서

1. Phase 1: 기본 CRUD (User service)
   1. POST /users: 새로운 사용자 계정 생성
      1. 요청 본문: 사용자 이름, 이메일, 비밀번호 등 사용자 정보
      2. 응답: 새로 만든 사용자 객체정보와 사용자 ID
   2. GET /users/{userId}: 사용자 프로필 정보 수정
      1. 응답: 사용자 이름, 소개, 프로필 사진 URL, 팔로워 및 팔로잉 수 등 프로필 정보를 포함한 사용자 객체
   3. PUT /users/{userId}: 사용자 프로필 정보 수정
      1. 요청 본문: 수정할 사용자 정보(소개, 프로필 사진 URL, 위치 정보 등)
      2. 응답: 수정한 사용자 객체
   4. POST /users/{userId}/follow: 다른 사용자를 팔로우
      1. 요청: 사용자 인증 토큰과 팔로우하려는 대상 사용자 ID
      2. 응답: 성공 또는 오류 메시지
   5. DELETE /users/{userId}/follow: 다른 사용자를 언팔로우
      1. 요청: 사용자 인증 토큰과 언팔로우하려는 대상 사용자 ID
      2. 응답: 성공 또는 오류 메시지
   6. GET /users/{userId}/followers: 특정 사용자를 팔로우하고 있는 사용자 목록 조회
      1. 응답: 팔로워를 나타내는 사용자 객체 목록
   7. GET /users/{userId}/following: 특정 사용자가 팔로우하고 있는 사용자 목록 조회
      1. 응답: 팔로잉 중인 사용자를 나타내는 사용자 객체 목록
2. Phase 2: Follow 시스템, 타임라인
3. Phase 3: Redis 캐싱, Kafka 통합
4. Phase 4: Elasticsearch 검색
5. Phase 5: WebSocket 실시간 기능
6. Phase 6: 성능 최적화, 모니터링



8. 프로젝트 구조

 project-x/
 ├── api-gateway/
 │   ├── src/main/kotlin/
 │   │   ├── config/
 │   │   ├── filter/
 │   │   └── route/
 │   └── resources/
 │       └── application.yml
 ├── services/
 │   ├── user-service/
 │   │   ├── src/main/kotlin/
 │   │   │   ├── controller/
 │   │   │   ├── service/
 │   │   │   ├── repository/
 │   │   │   ├── dto/              # 서비스 전용 DTO
 │   │   │   │   ├── UserDto.kt
 │   │   │   │   ├── UserProfileDto.kt
 │   │   │   │   └── UserResponseDto.kt
 │   │   │   └── event/             # 서비스 전용 이벤트
 │   │   │       ├── UserCreatedEvent.kt
 │   │   │       ├── UserUpdatedEvent.kt
 │   │   │       └── UserDeletedEvent.kt
 │   │   └── resources/
 │   ├── tweet-service/
 │   │   ├── src/main/kotlin/
 │   │   │   ├── controller/
 │   │   │   ├── service/
 │   │   │   ├── repository/
 │   │   │   ├── dto/
 │   │   │   │   ├── TweetDto.kt
 │   │   │   │   ├── CreateTweetRequest.kt
 │   │   │   │   └── TweetResponseDto.kt
 │   │   │   └── event/
 │   │   │       ├── TweetCreatedEvent.kt
 │   │   │       ├── TweetUpdatedEvent.kt
 │   │   │       └── TweetDeletedEvent.kt
 │   │   └── resources/
 │   ├── timeline-service/
 │   │   ├── src/main/kotlin/
 │   │   │   ├── controller/
 │   │   │   ├── service/
 │   │   │   ├── dto/
 │   │   │   │   ├── TimelineDto.kt
 │   │   │   │   └── TimelineResponseDto.kt
 │   │   │   └── event/
 │   │   │       └── TimelineUpdateEvent.kt
 │   │   └── resources/
 │   ├── search-service/
 │   │   ├── src/main/kotlin/
 │   │   │   ├── controller/
 │   │   │   ├── service/
 │   │   │   ├── dto/
 │   │   │   │   ├── SearchRequestDto.kt
 │   │   │   │   └── SearchResultDto.kt
 │   │   │   └── event/
 │   │   │       └── IndexUpdateEvent.kt
 │   │   └── resources/
 │   └── notification-service/
 │       ├── src/main/kotlin/
 │       │   ├── controller/
 │       │   ├── service/
 │       │   ├── dto/
 │       │   │   ├── NotificationDto.kt
 │       │   │   └── PushMessageDto.kt
 │       │   └── event/
 │       │       ├── NotificationCreatedEvent.kt
 │       │       └── NotificationSentEvent.kt
 │       └── resources/
 ├── docker-compose.yml
 └── k8s/
     ├── deployments/
     │   ├── user-deployment.yaml
     │   ├── tweet-deployment.yaml
     │   ├── timeline-deployment.yaml
     │   └── search-deployment.yaml
     └── services/
         ├── user-service.yaml
         ├── tweet-service.yaml
         ├── timeline-service.yaml
         └── search-service.yaml

**TODO**

마이그레이션 기준

  ### 측정 지표

  - Timeline latency by follow count
  - Cache hit ratio
  - DB connection pool usage
  - Write TPS
  - Query slow log

  ### NoSQL 마이그레이션 트리거

    1. Timeline p99 > 500ms (follow 500+ users)
    2. Write TPS > 5000
    3. Fan-out time > 5s (follower 10k+ users)
    4. DB CPU > 80% sustained

  ### 마이그레이션 우선순위

  1순위: Timeline (read-heavy, key-value 적합)
  2순위: Like/Retweet (high TPS)
  3순위: Tweet (hot data만)
  유지: User, Follow (strong consistency 필요)

 Free Cloud Options:

  1. Railway/Render: 마이크로서비스 배포 (월 $5 크레딧)
  2. Supabase: PostgreSQL (500MB 무료)
  3. Upstash: Redis (10K 명령/일 무료)
  4. Bonsai: Elasticsearch (125MB 무료)
  5. CloudFlare R2: 미디어 저장 (10GB 무료)

 Kubernetes 학습:

 - Minikube/Kind로 로컬 K8s
 - GitHub Actions + ArgoCD (GitOps)

