#!/bin/bash
# ============================================================================
#  URL Shortener — End-to-End cURL Test Suite
#  Host: http://localhost:8080
#  Run:  bash e2e_curl_tests.sh
# ============================================================================

BASE="http://localhost:8080"
PASS=0
FAIL=0
TOTAL=0

# ── Helpers ──────────────────────────────────────────────────────────────────
green()  { echo -e "\033[32m  PASS: $1\033[0m"; }
red()    { echo -e "\033[31m  FAIL: $1\033[0m"; }
yellow() { echo -e "\033[33m  NOTE: $1\033[0m"; }
header() { echo ""; echo "============================================"; echo "  $1"; echo "============================================"; }

assert_status() {
  TOTAL=$((TOTAL+1))
  if [ "$2" = "$3" ]; then
    green "$1 (HTTP $3)"
    PASS=$((PASS+1))
  else
    red "$1 — expected HTTP $2 but got HTTP $3"
    echo "     Body: $4"
    FAIL=$((FAIL+1))
  fi
}

assert_body_contains() {
  TOTAL=$((TOTAL+1))
  if echo "$3" | grep -qi "$2"; then
    green "$1"
    PASS=$((PASS+1))
  else
    red "$1 — body missing '$2'"
    echo "     Body: $3"
    FAIL=$((FAIL+1))
  fi
}

# Extract JSON field value (simple, no jq needed)
# Usage: json_field "fieldName" "$json_string"
json_field() {
  echo "$2" | sed 's/,/\n/g' | sed 's/[{}]//g' | grep "\"$1\"" | sed "s/.*\"$1\"[[:space:]]*:[[:space:]]*\"*//;s/\".*//;s/[[:space:]]*$//"
}

# Extract short key from shortenurl field (last path segment)
extract_short_key() {
  local url
  url=$(json_field "shortenurl" "$1")
  echo "$url" | sed 's|.*/||'
}

# POST JSON and capture status + body
do_post() {
  local RESP
  RESP=$(curl -s -w "\nHTTPSTATUS:%{http_code}" -X POST "$1" \
    -H "Content-Type: application/json" -d "$2" 2>/dev/null)
  HTTP_CODE=$(echo "$RESP" | grep -o 'HTTPSTATUS:[0-9]*' | sed 's/HTTPSTATUS://')
  HTTP_BODY=$(echo "$RESP" | sed '/HTTPSTATUS:/d')
}

do_put() {
  local RESP
  RESP=$(curl -s -w "\nHTTPSTATUS:%{http_code}" -X PUT "$1" \
    -H "Content-Type: application/json" -d "$2" 2>/dev/null)
  HTTP_CODE=$(echo "$RESP" | grep -o 'HTTPSTATUS:[0-9]*' | sed 's/HTTPSTATUS://')
  HTTP_BODY=$(echo "$RESP" | sed '/HTTPSTATUS:/d')
}

do_delete() {
  local RESP
  RESP=$(curl -s -w "\nHTTPSTATUS:%{http_code}" -X DELETE "$1" 2>/dev/null)
  HTTP_CODE=$(echo "$RESP" | grep -o 'HTTPSTATUS:[0-9]*' | sed 's/HTTPSTATUS://')
  HTTP_BODY=$(echo "$RESP" | sed '/HTTPSTATUS:/d')
}

do_get_no_follow() {
  local RESP
  RESP=$(curl -s -o /dev/null -w "%{http_code} %{redirect_url}" -X GET "$1" 2>/dev/null)
  HTTP_CODE=$(echo "$RESP" | awk '{print $1}')
  REDIRECT_URL=$(echo "$RESP" | awk '{print $2}')
}

# ============================================================================
header "SECTION 1: Standard URL Shortening (Anonymous)"
# ============================================================================

