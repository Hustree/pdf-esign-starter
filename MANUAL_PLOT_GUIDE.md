# Manual Plot Feature - Quick Start Guide

## Overview
The Manual Plot feature allows users to drag and position signatures anywhere on a PDF document, with automatic bounds checking to ensure the signature stays within the document area.

## Features Implemented

### 1. **Auto Mode (Default)**
- Traditional preset-based placement
- Select page(s): Last, All, or Specific pages
- Choose position: Bottom Left or Bottom Right
- Select size: Small, Medium, or Large

### 2. **Manual Mode (New)**
- Visual PDF preview with draggable signature overlay
- Real-time position feedback with coordinate tooltip
- Automatic bounds enforcement (signature can't go outside document)
- Visual cues: dashed border when draggable, red border when hitting bounds
- Page navigation to place signature on any page
- Precise coordinate logging for audit/compliance

## How to Use

### Starting the Application

**Backend (Terminal 1):**
```bash
cd backend
./mvnw quarkus:dev
```
Backend will start at: `http://localhost:8081`

**Frontend (Terminal 2):**
```bash
cd frontend
npm start
```
Frontend will start at: `http://localhost:3000`

### Using Auto Mode

1. Enter your name
2. Upload signature image (PNG/JPG)
3. Upload PDF document
4. Select page option (last/all/specific)
5. Choose signature size (small/medium/large)
6. Choose position (left/right)
7. Click "Sign PDF"

### Using Manual Plot Mode

1. Enter your name
2. Upload signature image (PNG/JPG)
3. Upload PDF document
4. Click **"Switch to Manual Plot"** button (turns orange)
5. PDF preview appears on the right showing the first page
6. **Navigate pages** using Prev/Next buttons
7. **Drag the signature** to your desired position
   - Signature has dashed border when in manual mode
   - Position tooltip shows coordinates as you drag
   - Border turns red if you try to go out of bounds
   - Signature automatically clamps to document edges
8. Choose signature size (small/medium/large)
9. Click **"Sign PDF"**

## Technical Details

### Frontend Changes
- **New Components:**
  - PDF preview panel using `react-pdf`
  - Draggable signature overlay
  - Page navigation controls
  - Mode toggle button

- **Key Functions:**
  - Coordinate normalization (pixel → 0..1 range)
  - Bounds checking and clamping
  - Drag and drop interaction
  - Visual feedback system

### Backend Changes
- **New API Parameters:**
  - `mode`: "auto" | "manual"
  - `page`: 0-indexed page number (for manual mode)
  - `x`: normalized X coordinate (0..1)
  - `y`: normalized Y coordinate (0..1)

- **Coordinate Processing:**
  - Converts normalized coordinates to PDF absolute coordinates
  - Clamps to page bounds: `0 ≤ x ≤ (pageWidth - signatureWidth)`
  - Clamps to page bounds: `0 ≤ y ≤ (pageHeight - signatureHeight)`

- **Audit Logging:**
  ```
  AUDIT: Manual signature placement - User: John Doe, Page: 3,
  Normalized coordinates: (0.25, 0.15), Absolute coordinates: (150.0, 90.0),
  Size: medium, Code: abc123...
  ```

## Coordinate System

### Frontend (Screen Space)
- Origin: Top-left corner
- X: Left to right (0 → pageWidth in pixels)
- Y: Top to bottom (0 → pageHeight in pixels)

### Backend (PDF Space)
- Origin: Bottom-left corner (PDFBox standard)
- X: Left to right (0 → pageWidth in points)
- Y: Bottom to top (0 → pageHeight in points)

### Normalization
Both coordinates are normalized to 0..1 range:
- `normalizedX = pixelX / pageWidth`
- `normalizedY = pixelY / pageHeight`

Backend converts back:
- `absoluteX = normalizedX * pageWidth`
- `absoluteY = normalizedY * pageHeight`

## Styling Classes

### CSS Classes Added
- `.main-container` - Flex container for side-by-side layout
- `.pdf-preview-section` - Right panel containing PDF viewer
- `.pdf-container` - Wrapper for PDF document
- `.signature-overlay` - Draggable signature element
- `.signature-overlay.draggable` - Dashed border style
- `.signature-overlay.dragging` - Active drag state
- `.signature-overlay.out-of-bounds` - Red border warning
- `.position-tooltip` - Coordinate display
- `.mode-toggle-button` - Switch button
- `.mode-toggle-button.manual-active` - Orange active state
- `.page-nav-button` - Prev/Next page buttons

## Backward Compatibility

✅ All existing auto-placement features work exactly as before
✅ Manual mode is completely opt-in
✅ API is backward compatible (new parameters are optional)
✅ Default behavior unchanged when `mode` is not specified

## Testing Checklist

- [ ] Auto mode: Last page placement
- [ ] Auto mode: All pages placement
- [ ] Auto mode: Specific pages (e.g., "1,3,5")
- [ ] Auto mode: Left bottom position
- [ ] Auto mode: Right bottom position
- [ ] Manual mode: Drag signature on first page
- [ ] Manual mode: Navigate to different page and place
- [ ] Manual mode: Try to drag out of bounds (should be prevented)
- [ ] Manual mode: Small signature size
- [ ] Manual mode: Large signature size
- [ ] Check audit logs in backend console
- [ ] Verify signature appears at correct position in downloaded PDF

## Browser Compatibility

Tested on:
- Chrome/Edge (Chromium-based)
- Firefox
- Safari

Note: Drag and drop requires mouse events. Touch support can be added later.

## Known Limitations (MVP)

- Manual mode places signature on only ONE page (the current page)
- No server-side position storage beyond logs
- No role-based access control
- No multi-signer workflows
- No zoom controls on PDF preview

## Future Enhancements

- Touch/mobile drag support
- Zoom in/out on PDF preview
- Multi-page manual placement
- Preset position templates
- Signature rotation
- Position history/favorites

## Troubleshooting

**PDF doesn't load:**
- Check browser console for errors
- Verify PDF is valid and not corrupted
- Try a smaller PDF file

**Signature doesn't drag:**
- Make sure you clicked "Switch to Manual Plot"
- Ensure both signature and PDF are uploaded
- Check that you're clicking on the signature overlay (dashed border)

**Signature position is off in final PDF:**
- This may be due to coordinate system differences
- Check backend logs for actual coordinates used
- Verify page dimensions match between preview and PDF

**Build errors:**
- Run `npm install` in frontend directory
- Run `./mvnw clean install` in backend directory
- Check Node.js version (requires 14+)
- Check Java version (requires 17+)

## Support

For issues or questions, check:
- Frontend errors: Browser console (F12)
- Backend errors: Terminal running `quarkus:dev`
- Build errors: npm/Maven output

---

**Implementation Date:** 2025-09-30
**Version:** 1.0.0 (MVP)
**Author:** Joshua Bascos