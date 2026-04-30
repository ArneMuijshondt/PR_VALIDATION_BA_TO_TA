#!/usr/bin/env bash
# Simulates the repository_dispatch that Jenkins sends on a PR build failure.
# Use this to test jenkins-companion.yml without a running Jenkins instance.
#
# Usage:
#   export GITHUB_TOKEN=<your_pat>
#   ./jenkins/test-dispatch.sh <pr_number>
#
# The PAT needs: repo scope (repository_dispatch + PR comment).

set -euo pipefail

# ── args ─────────────────────────────────────────────────────────────────────
PR_NUMBER="${1:-}"
if [ -z "$PR_NUMBER" ]; then
  echo "Usage: $0 <pr_number>"
  exit 1
fi

GITHUB_TOKEN="${GITHUB_TOKEN:-}"
if [ -z "$GITHUB_TOKEN" ]; then
  echo "Error: GITHUB_TOKEN is not set."
  echo "  export GITHUB_TOKEN=<your_pat>"
  exit 1
fi

REPO="ArneMuijshondt/Testrepo"

# ── fetch PR branch ───────────────────────────────────────────────────────────
echo "Fetching PR #${PR_NUMBER} branch..."
BRANCH=$(curl -sf \
  -H "Authorization: token ${GITHUB_TOKEN}" \
  "https://api.github.com/repos/${REPO}/pulls/${PR_NUMBER}" \
  | jq -r '.head.ref')

if [ -z "$BRANCH" ] || [ "$BRANCH" = "null" ]; then
  echo "Error: could not resolve branch for PR #${PR_NUMBER}. Does the PR exist?"
  exit 1
fi
echo "  Branch: ${BRANCH}"

# ── fake build logs ───────────────────────────────────────────────────────────
# Realistic Maven test failure. Edit this block to simulate different failures.
read -r -d '' FAKE_LOGS << 'LOGS' || true
[INFO] Scanning for projects...
[INFO] --- maven-compiler-plugin:3.13.0:compile (default-compile) @ Testrepo ---
[INFO] Nothing to compile - all classes are up to date
[INFO] --- maven-surefire-plugin:3.5.2:test (default-test) @ Testrepo ---
[INFO] Running com.hessers.testrepo.service.ShipmentServiceTest
[ERROR] Tests run: 3, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.412 s <<< FAILURE! -- in com.hessers.testrepo.service.ShipmentServiceTest
[ERROR] com.hessers.testrepo.service.ShipmentServiceTest.createShipment_shouldPersistAndReturn -- Time elapsed: 0.038 s <<< FAILURE!
org.opentest4j.AssertionFailedError: expected: <DELIVERED> but was: <PENDING>
        at org.junit.jupiter.api.AssertionFailedError.<init>(AssertionFailedError.java:57)
        at org.junit.jupiter.api.Assertions.failNotEqual(Assertions.java:912)
        at org.junit.jupiter.api.Assertions.assertEquals(Assertions.java:444)
        at com.hessers.testrepo.service.ShipmentServiceTest.createShipment_shouldPersistAndReturn(ShipmentServiceTest.java:48)
[INFO] Running com.hessers.testrepo.service.CustomerServiceTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.hessers.testrepo.service.DriverServiceTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[ERROR] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[ERROR] Failures:
[ERROR]   ShipmentServiceTest.createShipment_shouldPersistAndReturn:48
[ERROR]     expected: <DELIVERED> but was: <PENDING>
[INFO] ------------------------------------------------------------------------
[INFO] BUILD FAILURE
[INFO] Total time: 4.231 s
LOGS

# ── build payload ─────────────────────────────────────────────────────────────
PAYLOAD=$(jq -n \
  --arg branch      "$BRANCH" \
  --arg pr_number   "$PR_NUMBER" \
  --arg logs        "$FAKE_LOGS" \
  --arg job_name    "Testrepo/PR-${PR_NUMBER}" \
  --arg build_number "42" \
  '{
    event_type: "jenkins-build-failure",
    client_payload: {
      pr_number:    $pr_number,
      branch:       $branch,
      build_url:    "",
      build_number: $build_number,
      job_name:     $job_name,
      logs:         $logs
    }
  }')

# ── fire ─────────────────────────────────────────────────────────────────────
echo "Sending repository_dispatch to ${REPO}..."
HTTP_STATUS=$(curl -s -o /dev/null -w '%{http_code}' \
  -X POST \
  -H "Authorization: token ${GITHUB_TOKEN}" \
  -H "Accept: application/vnd.github.v3+json" \
  -H "Content-Type: application/json" \
  "https://api.github.com/repos/${REPO}/dispatches" \
  --data-raw "$PAYLOAD")

if [ "$HTTP_STATUS" = "204" ]; then
  echo "Done (HTTP 204). The workflow should appear in:"
  echo "  https://github.com/${REPO}/actions/workflows/jenkins-companion.yml"
  echo ""
  echo "A comment will be posted on PR #${PR_NUMBER} once Copilot finishes."
else
  echo "Error: dispatch returned HTTP ${HTTP_STATUS}."
  echo "Check that your GITHUB_TOKEN has 'repo' scope and the PR exists."
  exit 1
fi