# 1.1 Happy path
do_post "$BASE/api/shorturl" '{"url":"https://www.wikipedia.org"}'
assert_status "1.1 Shorten valid URL" "202" "$HTTP_CODE" "$HTTP_BODY"
assert_body_contains "1.1b Has destinationUrl" "destinationUrl" "$HTTP_BODY"
SIMPLE_KEY=$(json_field "destinationUrl" "$HTTP_BODY" | sed "s|$BASE/||")
echo "     -> Simple key: $SIMPLE_KEY"

# 1.2 Second URL
do_post "$BASE/api/shorturl" '{"url":"https://www.github.com"}'
assert_status "1.2 Shorten second URL" "202" "$HTTP_CODE" "$HTTP_BODY"

# 1.3 Empty URL
do_post "$BASE/api/shorturl" '{"url":""}'
assert_status "1.3 Empty URL string" "202" "$HTTP_CODE" "$HTTP_BODY"
yellow "Server accepts empty URL (no validation)"

# 1.4 Missing url field
do_post "$BASE/api/shorturl" '{}'
assert_status "1.4 Missing url field" "202" "$HTTP_CODE" "$HTTP_BODY"
yellow "url field is null -> stored as null"

# ============================================================================
header "SECTION 2: Standard Redirection"
# ============================================================================

# 2.1 Valid redirect
if [ -n "$SIMPLE_KEY" ]; then
  do_get_no_follow "$BASE/$SIMPLE_KEY"
  assert_status "2.1 Redirect simple URL" "301" "$HTTP_CODE" ""
  assert_body_contains "2.1b Redirects to wikipedia" "wikipedia" "$REDIRECT_URL"
fi

# 2.2 Non-existent key
do_get_no_follow "$BASE/nonExistentKey123"
assert_status "2.2 Non-existent key -> 301 error" "301" "$HTTP_CODE" ""
assert_body_contains "2.2b Error query param" "error" "$REDIRECT_URL"

# ============================================================================
header "SECTION 3: Pro URL Creation"
# ============================================================================

# 3.1 Full-featured pro URL
do_post "$BASE/api/pro/url" '{
  "userId":"user_test_1",
  "url":"https://www.deepseek.com",
  "active":true,
  "timeExpiry":"2027-12-31",
  "remainingClicks":1000,
  "timeExpiryEnabled":true,
  "remainingClicksEnabled":true,
  "passwordEnabled":false
}'
assert_status "3.1 Full-featured pro URL" "201" "$HTTP_CODE" "$HTTP_BODY"
assert_body_contains "3.1b Has shortenurl" "shortenurl" "$HTTP_BODY"
assert_body_contains "3.1c Has deepseek" "deepseek" "$HTTP_BODY"
PRO_KEY=$(extract_short_key "$HTTP_BODY")
echo "     -> Pro key: $PRO_KEY"

# 3.2 Minimal pro URL
do_post "$BASE/api/pro/url" '{
  "userId":"user_test_2",
  "url":"https://www.google.com"
}'
assert_status "3.2 Minimal pro URL" "201" "$HTTP_CODE" "$HTTP_BODY"
PRO_KEY2=$(extract_short_key "$HTTP_BODY")
echo "     -> Pro key 2: $PRO_KEY2"

# 3.3 Clicks disabled
do_post "$BASE/api/pro/url" '{
  "userId":"user_test_3",
  "url":"https://www.example.com",
  "remainingClicksEnabled":false,
  "remainingClicks":500
}'
assert_status "3.3 Clicks disabled -> stores -1" "201" "$HTTP_CODE" "$HTTP_BODY"
PRO_KEY3=$(extract_short_key "$HTTP_BODY")
echo "     -> Pro key 3: $PRO_KEY3"

# 3.4 Password enabled
do_post "$BASE/api/pro/url" '{
  "userId":"user_pwd",
  "url":"https://secret.example.com",
  "passwordEnabled":true,
  "passHash":"mySecretHash123"
}'
assert_status "3.4 Password-protected pro URL" "201" "$HTTP_CODE" "$HTTP_BODY"
PRO_KEY_PWD=$(extract_short_key "$HTTP_BODY")
echo "     -> Pro key (pwd): $PRO_KEY_PWD"

