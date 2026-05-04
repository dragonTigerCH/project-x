import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';

// 커스텀 메트릭
const timelineLatency = new Trend('timeline_latency');
const cacheHitRate = new Rate('cache_hit_rate');
const emptyTimelineRate = new Rate('empty_timeline_rate');

export const options = {
  stages: [
    { duration: '30s', target: 100 },   // 100 동시 사용자
    { duration: '2m', target: 100 },    // 2분간 유지
    { duration: '30s', target: 300 },   // 300으로 증가
    { duration: '2m', target: 300 },    // 2분간 유지
    { duration: '30s', target: 500 },   // 500으로 증가 (피크)
    { duration: '1m', target: 500 },    // 1분간 유지
    { duration: '30s', target: 0 },     // 종료
  ],
  thresholds: {
    'timeline_latency': [
      'p(50)<100',   // 50%가 100ms 이하
      'p(95)<200',   // 95%가 200ms 이하
      'p(99)<500',   // 99%가 500ms 이하
    ],
    'http_req_duration': ['p(95)<300'],
    'http_req_failed': ['rate<0.01'],
    'empty_timeline_rate': ['rate<0.1'], // 빈 타임라인 10% 이하
  },
};

const TIMELINE_SERVICE_URL = __ENV.TIMELINE_SERVICE_URL || 'http://localhost:8082';
const USER_SERVICE_URL = __ENV.USER_SERVICE_URL || 'http://localhost:8080';

const MIN_USER_ID = 1;
const MAX_USER_ID = 1000;
const USER_COUNT = MAX_USER_ID - MIN_USER_ID + 1;

export default function() {
  const userId = MIN_USER_ID + (__VU % USER_COUNT);

  // 1. 타임라인 조회 (페이지 0)
  const start = Date.now();
  const timelineRes = http.get(
    `${TIMELINE_SERVICE_URL}/api/v1/timeline/${userId}?page=0&size=20`,
    {
      tags: { name: 'get_timeline' },
    }
  );
  const duration = Date.now() - start;

  timelineLatency.add(duration);

  const timelineChecks = check(timelineRes, {
    'status is 200': (r) => r.status === 200,
    'response time < 200ms': () => duration < 200,
    'has items array': (r) => {
      try {
        const data = r.json();
        return Array.isArray(data.items);
      } catch (e) {
        return false;
      }
    },
  });

  // 빈 타임라인 체크
  let isEmpty = false;
  try {
    const data = timelineRes.json();
    isEmpty = !data.items || data.items.length === 0;
    emptyTimelineRate.add(isEmpty);
  } catch (e) {
    emptyTimelineRate.add(true);
  }

  // 캐시 히트 추정 (응답 시간으로 판단)
  // 실제로는 서버에서 X-Cache-Hit 헤더 등을 추가하는 것이 정확함
  const likelyCacheHit = duration < 50;
  cacheHitRate.add(likelyCacheHit);

  sleep(1);

  // 2. 페이지네이션 테스트 (20% 확률로 다음 페이지 조회)
  if (Math.random() < 0.2 && !isEmpty) {
    const page2Res = http.get(
      `${TIMELINE_SERVICE_URL}/api/v1/timeline/${userId}?page=1&size=20`,
      {
        tags: { name: 'get_timeline_page2' },
      }
    );

    check(page2Res, {
      'page 2 status is 200': (r) => r.status === 200,
    });

    sleep(1);
  }

  // 3. 팔로잉 목록 조회 (10% 확률)
  if (Math.random() < 0.1) {
    const followingRes = http.get(
      `${USER_SERVICE_URL}/api/v1/users/${userId}/following?page=0&size=20`,
      {
        tags: { name: 'get_following' },
      }
    );

    check(followingRes, {
      'following loaded': (r) => r.status === 200,
    });
  }

  sleep(2 + Math.random() * 3); // 2-5초 랜덤
}

export function handleSummary(data) {
  console.log('\n========================================');
  console.log('Timeline Read Performance Summary');
  console.log('========================================\n');

  const latencyMetrics = data.metrics['timeline_latency'];
  if (latencyMetrics) {
    console.log('Timeline Latency:');
    console.log(`  - p50 (median): ${latencyMetrics.values.p50.toFixed(2)}ms`);
    console.log(`  - p90: ${latencyMetrics.values.p90.toFixed(2)}ms`);
    console.log(`  - p95: ${latencyMetrics.values.p95.toFixed(2)}ms`);
    console.log(`  - p99: ${latencyMetrics.values.p99.toFixed(2)}ms`);
    console.log(`  - max: ${latencyMetrics.values.max.toFixed(2)}ms`);
    console.log(`  - avg: ${latencyMetrics.values.avg.toFixed(2)}ms\n`);
  }

  const cacheHit = data.metrics['cache_hit_rate'];
  if (cacheHit) {
    const hitRate = (cacheHit.values.rate * 100).toFixed(2);
    console.log(`Estimated Cache Hit Rate: ${hitRate}%\n`);
  }

  const emptyRate = data.metrics['empty_timeline_rate'];
  if (emptyRate) {
    const rate = (emptyRate.values.rate * 100).toFixed(2);
    console.log(`Empty Timeline Rate: ${rate}%\n`);
  }

  const httpDuration = data.metrics['http_req_duration'];
  if (httpDuration) {
    console.log('Overall HTTP Request Duration:');
    console.log(`  - p95: ${httpDuration.values.p95.toFixed(2)}ms`);
    console.log(`  - p99: ${httpDuration.values.p99.toFixed(2)}ms\n`);
  }

  const iterations = data.metrics['iterations'];
  if (iterations) {
    console.log(`Total Timeline Queries: ${iterations.values.count}\n`);
  }

  const failed = data.metrics['http_req_failed'];
  if (failed) {
    const failRate = (failed.values.rate * 100).toFixed(2);
    console.log(`Request Failure Rate: ${failRate}%\n`);
  }

  return {
    'stdout': JSON.stringify(data, null, 2),
    './results/timeline-read-summary.json': JSON.stringify(data),
  };
}
