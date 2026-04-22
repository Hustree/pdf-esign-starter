# PDF E‑Signature – PRD
**Product:** PDF E‑Signature POC (React + Quarkus)
**Feature Type:** Document Handling / E‑Signature Placement
**Author:** Joshua Bascos
**Date:** 2025-09-29

---

## PRD Prompt

HELP ME MAKE A PRD FOR AN MVP FEATURE I’M LOOKING TO VIBE CODE FOR **PDF E‑SIGNATURE POC**.

I’M LOOKING TO ENHANCE THE **E‑SIGNATURE MODULE** BY ADDING A **MANUAL PLOT FEATURE** WHERE USERS CAN “TAKE OVER” AND **DRAG THE SIGNATURE** ON THE DOCUMENT CANVAS.

THE GOAL: ENSURE THE SIGNATURE ALWAYS STAYS **WITHIN DOCUMENT BOUNDS**, BUT GIVE USERS CONTROL TO MANUALLY POSITION IT.

WE SHOULD THINK THROUGH:
1. HOW TO ENFORCE SIGNATURE PLACEMENT WITHIN DOCUMENT BORDERS.
2. HOW TO ALLOW “AUTO” POSITION VS “MANUAL” DRAG TOGGLE.
3. HOW TO HANDLE MULTI‑PAGE DOCUMENTS (PAGE SCROLL, SNAP TO PAGE).
4. HOW TO PROVIDE VISUAL CUES (BOUNDING BOX, DRAG HANDLES).
5. HOW TO AUDIT & LOG FINAL SIGNATURE POSITION (compliance + traceability).

AND THEN PUT TEXT: **“EXAMPLE PRD LINKED IN DESCRIPTION.”**

---

## Current System (Grounded in Repo)

- **Frontend (React CRA):** `frontend/src/App.js` uploads `signatureFile` (PNG/JPG), `pdfFile` (PDF), `userName`, and placement preferences: `pageOption` (last|all|specific), `specificPages`, `signatureSize` (small|medium|large), `signaturePosition` (left|right). Calls `POST http://localhost:8081/pdf/sign` and downloads returned PDF.
- **Backend (Quarkus 3 + PDFBox 3):** `PdfSignResource` exposes `/pdf/sign` (multipart). `PdfSignService` opens the PDF, computes pages to sign (all/last/specific), determines signature size, and positions it bottom‑left or bottom‑right with a fixed `y=80`. It renders a text overlay (Name, Date, Code) as an image and draws a border.
- **Limits today:** No manual drag, only left/right preset on a fixed Y. No persistence of coordinates, no per‑page coordinate input, and no explicit audit log of coordinates.

---

## Functional Requirements Table

| Requirement ID | Description | User Story | Expected Behavior/Outcome |
|---|---|---|---|
| FR001 | Signature Bounds Enforcement | As a user, I want the signature not to go beyond the document area so it always stays valid. | Drag is clamped to the visible PDF page area; drop outside is prevented. |
| FR002 | Manual Plot / Drag Mode | As a user, I want to drag and drop the signature so I can place it exactly where I want. | User can toggle to manual mode, drag within bounds, release to set position. |
| FR003 | Auto vs Manual Toggle | As a user, I want both auto‑placement and manual placement. | Default auto (left/right footer); user can switch to manual plot. |
| FR004 | Multi‑Page Support | As a user, I want to place a signature on any page. | Drag target is the currently visible page; position is stored with page index. |
| FR005 | Visual Guides | As a user, I want a bounding box/outline while dragging. | Signature box shows border + ghost outline; turns red at bounds. |
| FR006 | Position Persistence | As a user, I want my manually plotted signature saved. | Position saved per document with `page`, `x`, `y`, and `mode`. |
| FR007 | Audit & Logging | As a compliance officer, I want final coordinates recorded. | Logs include user, timestamp, page, normalized coordinates, and mode. |
| FR008 | RBAC & Access Control (future) | As a developer, I want only authorized users to drag. | Limit drag to `signer`/`admin` roles (out of scope for MVP POC). |
| FR009 | Branding Match | As a stakeholder, I want UI consistent with current tool. | Match current styles in CRA app; cursor states for drag. |

---

## Data & Detection Notes

- Extend request schema to optionally carry manual coordinates when `mode = manual`:
  - `signature.mode`: `auto | manual`
  - `signature.page`: integer (0‑indexed page)
  - `signature.x`, `signature.y`: floats normalized 0..1 relative to page width/height
  - `signature.width`, `signature.height`: optional normalized size, or derive from `signatureSize`
- Backend maps normalized coordinates to PDF units per page box. Clamp to page bounds before drawing.
- If `mode = auto`, keep current behavior using `signaturePosition` and fixed Y.

---

## UX / UI

- **Placement:** Inside the existing upload UI, add a PDF preview panel that displays the selected PDF page and a draggable signature thumbnail.
- **Mode Toggle:** Button: “Switch to Manual Plot”. When active, preset controls are disabled.
- **Drag Interaction:** Cursor changes to move; the signature becomes semi‑transparent while dragging; drop clamps to page.
- **Multi‑Page:** Pager or scroll with page indicator; manual placement applies to the active page. Coordinates saved with page index.
- **Feedback:** If drag hits edge, show red outline and prevent overflow.

---

## Technical Requirements (Repo‑specific)

- **Repo:** `pdf-esig-poc`
- **Backend:** Quarkus 3.5, Java 17, PDFBox 3.0
- **Frontend:** React (CRA), fetch to `http://localhost:8081/pdf/sign`
- **Package Manager:** npm (CRA defaults). Note: No `bun` usage in this repo.

**API Changes (MVP):**
- Add optional multipart text fields: `mode`, `page`, `x`, `y` (normalized).
- Backend: in `PdfSignService`, when `mode=manual` and coordinates present, compute `signatureX = x * pageWidth`, `signatureY = y * pageHeight`, clamp within `[0, pageWidth - signatureWidth]` and `[0, pageHeight - signatureHeight]`.
- Log coordinates and page for audit: user, timestamp, code, page, (x,y), mode.

**Frontend Changes (MVP):**
- Add PDF preview (e.g., `<embed>` for MVP or a canvas with a single page image). Overlay the signature preview image; implement drag and compute normalized coordinates.
- On sign, if manual mode is active, append `mode=manual`, `page`, `x`, `y` to `FormData`.
- Fallback to current auto mode when manual is off.

**Non‑Goals (MVP):**
- Storing positions server‑side beyond logs
- RBAC/permissions
- Multi‑signers and countersign flows

---
