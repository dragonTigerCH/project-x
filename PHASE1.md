# Phase 1: User Service 구현

## 목표
- User CRUD 기능 구현
- Follow 시스템 구현 (팔로우/언팔로우, 팔로워/팔로잉 목록)
- REST API 제공
- 인증 없이 기본 기능 구현 (Phase 2에 추가 예정)

## 기술 스택

### Backend
- **언어**: Kotlin
- **프레임워크**: Spring Boot 3.3.x
- **빌드 도구**: Gradle Kotlin DSL
- **데이터베이스**: MySQL 8.0
- **ORM**: Spring Data JPA / Hibernate

### 개발 환경
- **컨테이너**: Docker Compose (MySQL)
- **JDK**: Java 17+
- **테스트**: JUnit 5, MockK

## 데이터 모델

### User 엔티티
```kotlin
@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false, length = 50)
    val username: String,

    @Column(unique = true, nullable = false, length = 100)
    val email: String,

    @Column(nullable = false)
    val passwordHash: String,

    @Column(length = 160)
    val bio: String? = null,

    @Column(length = 100)
    val location: String? = null,

    @Column(length = 200)
    val website: String? = null,

    @Column(length = 500)
    val profilePictureUrl: String? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
```

### Follow 엔티티 (복합 PK)
```kotlin
@Entity
@Table(name = "follows")
@IdClass(FollowId::class)
data class Follow(
    @Id
    @Column(name = "follower_id")
    val followerId: Long,

    @Id
    @Column(name = "followee_id")
    val followeeId: Long,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Embeddable
data class FollowId(
    val followerId: Long = 0,
    val followeeId: Long = 0
) : Serializable
```

### 인덱스 전략
```sql
-- Follow 테이블
CREATE INDEX idx_follower ON follows(follower_id);
CREATE INDEX idx_followee ON follows(followee_id);

-- User 테이블
CREATE UNIQUE INDEX idx_username ON users(username);
CREATE UNIQUE INDEX idx_email ON users(email);
```

## API 설계

### Base URL
```
http://localhost:8080/api/v1
```

### 엔드포인트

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

Response: 201 Created
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "bio": "Software Engineer",
  "location": "Seoul, Korea",
  "website": "https://johndoe.com",
  "profilePictureUrl": null,
  "createdAt": "2024-03-06T10:00:00"
}
```

#### 2. 사용자 조회
```http
GET /users/{userId}

Response: 200 OK
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "bio": "Software Engineer",
  "location": "Seoul, Korea",
  "website": "https://johndoe.com",
  "profilePictureUrl": null,
  "followerCount": 150,
  "followingCount": 200,
  "createdAt": "2024-03-06T10:00:00"
}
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

Response: 200 OK
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "bio": "Updated bio",
  "location": "Busan, Korea",
  "website": "https://newsite.com",
  "profilePictureUrl": "https://example.com/profile.jpg",
  "createdAt": "2024-03-06T10:00:00"
}
```

#### 4. 팔로우
```http
POST /users/{userId}/follow
Content-Type: application/json

{
  "followeeId": 2
}

Response: 201 Created
{
  "message": "Successfully followed user"
}
```

#### 5. 언팔로우
```http
DELETE /users/{userId}/follow/{followeeId}

Response: 204 No Content
```

#### 6. 팔로워 목록 조회
```http
GET /users/{userId}/followers?page=0&size=20

