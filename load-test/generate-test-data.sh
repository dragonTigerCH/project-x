#!/bin/bash

# 테스트 데이터 생성 스크립트
# 멱함수 분포(Power Law)를 따르는 팔로워 관계 생성

set -e

BASE_URL=${1:-"http://localhost:8080"}
TOTAL_USERS=${2:-1000}  # 기본값 1000명 (테스트용, 실전은 10000)

echo "=================================================="
echo "테스트 데이터 생성 시작"
echo "=================================================="
echo "Base URL: $BASE_URL"
echo "Total Users: $TOTAL_USERS"
echo ""

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 사용자 생성 함수
create_user() {
    local username=$1
    local email=$2
    local bio=$3

    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/v1/users" \
        -H "Content-Type: application/json" \
        -d "{
            \"username\": \"$username\",
            \"email\": \"$email\",
            \"password\": \"test1234\",
            \"bio\": \"$bio\"
        }")

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    if [ "$http_code" -eq 201 ]; then
        user_id=$(echo "$body" | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
        echo "$user_id"
    else
        echo "0"
    fi
}

# 팔로우 함수
follow_user() {
    local follower_id=$1
    local followee_id=$2

    curl -s -X POST "$BASE_URL/api/v1/users/$follower_id/follow" \
        -H "Content-Type: application/json" \
        -d "{\"followeeId\": $followee_id}" > /dev/null
}

echo "${GREEN}[1/5] 셀럽 사용자 생성 (1명)${NC}"
echo "  - 목표 팔로워: 100,000명"
celeb_id=$(create_user "celeb_user" "celeb@test.com" "Famous Celebrity ⭐")
echo "  Created: User ID $celeb_id"
echo ""

echo "${GREEN}[2/5] 인플루언서 생성 (10명)${NC}"
echo "  - 목표 팔로워: 10,000~50,000명"
influencer_ids=()
for i in {1..10}; do
    followers=$((10000 + RANDOM % 40000))
    id=$(create_user "influencer_$i" "influencer_$i@test.com" "Influencer with ${followers}+ followers")
    influencer_ids+=("$id")
    echo "  Created: User ID $id (target: $followers followers)"
done
echo ""

echo "${GREEN}[3/5] 중간 유저 생성 (100명)${NC}"
echo "  - 목표 팔로워: 1,000~10,000명"
mid_tier_ids=()
for i in {1..100}; do
    followers=$((1000 + RANDOM % 9000))
    id=$(create_user "miduser_$i" "miduser_$i@test.com" "Mid-tier user (~$followers followers)")
    mid_tier_ids+=("$id")
    if [ $((i % 20)) -eq 0 ]; then
        echo "  Progress: $i/100"
    fi
done
echo "  Completed: 100 users created"
echo ""

echo "${GREEN}[4/5] 일반 유저 생성${NC}"
regular_count=$((TOTAL_USERS - 111))
echo "  - 일반 유저 수: $regular_count명"
echo "  - 목표 팔로워: 평균 100명"
regular_ids=()
for i in $(seq 1 $regular_count); do
    id=$(create_user "user_$i" "user_$i@test.com" "Regular user")
    regular_ids+=("$id")
    if [ $((i % 100)) -eq 0 ]; then
        echo "  Progress: $i/$regular_count"
    fi
done
echo "  Completed: $regular_count users created"
echo ""

echo "${GREEN}[5/5] 팔로우 관계 생성 (Power Law Distribution)${NC}"
echo ""

# 모든 user ID 모으기
all_user_ids=($celeb_id "${influencer_ids[@]}" "${mid_tier_ids[@]}" "${regular_ids[@]}")

# 셀럽 팔로우 (80%의 유저가 팔로우)
echo "${YELLOW}  [5-1] 셀럽 팔로우 생성${NC}"
follow_count=0
target=$((TOTAL_USERS * 80 / 100))
for user_id in "${all_user_ids[@]}"; do
    if [ "$user_id" != "$celeb_id" ] && [ $((RANDOM % 100)) -lt 80 ]; then
        follow_user "$user_id" "$celeb_id"
        follow_count=$((follow_count + 1))
        if [ $((follow_count % 100)) -eq 0 ]; then
            echo "    Progress: $follow_count/$target"
        fi
    fi
done
echo "    Completed: $follow_count followers for celeb (ID: $celeb_id)"
echo ""

# 인플루언서 팔로우 (20-50%의 유저가 각 인플루언서 팔로우)
echo "${YELLOW}  [5-2] 인플루언서 팔로우 생성${NC}"
for inf_id in "${influencer_ids[@]}"; do
    follow_prob=$((20 + RANDOM % 30))  # 20-50%
    follow_count=0
    for user_id in "${all_user_ids[@]}"; do
        if [ "$user_id" != "$inf_id" ] && [ $((RANDOM % 100)) -lt $follow_prob ]; then
            follow_user "$user_id" "$inf_id"
            follow_count=$((follow_count + 1))
        fi
    done
    echo "    Influencer ID $inf_id: $follow_count followers"
done
echo ""

# 중간 유저 팔로우 (5-15%의 유저가 팔로우)
echo "${YELLOW}  [5-3] 중간 유저 팔로우 생성${NC}"
processed=0
for mid_id in "${mid_tier_ids[@]}"; do
    follow_prob=$((5 + RANDOM % 10))  # 5-15%
    for user_id in "${all_user_ids[@]}"; do
        if [ "$user_id" != "$mid_id" ] && [ $((RANDOM % 100)) -lt $follow_prob ]; then
            follow_user "$user_id" "$mid_id"
        fi
    done
    processed=$((processed + 1))
    if [ $((processed % 20)) -eq 0 ]; then
        echo "    Progress: $processed/100"
    fi
done
echo "    Completed: 100 mid-tier users"
echo ""

# 일반 유저 간 랜덤 팔로우 (평균 100명)
echo "${YELLOW}  [5-4] 일반 유저 간 팔로우 생성${NC}"
echo "    각 유저가 평균 100명 팔로우..."
processed=0
for user_id in "${regular_ids[@]}"; do
    # 각 유저가 50-150명 팔로우
    follow_target=$((50 + RANDOM % 100))
    followed=0

    # 랜덤하게 다른 유저들 팔로우
    for _ in $(seq 1 $follow_target); do
        random_idx=$((RANDOM % ${#all_user_ids[@]}))
        target_id="${all_user_ids[$random_idx]}"

        if [ "$target_id" != "$user_id" ]; then
            follow_user "$user_id" "$target_id"
            followed=$((followed + 1))
        fi
    done

    processed=$((processed + 1))
    if [ $((processed % 50)) -eq 0 ]; then
        echo "    Progress: $processed/$regular_count"
    fi
done
echo "    Completed: Regular user follows"
echo ""

echo "=================================================="
echo "${GREEN}테스트 데이터 생성 완료!${NC}"
echo "=================================================="
echo ""
echo "생성된 사용자:"
echo "  - 셀럽: 1명 (ID: $celeb_id)"
echo "  - 인플루언서: 10명"
echo "  - 중간 유저: 100명"
echo "  - 일반 유저: $regular_count명"
echo "  - 총: $TOTAL_USERS명"
echo ""
echo "주요 계정 정보:"
echo "  - Username: celeb_user, Password: test1234"
echo "  - Username: influencer_1~10, Password: test1234"
echo ""
echo "다음 단계:"
echo "  1. 셀럽으로 트윗 작성: User ID $celeb_id"
echo "  2. k6로 부하 테스트 실행"
echo "  3. Timeline 조회 성능 측정"
echo ""
