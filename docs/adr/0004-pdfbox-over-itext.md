# ADR 0004: Apache PDFBox over iText

**Status:** Accepted
**Date:** 2026-04-22

## Context

Two mature Java libraries can manipulate PDFs: Apache PDFBox and iText. Both can render images, overlay text, and save. They differ significantly in licensing and ergonomics.

## Decision

Use **Apache PDFBox 3.0.x**.

## Consequences

- **Positive — licensing.** PDFBox is Apache 2.0. iText 7 is AGPL / commercial — using iText in a permissively-licensed project requires a paid license. This POC is MIT; PDFBox is the only option that does not force a re-license.
- **Positive — API.** PDFBox 3's `Loader.loadPDF(bytes)` + `PDPageContentStream` are straightforward. Overlay-based signing (draw image + text at coordinates) maps naturally.
- **Negative — AcroForm ergonomics.** iText is stronger if we later add PDF form-field filling. PDFBox can do it but requires more code.
- **Negative — Coordinate gotcha.** PDFBox uses bottom-left origin; the frontend uses top-left. The `useManualPlot` hook inverts Y on emit so the rest of the stack is consistent.

## Alternatives considered

1. iText 7 — rejected on license grounds for a public MIT repo.
2. Pure PDF manipulation via `pdfbox` + custom coordinate math — this is what we do.
3. Server-side `pdftk`/`qpdf` — rejected; shelling out introduces packaging complexity and platform-specific binaries.
