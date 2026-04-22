# Security

## Reporting a vulnerability

If you find a security issue, please report it privately.

- Email: `joshuabascos@gmail.com`
- Subject line: `[SECURITY] pdf-esign-reference: <short description>`

Please do not open a public GitHub issue for vulnerabilities.

Include:

- Affected component (backend, frontend, a specific endpoint or file)
- Steps to reproduce
- Impact assessment, if known
- Suggested fix, if you have one

Expect an acknowledgement within 72 hours and a proposed remediation path within two weeks.

## Supported versions

`main` is the only supported branch. Once a tagged release exists, the two most recent minor versions will be supported for security fixes.

## Known-good security hygiene

This repo ships with:

- OWASP dependency-check in CI (`./mvnw verify` runs it, fails the build on CVSS ≥ 7)
- CodeQL workflow on PRs + weekly cron
- Dependabot weekly for Maven, npm, and GitHub Actions
- Magic-byte validation on uploaded files (headers can lie; magic bytes don't)
- `LogSanitizer.sanitize()` on every user-provided string before it hits a logger (prevents CRLF log injection)
- Security headers set via Quarkus config: `X-Content-Type-Options: nosniff`, `Referrer-Policy: no-referrer`, `X-Frame-Options: DENY`
- CORS allowlist configured; `*` is never the default
- No secrets tracked in the repo; `.env*` files are gitignored

## Out of scope

- Denial of service via large file uploads — we cap at the configured `app.pdf.max-size-mb` and `app.signature-image.max-size-mb`, but a determined attacker can still exhaust the network. Put this service behind a rate-limiting reverse proxy in production.
- Authenticated signing — this POC performs no user authentication. In production, wrap `POST /api/sign` with your preferred auth layer.