# 3.5 Missing userId
do_post "$BASE/api/pro/url" '{"url":"https://www.nouserid.com"}'
assert_status "3.5 Missing userId -> error" "301" "$HTTP_CODE" "$HTTP_BODY"

# 3.6 Blank userId
do_post "$BASE/api/pro/url" '{"userId":"","url":"https://www.blankuser.com"}'
assert_status "3.6 Blank userId -> error" "301" "$HTTP_CODE" "$HTTP_BODY"

# 3.7 Click-limited (2 clicks)
do_post "$BASE/api/pro/url" '{
  "userId":"click_tester",
  "url":"https://www.clicklimit.com",
  "remainingClicksEnabled":true,
  "remainingClicks":2
}'
assert_status "3.7 Pro URL with 2-click limit" "201" "$HTTP_CODE" "$HTTP_BODY"
PRO_KEY_CLICKS=$(extract_short_key "$HTTP_BODY")
echo "     -> Pro key (click-limited): $PRO_KEY_CLICKS"

# 3.8 Created inactive
do_post "$BASE/api/pro/url" '{
  "userId":"inactive_user",
  "url":"https://www.inactive.com",
  "active":false
}'
assert_status "3.8 Create inactive pro URL" "201" "$HTTP_CODE" "$HTTP_BODY"
PRO_KEY_INACTIVE=$(extract_short_key "$HTTP_BODY")
echo "     -> Pro key (inactive): $PRO_KEY_INACTIVE"

# ============================================================================
header "SECTION 4: Pro URL Redirection"
# ============================================================================

# 4.1 Valid pro redirect
if [ -n "$PRO_KEY" ]; then
  do_get_no_follow "$BASE/$PRO_KEY"
  assert_status "4.1 Pro redirect -> 301" "301" "$HTTP_CODE" ""
  assert_body_contains "4.1b Goes to deepseek" "deepseek" "$REDIRECT_URL"
fi

# 4.2 Inactive link
if [ -n "$PRO_KEY_INACTIVE" ]; then
  do_get_no_follow "$BASE/$PRO_KEY_INACTIVE"
  assert_status "4.2 Inactive link -> error" "301" "$HTTP_CODE" ""
  assert_body_contains "4.2b Error page" "error" "$REDIRECT_URL"
fi

# 4.3 Click exhaustion
if [ -n "$PRO_KEY_CLICKS" ]; then
  do_get_no_follow "$BASE/$PRO_KEY_CLICKS"
  assert_status "4.3a Click 1 of 2" "301" "$HTTP_CODE" ""

  do_get_no_follow "$BASE/$PRO_KEY_CLICKS"
  assert_status "4.3b Click 2 of 2" "301" "$HTTP_CODE" ""

  do_get_no_follow "$BASE/$PRO_KEY_CLICKS"
  assert_status "4.3c Click 3 of 2 -> error" "301" "$HTTP_CODE" ""
  assert_body_contains "4.3d Error about limit" "error" "$REDIRECT_URL"
fi

# 4.4 Non-existent pro key
do_get_no_follow "$BASE/sNONEXISTENT999"
assert_status "4.4 Non-existent pro key" "301" "$HTTP_CODE" ""

# ============================================================================
header "SECTION 5: Update Metadata (PUT /api/update)"
# ============================================================================

# 5.1 Update destination URL
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"destinationUrl\":\"https://www.google.com\"}"
  assert_status "5.1 Update destination" "202" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "5.1b New dest=google" "google" "$HTTP_BODY"
fi

# 5.2 Deactivate
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"isActive\":\"false\"}"
  assert_status "5.2 Deactivate" "202" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "5.2b isActive false" "false" "$HTTP_BODY"
fi

# 5.3 Verify deactivated -> blocked
if [ -n "$PRO_KEY" ]; then
  do_get_no_follow "$BASE/$PRO_KEY"
  assert_status "5.3 Deactivated -> error" "301" "$HTTP_CODE" ""
  assert_body_contains "5.3b Error page" "error" "$REDIRECT_URL"
