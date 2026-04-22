# ADR 0005: Vite over Create React App

**Status:** Accepted
**Date:** 2026-04-22

## Context

The original POC used Create React App (CRA). CRA was officially deprecated in early 2025. New React 19 projects default to Vite (or Next.js App Router, for full-stack SSR).

## Decision

Migrate the frontend to **Vite 6** + React 19 + TypeScript 5 + Tailwind 4.

## Consequences

- **Positive — speed.** Dev server + HMR are an order of magnitude faster than CRA. Cold build is ~400ms vs CRA's ~10s.
- **Positive — config ergonomics.** Vite's `vite.config.ts` is a single file. CRA needed `react-app-rewired` or `craco` for any non-default config.
- **Positive — ecosystem.** Tailwind 4's `@tailwindcss/vite` plugin, pdf.js `?url` worker imports, and Vitest integration are first-class in Vite.
- **Negative — migration cost.** Required rewriting all JS to TS, replacing `fetch` with axios interceptors, switching from `react-scripts start` to `npm run dev`, etc. Done in one Plan 2 sweep.
- **Negative — deprecation risk.** Vite will also age. We depend on `@vitejs/plugin-react` staying compatible with React 19.

## Alternatives considered

1. Next.js App Router — rejected; we don't need SSR/RSC, and the routing+cache model adds scope.
2. CRA (stay) — rejected; deprecated.
3. esbuild / parcel directly — rejected; Vite's plugin ecosystem + Vitest integration is mature.
