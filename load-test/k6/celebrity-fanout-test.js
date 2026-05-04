import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Counter } from 'k6/metrics';

// 커스텀 메트릭
const celebTweetTime = new Trend('celebrity_tweet_duration');
const influencerTweetTime = new Trend('influencer_tweet_duration');
const regularTweetTime = new Trend('regular_tweet_duration');
const fanoutCounter = new Counter('fanout_operations');

// 테스트 설정: Fan-out 성능에 집중
export const options = {
  scenarios: {
    // 시나리오 1: 셀럽 트윗 (직렬 실행)
    celebrity_tweets: {
      executor: 'constant-arrival-rate',
      duration: '2m',
      rate: 5,        // 분당 5개 트윗 (12초에 1개)
      timeUnit: '1m',
      preAllocatedVUs: 2,
      maxVUs: 5,
      exec: 'celebrityTweet',
    },

    // 시나리오 2: 인플루언서 트윗
    influencer_tweets: {
      executor: 'constant-arrival-rate',
      duration: '2m',
      rate: 30,       // 분당 30개 트윗
      timeUnit: '1m',
      preAllocatedVUs: 5,
      maxVUs: 10,
      exec: 'influencerTweet',
      startTime: '10s',
    },

    // 시나리오 3: 일반 유저 트윗 (백그라운드 부하)
    regular_tweets: {
      executor: 'constant-vus',
      duration: '2m',
      vus: 50,
      exec: 'regularTweet',
      startTime: '20s',
    },
  },
  thresholds: {
    'celebrity_tweet_duration': ['p(95)<2000', 'p(99)<5000'],  // 셀럽 트윗 p95 < 2s
    'influencer_tweet_duration': ['p(95)<1000'],              // 인플루언서 p95 < 1s
    'regular_tweet_duration': ['p(95)<300'],                  // 일반 유저 p95 < 300ms
    'http_req_failed': ['rate<0.05'],                       // 실패율 5% 이하
  },
};

const TWEET_SERVICE_URL = __ENV.TWEET_SERVICE_URL || 'http://localhost:8081';

// 셀럽 ID (generate-test-data.sh에서 생성된 첫 번째 유저)
const CELEB_USER_ID = __ENV.CELEB_USER_ID || '1';

// 인플루언서 ID 범위 (inclusive)
const INFLUENCER_START_ID = 2;
const INFLUENCER_END_ID = 11;
const INFLUENCER_COUNT = INFLUENCER_END_ID - INFLUENCER_START_ID + 1;

// 일반 유저 ID 범위 (inclusive)
const REGULAR_START_ID = 112;
const REGULAR_END_ID = 1000;
const REGULAR_COUNT = REGULAR_END_ID - REGULAR_START_ID + 1;

// 셀럽 트윗 시나리오
export function celebrityTweet() {
  const payload = JSON.stringify({
    content: `[CELEB] 🌟 Breaking news at ${new Date().toISOString()}! This will fan-out to ~80k followers!`
  });

  console.log(`[CELEBRITY] Creating tweet with user ID: ${CELEB_USER_ID}`);

  const start = Date.now();
  const res = http.post(
    `${TWEET_SERVICE_URL}/api/v1/tweets`,
    payload,
    {
      headers: {
        'Content-Type': 'application/json',
        'X-User-Id': CELEB_USER_ID,
      },
      tags: { user_type: 'celebrity' },
    }
  );

  const duration = Date.now() - start;
  celebTweetTime.add(duration);
  fanoutCounter.add(1);

  const success = check(res, {
    '[CELEB] tweet created': (r) => r.status === 201,
    '[CELEB] has tweet id': (r) => r.json('id') !== undefined,
  });

  console.log(`[CELEBRITY] Tweet created in ${duration}ms, status: ${res.status}, success: ${success}`);

  sleep(10); // 셀럽은 자주 트윗하지 않음
}

// 인플루언서 트윗 시나리오
export function influencerTweet() {
  const influencerId = INFLUENCER_START_ID + (__VU % INFLUENCER_COUNT);

  const payload = JSON.stringify({
    content: `[INFLUENCER] Influencer ${influencerId} posting at ${new Date().toISOString()}`
  });

  const start = Date.now();
  const res = http.post(
    `${TWEET_SERVICE_URL}/api/v1/tweets`,
    payload,
    {
      headers: {
        'Content-Type': 'application/json',
        'X-User-Id': influencerId.toString(),
      },
      tags: { user_type: 'influencer' },
    }
  );

  const duration = Date.now() - start;
  influencerTweetTime.add(duration);

  check(res, {
    '[INFLUENCER] tweet created': (r) => r.status === 201,
  });

  sleep(5);
}

// 일반 유저 트윗 시나리오
export function regularTweet() {
  const userId = REGULAR_START_ID + (__VU % REGULAR_COUNT);

  const payload = JSON.stringify({
    content: `Regular tweet from user ${userId}`
  });

  const start = Date.now();
  const res = http.post(
    `${TWEET_SERVICE_URL}/api/v1/tweets`,
    payload,
    {
      headers: {
        'Content-Type': 'application/json',
        'X-User-Id': userId.toString(),
      },
      tags: { user_type: 'regular' },
    }
  );

  const duration = Date.now() - start;
  regularTweetTime.add(duration);

  check(res, {
    '[REGULAR] tweet created': (r) => r.status === 201,
  });

  sleep(2 + Math.random() * 3); // 2-5초 랜덤
}

export function handleSummary(data) {
  console.log('\n========================================');
  console.log('Fan-out Performance Summary');
  console.log('========================================\n');

  const celebMetrics = data.metrics['celebrity_tweet_duration'];
  if (celebMetrics) {
    console.log('Celebrity Tweets (80k followers):');
    console.log(`  - p50: ${celebMetrics.values.p50.toFixed(2)}ms`);
    console.log(`  - p95: ${celebMetrics.values.p95.toFixed(2)}ms`);
    console.log(`  - p99: ${celebMetrics.values.p99.toFixed(2)}ms`);
    console.log(`  - max: ${celebMetrics.values.max.toFixed(2)}ms\n`);
  }

  const influencerMetrics = data.metrics['influencer_tweet_duration'];
  if (influencerMetrics) {
    console.log('Influencer Tweets (10k-50k followers):');
    console.log(`  - p50: ${influencerMetrics.values.p50.toFixed(2)}ms`);
    console.log(`  - p95: ${influencerMetrics.values.p95.toFixed(2)}ms`);
    console.log(`  - max: ${influencerMetrics.values.max.toFixed(2)}ms\n`);
  }

  const regularMetrics = data.metrics['regular_tweet_duration'];
  if (regularMetrics) {
    console.log('Regular Tweets (avg 100 followers):');
    console.log(`  - p50: ${regularMetrics.values.p50.toFixed(2)}ms`);
    console.log(`  - p95: ${regularMetrics.values.p95.toFixed(2)}ms`);
    console.log(`  - max: ${regularMetrics.values.max.toFixed(2)}ms\n`);
  }

  return {
    'stdout': JSON.stringify(data, null, 2),
    './results/celebrity-fanout-summary.json': JSON.stringify(data),
  };
}
