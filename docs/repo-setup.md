# Repo Setup — GitHub

Steps to configure the GitHub repo for this project after pushing the initial commit.

## Branch protection

Protect `main`:

```bash
gh api -X PUT /repos/joshuabascos/pdf-esign-reference/branches/main/protection \
  --input - <<'EOF'
{
  "required_status_checks": {
    "strict": true,
    "contexts": ["backend-ci", "frontend-ci", "codeql"]
  },
  "enforce_admins": true,
  "required_pull_request_reviews": {
    "required_approving_review_count": 1
  },
  "restrictions": null,
  "required_linear_history": true,
  "allow_force_pushes": false,
  "allow_deletions": false
}
EOF
```

## GitHub settings checklist

- [ ] Default branch: `main`
- [ ] Branch protection on `main` (via command above)
- [ ] Require PRs for changes
- [ ] Require status checks to pass (backend-ci, frontend-ci, codeql)
- [ ] Disable force-push + branch deletion
- [ ] Enable Dependabot alerts + security updates (repo settings -> Security)
- [ ] Enable CodeQL (automatic once the workflow runs once)

## Secrets to add (if needed)

This POC has no external service integrations — no secrets required for CI.

For future features:

- `OWASP_NVD_API_KEY` — if OWASP dep-check needs higher NVD rate limits
- `CODECOV_TOKEN` — if integrating Codecov

## Issue labels (suggested)

- `bug` (red)
- `enhancement` (green)
- `docs` (blue)
- `dependencies` (yellow — auto-applied by Dependabot)
- `good first issue`
- `help wanted`