fi

# 5.4 Re-activate
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"isActive\":\"true\"}"
  assert_status "5.4 Re-activate" "202" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "5.4b isActive true" "true" "$HTTP_BODY"
fi

# 5.5 Reactivated works
if [ -n "$PRO_KEY" ]; then
  do_get_no_follow "$BASE/$PRO_KEY"
  assert_status "5.5 Reactivated redirects" "301" "$HTTP_CODE" ""
  assert_body_contains "5.5b Goes to google" "google" "$REDIRECT_URL"
fi

# 5.6 Add remaining clicks
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"remainingClicks\":50}"
  assert_status "5.6 Add 50 clicks" "202" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "5.6b remainingClicks" "remainingClicks" "$HTTP_BODY"
fi

# 5.7 Update expiry
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"timeExpiry\":\"2028-06-15\"}"
  assert_status "5.7 Update expiry" "202" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "5.7b Expiry 2028" "2028" "$HTTP_BODY"
fi

# 5.8 Past expiry -> error
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"timeExpiry\":\"2020-01-01\"}"
  assert_status "5.8 Past expiry -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 5.9 Wrong userId -> unauthorized
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"attacker\",\"destinationUrl\":\"https://evil.com\"}"
  assert_status "5.9 Wrong userId -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 5.10 Non-existent key
do_put "$BASE/api/update" '{"shortUrl":"sNONEXISTENT","userId":"user_test_1","isActive":"false"}'
assert_status "5.10 Non-existent key -> error" "301" "$HTTP_CODE" "$HTTP_BODY"

# 5.11 Update password
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"password\":\"newSecret\"}"
  assert_status "5.11 Update password" "202" "$HTTP_CODE" "$HTTP_BODY"
fi

