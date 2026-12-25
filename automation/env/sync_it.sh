#!/usr/bin/env bash
set -euo pipefail

script_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
project=${PROJECT:-pxf-it}
service=${TEST_SERVICE:-mdw}
compose=(docker compose --project-name "$project" --profile '*' -f "$script_dir/docker-compose${USE_SSL:+-ssl}.yaml")

usage() {
  echo "Usage: $0 [--dry-run | --help]"
  echo "Sync local automation tests to a running master without running them."
}

dry_run=()
case "$#:${1:-}" in
  0:)
    ;;
  1:-h|1:--help)
    usage
    exit 0
    ;;
  1:--dry-run)
    dry_run=(--dry-run)
    ;;
  *)
    usage >&2
    exit 1
    ;;
esac

if ! command -v rsync >/dev/null; then
  echo 'rsync is required on the host.' >&2
  exit 1
fi

container=$("${compose[@]}" ps --status running -q "$service")
if [[ -z $container || $container == *$'\n'* ]]; then
  echo "Expected one running '$service' container in Compose project '$project'." >&2
  exit 1
fi

run=(docker exec -u gpadmin "$container" bash -lc)
test_home=$("${run[@]}" 'set -e; command -v rsync >/dev/null || { echo "rsync is required inside the master container." >&2; exit 1; }; cd "${TEST_HOME:?}"; test -f Makefile; pwd -P')

cd "$script_dir/.."
# Scope deletions to the directories listed below. Keep the Compose-mounted
# cluster definition and generated regression output on the receiving side.
rsync -rlpc --delete-delay --itemize-changes "${dry_run[@]}" \
  --exclude='/src/test/resources/sut/default.xml' \
  --exclude='/pxf_regress/pxf_regress' \
  --exclude='/sqlrepo/**/results/' --exclude='/sqlrepo/**/output/' \
  --exclude='/sqlrepo/**/regression.diffs' --exclude='/sqlrepo/**/*segment_logs' \
  -e 'docker exec -i -u gpadmin' \
  src sqlrepo local-repo pxf_regress Makefile pom.xml "$container:$test_home/"

if [[ ${#dry_run[@]} -gt 0 ]]; then
  exit 0
fi

# Force recompilation even if an updated source has an older timestamp.
"${run[@]}" 'cd "${TEST_HOME:?}" &&
  rm -rf target/{classes,test-classes,maven-status,generated-sources,generated-test-sources} &&
  rm -f pxf_regress/pxf_regress'