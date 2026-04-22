# Manual Plot (E‑Signature Drag & Bounds Control) – PRD
**Product:** PDF E‑Signature POC (React + Quarkus)
**Feature Type:** Document Interaction / E‑Signature Placement
**Author:** Joshua Bascos
**Date:** 2025-09-29

---

## Overview
Add a Manual Plot mode to the existing e‑signature flow so users can drag a signature overlay within the PDF viewer and drop it inside page bounds. The backend will accept normalized coordinates and render the signature at the specified location per page using PDFBox.

---

## Functional Requirements

| Requirement ID | Description | User Story | Expected Behavior/Outcome |
|---|---|---|---|
| FR001 | Bounds Enforcement | As a user, I want the signature to stay within the document area. | Dragging is clamped to the visible page; overflow is prevented. |
| FR002 | Manual Plot / Drag | As a user, I want to drag and drop the signature. | Toggle manual mode, drag handle appears; release commits coordinates. |
| FR003 | Auto vs Manual | As a user, I want both auto and manual placement. | Default auto (existing left/right). Manual overrides when on. |
| FR004 | Multi‑Page | As a user, I want to place on any page. | Placement applies to the active page; position saved with page index. |
| FR005 | Visual Guides | As a user, I want visual cues while dragging. | Bounding box with ghost outline; red edge at bounds. |
| FR006 | Position Persistence | As a user, I want the position preserved across attempts. | Manual coordinates included in the sign request and reflected in output. |
| FR007 | Audit & Logging | As a compliance officer, I want final position logged. | Logs: user, timestamp, page, normalized (x,y), mode, size. |

---

## Current Repo Capabilities
- Frontend (`frontend/src/App.js`): uploads `signatureFile`, `pdfFile`, `userName`, `pageOption`, `specificPages`, `signatureSize`, `signaturePosition`; calls `POST http://localhost:8081/pdf/sign`.
- Backend (`backend/src/main/java/com/example/PdfSignService.java`): signs selected pages; size presets; bottom left/right positioning; draws text overlay and border; returns PDF.
- Logging & CORS in `application.properties`; Quarkus 3, Java 17, PDFBox 3.

Gaps: No manual drag UI; no coordinate inputs; no per‑page coordinate mapping; no dedicated audit of coordinates.

---

## UX / UI Changes (MVP)
- Add a PDF preview panel alongside the existing form. For MVP, use a single‑page preview of the currently selected page (embed or canvas). Overlay the signature preview image.
- Add a toggle button: "Switch to Manual Plot". When enabled, disable `signaturePosition` select.
- Implement drag behavior on the overlay; compute normalized coordinates `(x = left/pageWidth, y = bottom/pageHeight)` using the preview's dimensions and the overlay size.
- Add visual bounding box with a subtle shadow; turn border red when hitting edges; show coordinates tooltip on hover.
- Add page selector (simple prev/next) showing "Page N of M" if feasible; otherwise assume last page for MVP.

---

## API Additions (Backward Compatible)
Add optional multipart fields to `/pdf/sign`:
- `mode`: `auto | manual` (default `auto`)
- `page`: integer (0‑indexed; default: last page)
- `x`, `y`: normalized floats (0..1) relative to page width/height

Behavior:
- If `mode=manual` and `x`,`y` provided, compute absolute coordinates:
  - `signatureX = clamp(x * pageWidth, 0, pageWidth - signatureWidth)`
  - `signatureY = clamp(y * pageHeight, 0, pageHeight - signatureHeight)`
- If missing or `mode=auto`, keep existing left/right bottom placement with fixed Y.

Audit Log (to existing file logger):
- Log `userName`, timestamp, `uniqueCode`, `mode`, `page`, `{x,y}` normalized, `signatureWidth`, `signatureHeight` per page signed.

---

## Backend Acceptance Criteria
- Update `PdfSignResource` to accept `mode`, `page`, `x`, `y` as optional `@RestForm` fields.
- Update `PdfSignService.signPdf` to:
  - Parse `mode`, `page`, `x`, `y` safely; fall back to current behavior if invalid/missing.
  - For manual mode: calculate absolute coordinates based on page `MediaBox` and clamp within bounds before drawing.
  - Continue to render the text overlay and border as today.
  - Log audit entry with coordinates and page.

---

## Frontend Acceptance Criteria
- Manual toggle in UI; when on, compute and send `mode=manual`, `page`, `x`, `y`.
- Drag overlay clamps to viewer bounds; coordinates normalized by the current preview dimensions.
- On submit, include manual fields in `FormData` only when manual is active; otherwise maintain existing request.

---

## Out of Scope (MVP)
- Server‑side persistence of positions beyond logs
- Role‑based access control and multi‑signer workflows
- Advanced multi‑page canvas rendering and zoom controls

---

## Technical Notes
- Keep compatibility with current CRA setup and Quarkus endpoint at `http://localhost:8081`.
- Maintain current size presets; optional future: send normalized width/height to support arbitrary scaling.
- PDFBox coordinates: origin is bottom‑left; ensure `(x,y)` normalization matches this.

---

## Example Request (Manual Mode)

```
FormData:
  pdfFile: <file.pdf>
  signatureFile: <sig.png>
  userName: "Jane Doe"
  pageOption: "specific" (optional)
  specificPages: "5" (optional when page is sent)
  signatureSize: "medium"
  mode: "manual"
  page: "4"      // zero‑indexed
  x: "0.12"      // 12% from left
  y: "0.10"      // 10% from bottom
```

---

## Risks & Mitigations
- Coordinate mismatch due to preview scaling → Always derive normalized coords from actual rendered preview size; backend clamps.
- Multi‑page mapping complexities → MVP focuses on single active page; extend later with proper PDF rendering and page selection.
- Touch interactions → Add basic pointer events support; refine later.