# 5.12 Multi-field update
if [ -n "$PRO_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$PRO_KEY\",\"userId\":\"user_test_1\",\"isActive\":\"true\",\"destinationUrl\":\"https://www.deepseek.com\",\"remainingClicks\":200,\"timeExpiry\":\"2029-01-01\"}"
  assert_status "5.12 Multi-field update" "202" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "5.12b deepseek restored" "deepseek" "$HTTP_BODY"
fi

# ============================================================================
header "SECTION 6: Change URL Alias (PUT /api/update/key)"
# ============================================================================

# 6.1 Change alias
if [ -n "$PRO_KEY2" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$PRO_KEY2\",\"newShortUrl\":\"my-custom-link\",\"userId\":\"user_test_2\"}"
  assert_status "6.1 Change alias" "202" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "6.1b Has custom alias" "my-custom-link" "$HTTP_BODY"
  PRO_KEY2_NEW="smy-custom-link"
fi

# 6.2 Old key no longer works
if [ -n "$PRO_KEY2" ] && [ -n "$PRO_KEY2_NEW" ]; then
  do_get_no_follow "$BASE/$PRO_KEY2"
  assert_status "6.2 Old key -> error" "301" "$HTTP_CODE" ""
  assert_body_contains "6.2b Error page" "error" "$REDIRECT_URL"
fi

# 6.3 New alias works
if [ -n "$PRO_KEY2_NEW" ]; then
  do_get_no_follow "$BASE/$PRO_KEY2_NEW"
  assert_status "6.3 New alias redirects" "301" "$HTTP_CODE" ""
  assert_body_contains "6.3b Goes to google" "google" "$REDIRECT_URL"
fi

# 6.4 Same alias -> error
if [ -n "$PRO_KEY2_NEW" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$PRO_KEY2_NEW\",\"newShortUrl\":\"my-custom-link\",\"userId\":\"user_test_2\"}"
  assert_status "6.4 Same alias -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 6.5 Empty newShortUrl -> error
if [ -n "$PRO_KEY2_NEW" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$PRO_KEY2_NEW\",\"newShortUrl\":\"\",\"userId\":\"user_test_2\"}"
  assert_status "6.5 Empty alias -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 6.6 Null newShortUrl -> error
if [ -n "$PRO_KEY2_NEW" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$PRO_KEY2_NEW\",\"userId\":\"user_test_2\"}"
  assert_status "6.6 Null alias -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 6.7 Special chars -> error
if [ -n "$PRO_KEY2_NEW" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$PRO_KEY2_NEW\",\"newShortUrl\":\"bad!@#link\",\"userId\":\"user_test_2\"}"
  assert_status "6.7 Special chars -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 6.8 Wrong userId -> unauthorized
if [ -n "$PRO_KEY2_NEW" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$PRO_KEY2_NEW\",\"newShortUrl\":\"stolen\",\"userId\":\"hacker\"}"
  assert_status "6.8 Wrong userId -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 6.9 Valid alias with underscores/hyphens
if [ -n "$PRO_KEY2_NEW" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$PRO_KEY2_NEW\",\"newShortUrl\":\"my_final-link\",\"userId\":\"user_test_2\"}"
  assert_status "6.9 Underscores/hyphens OK" "202" "$HTTP_CODE" "$HTTP_BODY"
  PRO_KEY2_FINAL="smy_final-link"
fi

# ============================================================================
header "SECTION 7: Delete Pro URL (DELETE /api/delete/{id})"
# ============================================================================

# 7.1 Delete existing
if [ -n "$PRO_KEY3" ]; then
  do_delete "$BASE/api/delete/$PRO_KEY3"
  assert_status "7.1 Delete existing" "200" "$HTTP_CODE" "$HTTP_BODY"
  assert_body_contains "7.1b Success msg" "Successfully Deleted" "$HTTP_BODY"
fi

# 7.2 Verify deleted -> error
if [ -n "$PRO_KEY3" ]; then
  do_get_no_follow "$BASE/$PRO_KEY3"
  assert_status "7.2 Deleted -> error" "301" "$HTTP_CODE" ""
fi

# 7.3 Double-delete -> error
if [ -n "$PRO_KEY3" ]; then
  do_delete "$BASE/api/delete/$PRO_KEY3"
  assert_status "7.3 Double-delete -> error" "301" "$HTTP_CODE" "$HTTP_BODY"
fi

# 7.4 Non-existent delete -> error
do_delete "$BASE/api/delete/sNEVEREXISTED"
assert_status "7.4 Delete non-existent -> error" "301" "$HTTP_CODE" "$HTTP_BODY"

# ============================================================================
header "SECTION 8: Full Lifecycle Integration"
# ============================================================================

echo ""
echo "  Full lifecycle: create -> update -> rename -> redirect -> delete"

# Create
do_post "$BASE/api/pro/url" '{"userId":"lc_user","url":"https://www.lifecycle-start.com","remainingClicksEnabled":true,"remainingClicks":100}'
assert_status "8.1a Create" "201" "$HTTP_CODE" "$HTTP_BODY"
LC_KEY=$(extract_short_key "$HTTP_BODY")
echo "     -> Lifecycle key: $LC_KEY"

# Update destination
if [ -n "$LC_KEY" ]; then
  do_put "$BASE/api/update" "{\"shortUrl\":\"$LC_KEY\",\"userId\":\"lc_user\",\"destinationUrl\":\"https://www.lifecycle-updated.com\"}"
  assert_status "8.1b Update dest" "202" "$HTTP_CODE" "$HTTP_BODY"
fi

# Change key
if [ -n "$LC_KEY" ]; then
  do_put "$BASE/api/update/key" "{\"shortUrl\":\"$LC_KEY\",\"newShortUrl\":\"lifecycle-final\",\"userId\":\"lc_user\"}"
  assert_status "8.1c Change alias" "202" "$HTTP_CODE" "$HTTP_BODY"
  LC_NEW="slifecycle-final"
fi

# Redirect via new key
if [ -n "$LC_NEW" ]; then
  do_get_no_follow "$BASE/$LC_NEW"
  assert_status "8.1d Redirect works" "301" "$HTTP_CODE" ""
  assert_body_contains "8.1e Goes to updated dest" "lifecycle-updated" "$REDIRECT_URL"
fi

# Delete
if [ -n "$LC_NEW" ]; then
  do_delete "$BASE/api/delete/$LC_NEW"
  assert_status "8.1f Delete" "200" "$HTTP_CODE" "$HTTP_BODY"
fi

# Verify gone
if [ -n "$LC_NEW" ]; then
  do_get_no_follow "$BASE/$LC_NEW"
  assert_status "8.1g Gone after delete" "301" "$HTTP_CODE" ""
  assert_body_contains "8.1h Error page" "error" "$REDIRECT_URL"
fi

# Burst test
echo ""
echo "  Burst create test (5 URLs)..."
for i in 1 2 3 4 5; do
  do_post "$BASE/api/pro/url" "{\"userId\":\"burst\",\"url\":\"https://burst-$i.com\"}"
  assert_status "8.2.$i Burst #$i" "201" "$HTTP_CODE" "$HTTP_BODY"
done

# ============================================================================
header "SECTION 9: HTTP Edge Cases"
# ============================================================================

# 9.1 Wrong HTTP method
RESP=$(curl -s -w "\nHTTPSTATUS:%{http_code}" -X GET "$BASE/api/pro/url" 2>/dev/null)
HTTP_CODE=$(echo "$RESP" | grep -o 'HTTPSTATUS:[0-9]*' | sed 's/HTTPSTATUS://')
TOTAL=$((TOTAL+1))
if [ "$HTTP_CODE" = "405" ] || [ "$HTTP_CODE" = "301" ]; then
  green "9.1 GET on POST endpoint -> $HTTP_CODE"; PASS=$((PASS+1))
else
  red "9.1 GET on POST endpoint -> unexpected $HTTP_CODE"; FAIL=$((FAIL+1))
fi

# 9.2 Missing Content-Type
RESP=$(curl -s -w "\nHTTPSTATUS:%{http_code}" -X POST "$BASE/api/shorturl" -d '{"url":"https://example.com"}' 2>/dev/null)
HTTP_CODE=$(echo "$RESP" | grep -o 'HTTPSTATUS:[0-9]*' | sed 's/HTTPSTATUS://')
TOTAL=$((TOTAL+1))
if [ "$HTTP_CODE" = "415" ] || [ "$HTTP_CODE" = "301" ] || [ "$HTTP_CODE" = "400" ]; then
  green "9.2 No Content-Type -> $HTTP_CODE"; PASS=$((PASS+1))
else
  red "9.2 No Content-Type -> unexpected $HTTP_CODE"; FAIL=$((FAIL+1))
fi

# 9.3 Malformed JSON
RESP=$(curl -s -w "\nHTTPSTATUS:%{http_code}" -X POST "$BASE/api/pro/url" -H "Content-Type: application/json" -d '{bad json}' 2>/dev/null)
HTTP_CODE=$(echo "$RESP" | grep -o 'HTTPSTATUS:[0-9]*' | sed 's/HTTPSTATUS://')
TOTAL=$((TOTAL+1))
if [ "$HTTP_CODE" = "400" ] || [ "$HTTP_CODE" = "301" ]; then
  green "9.3 Malformed JSON -> $HTTP_CODE"; PASS=$((PASS+1))
else
  red "9.3 Malformed JSON -> unexpected $HTTP_CODE"; FAIL=$((FAIL+1))
fi

# ============================================================================
header "FINAL RESULTS"
# ============================================================================
echo ""
echo "  Total Tests : $TOTAL"
echo "  Passed      : $PASS"
echo "  Failed      : $FAIL"
echo ""
if [ "$FAIL" -eq 0 ]; then
  echo "  ALL TESTS PASSED!"
else
  echo "  SOME TESTS FAILED - review output above"
fi
echo ""