Response: 200 OK
{
  "content": [
    {
      "id": 2,
      "username": "janedoe",
      "email": "jane@example.com",
      "bio": "Designer",
      "profilePictureUrl": null,
      "followedAt": "2024-03-05T15:30:00"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 150,
  "totalPages": 8
}
```

#### 7. 팔로잉 목록 조회
```http
GET /users/{userId}/following?page=0&size=20

Response: 200 OK
{
  "content": [
    {
      "id": 3,
      "username": "bobsmith",
      "email": "bob@example.com",
      "bio": "Developer",
      "profilePictureUrl": null,
      "followedAt": "2024-03-04T10:00:00"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 200,
  "totalPages": 10
}
```

## DTO 정의

### Request DTOs
```kotlin
data class CreateUserRequest(
    @field:NotBlank(message = "Username is required")
    @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @field:Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers and underscores")
    val username: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String,

    @field:NotBlank(message = "Password is required")
    @field:Size(min = 8, message = "Password must be at least 8 characters")
    val password: String,

    @field:Size(max = 160, message = "Bio must not exceed 160 characters")
    val bio: String? = null,

    @field:Size(max = 100, message = "Location must not exceed 100 characters")
    val location: String? = null,

    @field:Size(max = 200, message = "Website must not exceed 200 characters")
    val website: String? = null
)

data class UpdateUserRequest(
    @field:Size(max = 160, message = "Bio must not exceed 160 characters")
    val bio: String? = null,

    @field:Size(max = 100, message = "Location must not exceed 100 characters")
    val location: String? = null,

    @field:Size(max = 200, message = "Website must not exceed 200 characters")
    val website: String? = null,

    @field:Size(max = 500, message = "Profile picture URL must not exceed 500 characters")
    val profilePictureUrl: String? = null
)

data class FollowRequest(
    @field:NotNull(message = "Followee ID is required")
    val followeeId: Long
)
```

### Response DTOs
```kotlin
data class UserResponse(
    val id: Long,
    val username: String,
    val email: String,
    val bio: String?,
    val location: String?,
    val website: String?,
    val profilePictureUrl: String?,
    val createdAt: LocalDateTime
)

data class UserProfileResponse(
    val id: Long,
    val username: String,
    val email: String,
    val bio: String?,
    val location: String?,
    val website: String?,
    val profilePictureUrl: String?,
    val followerCount: Int,
    val followingCount: Int,
    val createdAt: LocalDateTime
)

data class FollowerResponse(
    val id: Long,
    val username: String,
    val email: String,
    val bio: String?,
    val profilePictureUrl: String?,
    val followedAt: LocalDateTime
)

data class PageResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)
```

## 예외 처리

### 커스텀 예외
```kotlin
class UserNotFoundException(userId: Long) :
    RuntimeException("User not found with id: $userId")

class DuplicateUsernameException(username: String) :
    RuntimeException("Username already exists: $username")

class DuplicateEmailException(email: String) :
    RuntimeException("Email already exists: $email")

class SelfFollowException :
    RuntimeException("Cannot follow yourself")

class AlreadyFollowingException :
    RuntimeException("Already following this user")

class NotFollowingException :
    RuntimeException("Not following this user")
```

### 전역 예외 핸들러
```kotlin
@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(
                status = 404,
                message = ex.message ?: "User not found",
                timestamp = LocalDateTime.now()
            ))
    }

    @ExceptionHandler(DuplicateUsernameException::class, DuplicateEmailException::class)
    fun handleDuplicate(ex: RuntimeException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ErrorResponse(
                status = 409,
                message = ex.message ?: "Duplicate resource",
                timestamp = LocalDateTime.now()
            ))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val errors = ex.bindingResult.fieldErrors
            .map { "${it.field}: ${it.defaultMessage}" }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(
                status = 400,
                message = "Validation failed",
                errors = errors,
                timestamp = LocalDateTime.now()
            ))
    }
}

data class ErrorResponse(
    val status: Int,
    val message: String,
    val errors: List<String>? = null,
    val timestamp: LocalDateTime
)
```

## 비즈니스 로직

### UserService 주요 메서드

```kotlin
@Service
class UserService(
    private val userRepository: UserRepository,
    private val followRepository: FollowRepository
) {

    @Transactional
    fun createUser(request: CreateUserRequest): UserResponse {
        // 1. 중복 체크
        if (userRepository.existsByUsername(request.username)) {
            throw DuplicateUsernameException(request.username)
        }
        if (userRepository.existsByEmail(request.email)) {
            throw DuplicateEmailException(request.email)
        }

        // 2. 비밀번호 해싱
        val passwordHash = hashPassword(request.password)

        // 3. User 생성
        val user = User(
            username = request.username,
            email = request.email,
            passwordHash = passwordHash,
            bio = request.bio,
            location = request.location,
            website = request.website
        )

        val savedUser = userRepository.save(user)
        return savedUser.toResponse()
    }

    @Transactional
    fun followUser(followerId: Long, followeeId: Long) {
        // 1. 자기 자신 팔로우 체크
        if (followerId == followeeId) {
            throw SelfFollowException()
        }

        // 2. 사용자 존재 체크
        if (!userRepository.existsById(followerId)) {
            throw UserNotFoundException(followerId)
        }
        if (!userRepository.existsById(followeeId)) {
            throw UserNotFoundException(followeeId)
        }

        // 3. 중복 팔로우 체크
        if (followRepository.existsByFollowerIdAndFolloweeId(followerId, followeeId)) {
            throw AlreadyFollowingException()
        }

        // 4. Follow 생성
        val follow = Follow(
            followerId = followerId,
            followeeId = followeeId
        )
        followRepository.save(follow)
    }

    @Transactional
    fun unfollowUser(followerId: Long, followeeId: Long) {
        val follow = followRepository.findByFollowerIdAndFolloweeId(followerId, followeeId)
            ?: throw NotFollowingException()

        followRepository.delete(follow)
    }

    fun getFollowers(userId: Long, pageable: Pageable): Page<FollowerResponse> {
        // userId를 팔로우하는 사람들
        return followRepository.findFollowersByFolloweeId(userId, pageable)
            .map { it.toFollowerResponse() }
    }

    fun getFollowing(userId: Long, pageable: Pageable): Page<FollowerResponse> {
        // userId가 팔로우하는 사람들
        return followRepository.findFollowingByFollowerId(userId, pageable)
            .map { it.toFollowerResponse() }
    }
}
```

## Repository 커스텀 쿼리

```kotlin
interface UserRepository : JpaRepository<User, Long> {
    fun existsByUsername(username: String): Boolean
    fun existsByEmail(email: String): Boolean
    fun findByUsername(username: String): User?
}

