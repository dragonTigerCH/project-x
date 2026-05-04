import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// 커스텀 메트릭
const errorRate = new Rate('errors');
const tweetCreationTime = new Trend('tweet_creation_duration');
const timelineLoadTime = new Trend('timeline_load_duration');

// 테스트 설정
export const options = {
  stages: [
    { duration: '30s', target: 50 },   // 워밍업: 50 VU까지 증가
    { duration: '1m', target: 50 },    // 50 VU 유지
    { duration: '30s', target: 100 },  // 100 VU까지 증가
    { duration: '2m', target: 100 },   // 100 VU 유지
    { duration: '30s', target: 200 },  // 200 VU까지 증가
    { duration: '2m', target: 200 },   // 200 VU 유지
    { duration: '30s', target: 0 },    // 종료
  ],
  thresholds: {
    'http_req_duration': ['p(95)<500'],           // 95%가 500ms 이하
    'http_req_duration{type:tweet}': ['p(95)<300'], // 트윗 생성 95%가 300ms 이하
    'http_req_duration{type:timeline}': ['p(95)<200'], // 타임라인 조회 95%가 200ms 이하
    'errors': ['rate<0.01'],                     // 에러율 1% 이하
    'http_req_failed': ['rate<0.01'],            // 실패율 1% 이하
  },
};

// 환경 변수
const USER_SERVICE_URL = __ENV.USER_SERVICE_URL || 'http://localhost:8080';
const TWEET_SERVICE_URL = __ENV.TWEET_SERVICE_URL || 'http://localhost:8081';
const TIMELINE_SERVICE_URL = __ENV.TIMELINE_SERVICE_URL || 'http://localhost:8082';

// 테스트 사용자 범위 (generate-test-data.sh로 생성된 사용자 사용, inclusive)
const MIN_USER_ID = 112; // 셀럽, 인플루언서, 중간 유저를 제외한 일반 유저부터
const MAX_USER_ID = 1000; // 총 사용자 수에 따라 조정
const USER_COUNT = MAX_USER_ID - MIN_USER_ID + 1;

export default function() {
  // Virtual User별로 고유한 사용자 ID 할당
  const userId = MIN_USER_ID + (__VU % USER_COUNT);

  // 1. 트윗 작성 (70% 확률)
  if (Math.random() < 0.7) {
    const tweetPayload = JSON.stringify({
      content: `Load test tweet from user ${userId} at ${new Date().toISOString()}`
    });

    const tweetStart = Date.now();
    const tweetRes = http.post(
      `${TWEET_SERVICE_URL}/api/v1/tweets`,
      tweetPayload,
      {
        headers: {
          'Content-Type': 'application/json',
          'X-User-Id': userId.toString(),
        },
        tags: { type: 'tweet' },
      }
    );

    const tweetDuration = Date.now() - tweetStart;
    tweetCreationTime.add(tweetDuration);

    const tweetCheck = check(tweetRes, {
      'tweet created successfully': (r) => r.status === 201,
      'tweet has id': (r) => r.json('id') !== undefined,
      'tweet creation time < 300ms': (r) => tweetDuration < 300,
    });

    errorRate.add(!tweetCheck);
  }

  sleep(1);

  // 2. 타임라인 조회 (90% 확률)
  if (Math.random() < 0.9) {
    const timelineStart = Date.now();
    const timelineRes = http.get(
      `${TIMELINE_SERVICE_URL}/api/v1/timeline/${userId}?page=0&size=20`,
      {
        tags: { type: 'timeline' },
      }
    );

    const timelineDuration = Date.now() - timelineStart;
    timelineLoadTime.add(timelineDuration);

    const timelineCheck = check(timelineRes, {
      'timeline loaded': (r) => r.status === 200,
      'timeline has items': (r) => {
        try {
          const data = r.json();
          return Array.isArray(data.items);
        } catch (e) {
          return false;
        }
      },
      'timeline load time < 200ms': (r) => timelineDuration < 200,
    });

    errorRate.add(!timelineCheck);
  }

  sleep(2);

  // 3. 다른 사용자 프로필 조회 (30% 확률)
  if (Math.random() < 0.3) {
    const targetUserId = MIN_USER_ID + Math.floor(Math.random() * USER_COUNT);
    const profileRes = http.get(
      `${USER_SERVICE_URL}/api/v1/users/${targetUserId}`,
      {
        tags: { type: 'profile' },
      }
    );

    check(profileRes, {
      'profile loaded': (r) => r.status === 200,
    });
  }

  sleep(1);
}

export function handleSummary(data) {
  return {
    'stdout': JSON.stringify(data, null, 2),
    './results/baseline-summary.json': JSON.stringify(data),
  };
}
