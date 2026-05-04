# Project X - User Service (Phase 1)

트위터 클론 프로젝트의 Phase 1: User Service 구현

## 기능

- ✅ 사용자 생성 (회원가입)
- ✅ 사용자 조회 (프로필 조회)
- ✅ 사용자 프로필 수정
- ✅ 팔로우/언팔로우
- ✅ 팔로워/팔로잉 목록 조회 (페이지네이션)
- ✅ 전역 예외 처리
- ✅ Validation

## 기술 스택

- **Backend**: Kotlin + Spring Boot 4.0.3
- **Database**: MySQL 8.0
- **ORM**: Spring Data JPA
- **Build**: Gradle Kotlin DSL
- **Java**: 21

## 시작하기

### 1. MySQL 컨테이너 실행

프로젝트 루트 디렉토리에서:

```bash
cd ..
docker-compose up -d
```

MySQL이 정상적으로 실행되었는지 확인:

```bash
docker ps
```

### 2. 애플리케이션 빌드 및 실행

```bash
./gradlew clean build
./gradlew bootRun
```

또는 IntelliJ IDEA에서:
1. `DtApplication.kt` 파일 열기
2. `main` 함수 옆의 실행 버튼 클릭

### 3. 애플리케이션 확인

```bash
curl http://localhost:8080/api/v1/users/1
```

## API 엔드포인트

### Base URL
```
http://localhost:8080/api/v1
```

### 사용자 관리

#### 1. 사용자 생성
```http
POST /users
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "securePassword123",
  "bio": "Software Engineer",
  "location": "Seoul, Korea",
  "website": "https://johndoe.com"
}
```

#### 2. 사용자 조회
```http
GET /users/{userId}
```

#### 3. 프로필 수정
```http
PUT /users/{userId}
Content-Type: application/json

{
  "bio": "Updated bio",
  "location": "Busan, Korea",
  "website": "https://newsite.com",
  "profilePictureUrl": "https://example.com/profile.jpg"
}
```

### 팔로우 관리

#### 4. 팔로우
```http
POST /users/{userId}/follow
Content-Type: application/json

{
  "followeeId": 2
}
```

#### 5. 언팔로우
```http
DELETE /users/{userId}/follow/{followeeId}
```

#### 6. 팔로워 목록 조회
```http
GET /users/{userId}/followers?page=0&size=20
```

#### 7. 팔로잉 목록 조회
```http
GET /users/{userId}/following?page=0&size=20
```

## API 테스트

IntelliJ IDEA HTTP Client를 사용한 테스트:

1. `api-test.http` 파일 열기
2. 각 요청 옆의 실행 버튼 클릭

또는 curl을 사용:

```bash
# 사용자 생성
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "securePassword123",
    "bio": "Software Engineer"
  }'

# 사용자 조회
curl http://localhost:8080/api/v1/users/1

# 팔로우
curl -X POST http://localhost:8080/api/v1/users/1/follow \
  -H "Content-Type: application/json" \
  -d '{"followeeId": 2}'
```

## 데이터베이스 스키마

### Users 테이블
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    bio VARCHAR(160),
    location VARCHAR(100),
    website VARCHAR(200),
    profile_picture_url VARCHAR(500),
    created_at DATETIME NOT NULL
);
```

### Follows 테이블 (복합 PK)
```sql
CREATE TABLE follows (
    follower_id BIGINT NOT NULL,
    followee_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (follower_id, followee_id),
    FOREIGN KEY (follower_id) REFERENCES users(id),
    FOREIGN KEY (followee_id) REFERENCES users(id)
);
```

## 프로젝트 구조

```
dt/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── com/x/dt/
│   │   │       ├── DtApplication.kt
│   │   │       ├── controller/
│   │   │       │   └── UserController.kt
│   │   │       ├── service/
│   │   │       │   └── UserService.kt
│   │   │       ├── repository/
│   │   │       │   ├── UserRepository.kt
│   │   │       │   └── FollowRepository.kt
│   │   │       ├── entity/
│   │   │       │   ├── User.kt
│   │   │       │   ├── Follow.kt
│   │   │       │   └── FollowId.kt
│   │   │       ├── dto/
│   │   │       │   ├── request/
│   │   │       │   │   ├── CreateUserRequest.kt
│   │   │       │   │   ├── UpdateUserRequest.kt
│   │   │       │   │   └── FollowRequest.kt
│   │   │       │   └── response/
│   │   │       │       ├── UserResponse.kt
│   │   │       │       ├── UserProfileResponse.kt
│   │   │       │       ├── FollowerResponse.kt
│   │   │       │       ├── PageResponse.kt
│   │   │       │       └── ErrorResponse.kt
│   │   │       ├── exception/
│   │   │       │   ├── UserExceptions.kt
│   │   │       │   └── GlobalExceptionHandler.kt
│   │   │       └── util/
│   │   │           └── PasswordUtil.kt
│   │   └── resources/
│   │       └── application.yml
│   └── test/
├── build.gradle.kts
├── settings.gradle.kts
├── api-test.http
└── README.md
```

## 다음 단계 (Phase 2)

- [ ] JWT 인증 구현
- [ ] Tweet Service 구현
- [ ] Timeline Service 구현
- [ ] 서비스 간 통신
- [ ] API Gateway 추가

## 문제 해결

### MySQL 연결 실패
```bash
# MySQL 컨테이너 상태 확인
docker ps

# MySQL 로그 확인
docker logs projectx-mysql

# 컨테이너 재시작
docker-compose restart mysql
```

### 포트 충돌
애플리케이션 포트(8080) 또는 MySQL 포트(3306)가 이미 사용 중인 경우:
```bash
# 포트 사용 확인
lsof -i :8080
lsof -i :3306

# 사용 중인 프로세스 종료
kill -9 <PID>
```

## 라이선스

이 프로젝트는 학습 목적으로 만들어졌습니다.