interface FollowRepository : JpaRepository<Follow, FollowId> {
    fun existsByFollowerIdAndFolloweeId(followerId: Long, followeeId: Long): Boolean
    fun findByFollowerIdAndFolloweeId(followerId: Long, followeeId: Long): Follow?

    @Query("""
        SELECT u, f.createdAt FROM User u
        INNER JOIN Follow f ON u.id = f.followerId
        WHERE f.followeeId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun findFollowersByFolloweeId(userId: Long, pageable: Pageable): Page<Any>

    @Query("""
        SELECT u, f.createdAt FROM User u
        INNER JOIN Follow f ON u.id = f.followeeId
        WHERE f.followerId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun findFollowingByFollowerId(userId: Long, pageable: Pageable): Page<Any>

    fun countByFolloweeId(userId: Long): Int
    fun countByFollowerId(userId: Long): Int
}
```

## 프로젝트 구조

```
user-service/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── com/projectx/userservice/
│   │   │       ├── UserServiceApplication.kt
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
│   │   │       │   ├── UserNotFoundException.kt
│   │   │       │   ├── DuplicateUsernameException.kt
│   │   │       │   ├── DuplicateEmailException.kt
│   │   │       │   ├── SelfFollowException.kt
│   │   │       │   ├── AlreadyFollowingException.kt
│   │   │       │   ├── NotFollowingException.kt
│   │   │       │   └── GlobalExceptionHandler.kt
│   │   │       └── util/
│   │   │           └── PasswordUtil.kt
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-local.yml
│   └── test/
│       └── kotlin/
│           └── com/projectx/userservice/
│               ├── controller/
│               │   └── UserControllerTest.kt
│               ├── service/
│               │   └── UserServiceTest.kt
│               └── repository/
│                   ├── UserRepositoryTest.kt
│                   └── FollowRepositoryTest.kt
├── build.gradle.kts
├── settings.gradle.kts
└── docker-compose.yml
```

## Docker Compose 설정

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: projectx-mysql
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: projectx_user
      MYSQL_USER: projectx
      MYSQL_PASSWORD: projectx123
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci

volumes:
  mysql_data:
```

## application.yml 설정

```yaml
spring:
  application:
    name: user-service

  datasource:
    url: jdbc:mysql://localhost:3306/projectx_user?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: projectx
    password: projectx123
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQL8Dialect

  jackson:
    serialization:
      write-dates-as-timestamps: false
    time-zone: UTC

server:
  port: 8080

logging:
  level:
    com.projectx.userservice: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

## 구현 순서

1. ✅ Phase 1 구현 계획 문서 저장
2. 프로젝트 초기 설정 (Spring Boot + Gradle Kotlin DSL)
3. Docker Compose 설정 (MySQL 8.0)
4. User Entity 구현
5. Follow Entity 구현 (복합 PK)
6. Repository 계층 구현 (UserRepository, FollowRepository)
7. DTO 클래스 정의
8. UserService 비즈니스 로직 구현
9. UserController REST API 구현
10. 전역 예외 처리 및 Validation
11. application.yml 설정
12. 테스트 코드 작성
13. API 테스트 (Postman/HTTP 파일)

## 테스트 계획

### Unit Tests
- UserServiceTest: 비즈니스 로직 테스트 (MockK 사용)
- UserRepositoryTest: Repository 쿼리 테스트 (@DataJpaTest)

### Integration Tests
- UserControllerTest: API 엔드포인트 테스트 (@SpringBootTest)
- 시나리오 테스트: 사용자 생성 → 팔로우 → 조회 전체 플로우

### 테스트 케이스

#### 사용자 생성
- ✅ 정상적인 사용자 생성
- ✅ 중복 username 예외 처리
- ✅ 중복 email 예외 처리
- ✅ Validation 실패 (짧은 username, 잘못된 email 형식 등)

#### 팔로우
- ✅ 정상적인 팔로우
- ✅ 자기 자신 팔로우 예외 처리
- ✅ 존재하지 않는 사용자 팔로우 예외 처리
- ✅ 중복 팔로우 예외 처리

#### 언팔로우
- ✅ 정상적인 언팔로우
- ✅ 팔로우하지 않은 사용자 언팔로우 예외 처리

#### 목록 조회
- ✅ 페이지네이션 정상 동작
- ✅ 빈 목록 처리
- ✅ 정렬 (최신순) 확인

## 성능 고려사항

### 데이터베이스 인덱스
- username, email: UNIQUE INDEX (조회 빈번)
- follows(follower_id): INDEX (팔로잉 목록 조회)
- follows(followee_id): INDEX (팔로워 목록 조회)

### N+1 문제 방지
- Follow 조회 시 JOIN FETCH 사용
- 페이지네이션으로 대량 데이터 조회 방지

### 향후 최적화 (Phase 3)
- Redis 캐싱 (사용자 프로필, 팔로워 카운트)
- 읽기 전용 Replica DB
- 비동기 이벤트 처리 (Kafka)

## 다음 단계 (Phase 2)

1. JWT 인증 추가
2. Tweet Service 구현
3. Timeline Service 구현
4. 서비스 간 통신 (REST Client)
5. API Gateway 추가
