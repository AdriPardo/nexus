#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

if [[ -z "${GITHUB_TOKEN:-}" ]]; then
  echo "Error: define GITHUB_TOKEN con permisos repo." >&2
  exit 1
fi

export GH_TOKEN="$GITHUB_TOKEN"
REPO_URL="${REPO_URL:-https://github.com/AdriPardo/nexus.git}"

gh auth setup-git

if git remote get-url origin >/dev/null 2>&1; then
  git remote set-url origin "$REPO_URL"
else
  git remote add origin "$REPO_URL"
fi

git push -u origin main

for branch in cursor/phase-0-foundation-d3bf cursor/phase-7-game-ux-d3bf cursor/phase-8-analytics-beta-d3bf cursor/tech-debt-cleanup-d3bf; do
  if git show-ref --verify --quiet "refs/heads/$branch"; then
    git push -u origin "$branch" || true
  fi
done

echo "Repositorio listo: $REPO_URL"
