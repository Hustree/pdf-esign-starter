# PDF E-Signature POC - Presentation Guide for Junior Developers

**Version 2: Complete Manual Plot Feature**
**Target Audience:** Junior developers with no Java/Quarkus knowledge
**Purpose:** Step-by-step guide to present and explain the POC codebase

---

## 📋 Table of Contents
1. [Project Overview](#1-project-overview)
2. [Demo Flow](#2-demo-flow)
3. [Architecture Overview](#3-architecture-overview)
4. [Frontend Deep Dive](#4-frontend-deep-dive)
5. [Backend Deep Dive](#5-backend-deep-dive)
6. [Libraries & Technologies](#6-libraries--technologies)
7. [Code Walkthrough Script](#7-code-walkthrough-script)
8. [Q&A Preparation](#8-qa-preparation)

---

## 1. Project Overview

### What Does This App Do?

**Simple Version:**
- Upload a PDF document
- Upload your signature (PNG/JPG)
- Choose where to place the signature (auto or manual)
- Download the signed PDF

**Key Features:**
1. **Auto Mode** - Signature placed at preset positions (bottom-left or bottom-right)
2. **Manual Mode** - Drag and drop signature anywhere on the PDF
3. **Multi-page support** - Sign last page, all pages, or specific pages
4. **Bounds checking** - Signature can't go outside document boundaries
5. **Audit logging** - Track who signed, when, and where

### Why Did We Build This?

Real-world scenario: Documents need digital signatures, and users want control over signature placement. This POC demonstrates:
- File upload handling
- PDF manipulation
- Interactive drag-and-drop UI
- Client-server communication
- Coordinate system transformations

---

## 2. Demo Flow

### Presentation Order (10-15 minutes)

**Step 1: Show the Running App (2 min)**
```bash
# Terminal 1
cd backend && ./mvnw quarkus:dev

# Terminal 2
cd frontend && npm start
```

**Step 2: Demo Auto Mode (2 min)**
1. Open `http://localhost:3000`
2. Enter name: "John Doe"
3. Upload signature: `esig.png`
4. Upload PDF: `document.pdf`
5. Keep "Auto Placement" mode
6. Select: Last page, Medium size, Bottom Right
7. Click "Sign PDF"
8. Open downloaded file → Show signature at bottom-right

**Step 3: Demo Manual Mode (3 min)**
1. Refresh page
2. Upload files again
3. Click "Switch to Manual Plot" (button turns orange)
4. Show PDF preview appearing on right
5. **Drag the signature** to different positions
6. Show coordinate tooltip
7. Try to drag outside → Show red border (bounds enforcement)
8. Navigate to page 2 using "Next" button
9. Drag signature to new position on page 2
10. Click "Sign PDF"
11. Open downloaded file → Show signature at exact dragged position

**Step 4: Transition to Code (3 min)**
- "Now let's see how this actually works behind the scenes"
- Show folder structure
- Explain client-server separation

---

## 3. Architecture Overview

### The Big Picture (Draw on Whiteboard/Screen)

```
┌─────────────┐                           ┌──────────────┐
│   Browser   │                           │    Server    │
│  (React)    │                           │  (Quarkus)   │
│             │                           │              │
│  - Upload   │──── HTTP POST ───────────>│  - Receive   │
│    files    │     multipart/form-data   │    files     │
│  - Preview  │                           │  - Edit PDF  │
│    PDF      │                           │    (PDFBox)  │
│  - Drag     │<──── HTTP Response ───────│  - Return    │
│    signature│     application/pdf       │    signed    │
│             │                           │    PDF       │
└─────────────┘                           └──────────────┘
```

### Tech Stack Comparison (Relatable Terms)

| Component | Technology | Like... |
|-----------|-----------|---------|
| Frontend | React | Building with LEGO blocks - reusable UI pieces |
| Backend | Quarkus | Express.js but for Java - handles HTTP requests |
| PDF Library | PDFBox | Microsoft Word automation - edit documents programmatically |
| Build Tool | Maven | npm but for Java - manages dependencies |
| Communication | REST API | Waiter taking your order to kitchen, bringing food back |

---

## 4. Frontend Deep Dive

### File Structure
```
frontend/
├── src/
│   ├── App.js         ← Main component (ALL the UI logic)
│   ├── App.css        ← Styling (layout, colors, animations)
│   └── index.js       ← Entry point (renders App)
├── public/
│   └── index.html     ← HTML shell
└── package.json       ← Dependencies list
```

### Key Concepts to Explain

#### A. React State (The App's Memory)

**Analogy:** Like variables that remember things, and when they change, the screen updates

```javascript
// State for files
const [signatureFile, setSignatureFile] = useState(null);
const [pdfFile, setPdfFile] = useState(null);
const [userName, setUserName] = useState('');

// State for manual plot
const [placementMode, setPlacementMode] = useState('auto');
const [signaturePos, setSignaturePos] = useState({ x: 50, y: 80 });
const [isDragging, setIsDragging] = useState(false);
```

**Explain:**
- `useState` is like creating a variable that React watches
- When you call `setSignatureFile(file)`, React updates the screen
- State = "what the app remembers right now"

#### B. File Upload Handling

```javascript
const handleSignatureUpload = (event) => {
  const file = event.target.files[0];
  if (file && (file.type === 'image/png' || file.type === 'image/jpeg')) {
    setSignatureFile(file);

    // Show preview
    const reader = new FileReader();
    reader.onload = (e) => setSignaturePreview(e.target.result);
    reader.readAsDataURL(file);
  } else {
    alert('Please select a PNG or JPEG file');
  }
};
```

**Explain:**
- `event.target.files[0]` - Get the file user selected
- `file.type` - Check if it's PNG or JPG
- `FileReader` - Convert file to base64 string for preview
- `readAsDataURL` - Read file and trigger `onload`

#### C. The PDF Preview (react-pdf library)

```javascript
import { Document, Page, pdfjs } from 'react-pdf';

// Configure worker (processes PDF in background)
pdfjs.GlobalWorkerOptions.workerSrc =
  `//unpkg.com/pdfjs-dist@${pdfjs.version}/build/pdf.worker.min.mjs`;

// Usage
<Document file={pdfFile} onLoadSuccess={onDocumentLoadSuccess}>
  <Page
    pageNumber={currentPage}
    onLoadSuccess={onPageLoadSuccess}
    width={600}
  />
</Document>
```

**Explain:**
- `react-pdf` - A library that renders PDF in browser
- `Document` - Container for the PDF
- `Page` - Renders one page at a time
- `width={600}` - Scale PDF to 600 pixels wide
- Worker - Does heavy PDF processing in background so UI stays smooth

#### D. Drag and Drop Logic (The Magic!)

**Part 1: Mouse Down (Start Dragging)**
```javascript
const handleMouseDown = (e) => {
  if (placementMode !== 'manual') return;

  setIsDragging(true);

  // Remember where we clicked on the signature
  const container = pdfContainerRef.current;
  const containerRect = container.getBoundingClientRect();

  const currentX = signaturePos.x;
  const currentY = pdfDimensions.height - signaturePos.y - height;

  setDragOffset({
    x: e.clientX - containerRect.left - currentX,
    y: e.clientY - containerRect.top - currentY
  });
};
```

**Explain using hand gestures:**
1. Imagine picking up a piece of paper from your desk
2. Your fingers are at the mouse position (`e.clientX`, `e.clientY`)
3. The paper corner is at signature position
4. `dragOffset` = distance from your fingers to paper corner
5. As you move your hand, we keep the paper at the same offset

**Part 2: Mouse Move (While Dragging)**
```javascript
const handleMouseMove = (e) => {
  if (!isDragging) return;

  const container = pdfContainerRef.current;
  const containerRect = container.getBoundingClientRect();

  // Where is mouse now?
  const mouseX = e.clientX - containerRect.left;
  const mouseY = e.clientY - containerRect.top;

  // Calculate signature position
  let newX = mouseX - dragOffset.x;
  let newY = mouseY - dragOffset.y;

  // Don't let it go outside PDF
  newX = Math.max(0, Math.min(newX, pdfWidth - signatureWidth));
  newY = Math.max(0, Math.min(newY, pdfHeight - signatureHeight));

  setSignaturePos({ x: newX, y: pdfHeight - newY - signatureHeight });
};
```

**Explain with diagram:**
```
PDF Container
┌───────────────────────────┐
│                           │
│    Mouse (e.clientX, Y)   │
│         ↓                 │
│    ┌────────┐             │
│    │ [Sig]  │ ← Signature │
│    └────────┘             │
│         ↑                 │
│    Offset subtracted      │
│                           │
└───────────────────────────┘
```

**Bounds Checking:**
```javascript
// Prevent going left of 0
newX = Math.max(0, newX);

// Prevent going right of edge
newX = Math.min(newX, pdfWidth - signatureWidth);
```

Draw a box and show:
- If `newX < 0` → clamp to 0
- If `newX > (pdfWidth - width)` → clamp to edge

#### E. Coordinate System (IMPORTANT!)

**Two coordinate systems to explain:**

**Screen Coordinates (What You See):**
```
(0,0) ─────────────> X
  │
  │      ┌──────┐
  │      │ PDF  │
  ↓      └──────┘
  Y
```
- Top-left is (0, 0)
- X goes right, Y goes down

**PDF Coordinates (What Backend Uses):**
```
  Y
  ↑      ┌──────┐
  │      │ PDF  │
  │      └──────┘
(0,0) ─────────────> X
```
- Bottom-left is (0, 0)
- X goes right, Y goes UP

**Conversion:**
```javascript
// Screen to PDF
const pdfY = pdfHeight - screenY - signatureHeight;

// PDF to Screen
const screenY = pdfHeight - pdfY - signatureHeight;
```

**Visual Example:**
```
Screen Y = 100      PDF Height = 800
Screen Y = 100      Signature Height = 80

PDF Y = 800 - 100 - 80 = 620

Why? Because in PDF, Y goes up!
If something is 100 pixels from top,
it's 620 points from bottom.
```

#### F. Sending Data to Backend

```javascript
const formData = new FormData();
formData.append('signatureFile', signatureFile);
formData.append('pdfFile', pdfFile);
formData.append('userName', userName);

// Manual mode coordinates
if (placementMode === 'manual') {
  formData.append('mode', 'manual');
  formData.append('page', String(currentPage - 1)); // 0-indexed

  // Normalize: convert pixels to 0-1 range
  const normalizedX = signaturePos.x / pdfDimensions.width;
  const normalizedY = signaturePos.y / pdfDimensions.height;

  formData.append('x', String(normalizedX));
  formData.append('y', String(normalizedY));
}

const response = await fetch('http://localhost:8081/pdf/sign', {
  method: 'POST',
  body: formData,
});
```

**Explain Normalization:**
```
Why normalize? PDFs have different sizes!

Example:
- My PDF: 600 points wide
- Your PDF: 1200 points wide

If I say "put signature at 300", that's:
- Center on my PDF
- Left side on your PDF

Instead, say "put at 0.5 (50%)", that's:
- Center on both PDFs!

Formula: normalized = current / total
- 300 / 600 = 0.5
- 600 / 1200 = 0.5
```

---

## 5. Backend Deep Dive

### File Structure
```
backend/
├── src/main/java/com/example/
│   ├── PdfSignResource.java    ← HTTP endpoint (receives requests)
│   ├── PdfSignService.java     ← PDF logic (edits the PDF)
│   └── SignRequest.java        ← Data model (not used in latest)
├── src/main/resources/
│   └── application.properties  ← Settings (port, CORS)
└── pom.xml                     ← Dependencies (like package.json)
```

### Key Concepts to Explain

#### A. What is Quarkus?

**Analogy:** Express.js for Java

**Simple explanation:**
- Framework for building web APIs in Java
- Fast startup, low memory
- Hot reload (like nodemon)
- Makes Java feel modern

**Key features we use:**
1. REST endpoints with annotations
2. Dependency injection (auto-wiring)
3. Dev mode with live reload

#### B. The Endpoint (PdfSignResource.java)

```java
@Path("/pdf")
public class PdfSignResource {

    @POST
    @Path("/sign")
    @Produces("application/pdf")
    public Response signPdf(
        @RestForm("pdfFile") FileUpload pdfFile,
        @RestForm("signatureFile") FileUpload signatureFile,
        @RestForm("userName") String userName,
        @RestForm("mode") String mode,
        @RestForm("page") String manualPage,
        @RestForm("x") String manualX,
        @RestForm("y") String manualY) {

        // Call service to process PDF
        byte[] signedPdf = pdfSignService.signPdf(...);

        // Return PDF
        return Response.ok(signedPdf)
            .header("Content-Disposition", "attachment; filename=\"signed.pdf\"")
            .build();
    }
}
```

**Explain each annotation:**

| Annotation | Meaning | Express Equivalent |
|-----------|---------|-------------------|
| `@Path("/pdf")` | Base URL path | `app.use('/pdf', ...)` |
| `@POST` | HTTP POST method | `app.post(...)` |
| `@Path("/sign")` | Sub-path | `router.post('/sign', ...)` |
| `@Produces("application/pdf")` | Response type | `res.type('application/pdf')` |
| `@RestForm("...")` | Read form field | `req.body.pdfFile` |

**Full URL:** `POST http://localhost:8081/pdf/sign`

#### C. The Service (PdfSignService.java)

**Part 1: Reading Files**
```java
byte[] pdfBytes = Files.readAllBytes(pdfFile.uploadedFile());
byte[] signatureBytes = Files.readAllBytes(signatureFile.uploadedFile());
```

**Explain:**
- `FileUpload` is Quarkus's file object
- `.uploadedFile()` gives you the temporary file path
- `Files.readAllBytes()` reads entire file into memory as bytes

**Part 2: Loading PDF with PDFBox**
```java
try (PDDocument document = Loader.loadPDF(pdfBytes)) {
    // Work with PDF
    int totalPages = document.getNumberOfPages();
    PDPage page = document.getPage(0); // First page
}
```

**Explain:**
- `PDFBox` = Java library for PDF manipulation
- Like a PDF editor in code
- `PDDocument` = represents entire PDF file
- `PDPage` = one page in the PDF
- `try(...)` = auto-close when done (like `with` in Python)

**Part 3: Coordinate Calculation**
```java
if (isManualMode && normalizedX != null && normalizedY != null) {
    // Convert normalized (0-1) to absolute coordinates
    float signatureX = normalizedX * pageWidth;
    float signatureY = normalizedY * pageHeight;

    // Clamp to bounds (stay inside page)
    signatureX = Math.max(0, Math.min(signatureX, pageWidth - signatureWidth));
    signatureY = Math.max(0, Math.min(signatureY, pageHeight - signatureHeight));

    LOG.info("Manual placement at: " + signatureX + ", " + signatureY);
}
```

**Explain with example:**
```
Frontend sends: x=0.5, y=0.2
Page size: 600 points wide, 800 points tall

Calculate:
  signatureX = 0.5 × 600 = 300
  signatureY = 0.2 × 800 = 160

Clamp check:
  If signatureWidth = 200:
    Max X = 600 - 200 = 400
    300 < 400 ✓ OK

  If calculated X = 500:
    500 > 400 ✗ TOO FAR
    Clamp to 400
```

**Part 4: Drawing on PDF**
```java
// Load signature image
PDImageXObject signatureImage = PDImageXObject.createFromByteArray(
    document, signatureBytes, "signature");

// Open content stream to draw on page
try (PDPageContentStream contentStream = new PDPageContentStream(
        document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {

    // Draw the image
    contentStream.drawImage(signatureImage, x, y, width, height);

    // Draw text (name, date, code)
    // ... text rendering code ...

    // Draw border
    contentStream.addRect(x - 5, y - 5, width + 10, height + 10);
    contentStream.stroke();
}

// Save to byte array
ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
document.save(outputStream);
return outputStream.toByteArray();
```

**Explain:**
- `PDImageXObject` = image that can be drawn on PDF
- `PDPageContentStream` = like a drawing canvas
- `AppendMode.APPEND` = add on top of existing content
- `drawImage(image, x, y, width, height)` = place image at position
- `save(outputStream)` = convert PDF to bytes for response

**Drawing Analogy:**
```
Imagine PDF page is a piece of paper

1. Open canvas (PDPageContentStream)
2. Pick up stamp (PDImageXObject)
3. Place stamp at coordinates (drawImage)
4. Draw border with pen (addRect, stroke)
5. Close canvas
6. Save paper
```

#### D. Audit Logging

```java
LOG.info("AUDIT: Manual signature placement - " +
         "User: " + userName +
         ", Page: " + (pageIndex + 1) +
         ", Normalized coordinates: (" + normalizedX + ", " + normalizedY + ")" +
         ", Absolute coordinates: (" + signatureX + ", " + signatureY + ")" +
         ", Size: " + signatureSize +
         ", Code: " + uniqueCode);
```

**Explain:**
- Every signature placement is logged
- Includes who, when, where, and unique code
- For compliance and debugging
- Logs appear in terminal during `quarkus:dev`

---

## 6. Libraries & Technologies

### Quick Reference Table

| Library | Purpose | Why We Chose It | Similar To |
|---------|---------|-----------------|-----------|
| **React** | UI Framework | Component-based, popular, easy to learn | Vue.js, Angular |
| **react-pdf** | PDF Viewer | Render PDF in browser, good docs | pdf.js wrapper |
| **pdfjs-dist** | PDF Engine | Industry standard, Mozilla project | - |
| **Quarkus** | Backend Framework | Fast, modern Java, great dev experience | Spring Boot, Express.js |
| **PDFBox** | PDF Manipulation | Apache project, mature, well-documented | PyPDF2, pdf-lib |
| **RESTEasy** | REST Framework | Built into Quarkus, annotations-based | Express routes |
| **Maven** | Build Tool | Java standard, manages dependencies | npm, yarn |

### Installation Commands

**Frontend:**
```bash
cd frontend
npm install          # Install all dependencies from package.json
npm install react-pdf pdfjs-dist  # Add PDF libraries
```

**Backend:**
```bash
cd backend
./mvnw quarkus:dev   # Maven downloads dependencies automatically
```

### Important Dependencies (package.json & pom.xml)

**Frontend (package.json):**
```json
{
  "dependencies": {
    "react": "^19.1.1",           // UI framework
    "react-dom": "^19.1.1",       // React rendering
    "react-pdf": "^10.1.0",       // PDF viewer component
    "pdfjs-dist": "^5.4.149"      // PDF.js library
  }
}
```

**Backend (pom.xml):**
```xml
<dependencies>
  <!-- Quarkus REST -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-rest</artifactId>
  </dependency>

  <!-- Multipart form data -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-rest-multipart</artifactId>
  </dependency>

  <!-- PDF manipulation -->
  <dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>3.0.0</version>
  </dependency>
</dependencies>
```

---

## 7. Code Walkthrough Script

### Script for Live Demo (15-20 minutes)

**Opening (1 min):**
"Today I'll show you how we built a PDF signature tool. We'll see how files go from browser to server, how we manipulate PDFs, and how drag-and-drop works."

---

**Part 1: Show Running App (3 min)**

*Start both servers*
```bash
# Terminal 1
cd backend
./mvnw quarkus:dev
# Wait for "Quarkus started"

# Terminal 2
cd frontend
npm start
# Browser opens automatically
```

*Demo auto mode:*
1. "First, let's use the simple mode"
2. Upload signature and PDF
3. Select options
4. Download and open result
5. "Signature placed automatically at bottom-right"

*Demo manual mode:*
1. "Now the cool part - manual placement"
2. Click toggle → preview appears
3. "Notice the dashed border - that means draggable"
4. Drag signature around
5. "Watch the coordinates update"
6. Try to drag outside → "See the red warning?"
7. Navigate pages
8. Download and show result

---

**Part 2: Frontend Code (8 min)**

*Open `frontend/src/App.js`*

**State variables (2 min):**
```javascript
// Lines 5-15
const [signatureFile, setSignatureFile] = useState(null);
const [pdfFile, setPdfFile] = useState(null);
```

"These are like variables that React watches. When they change, the UI updates automatically."

**File upload (2 min):**
```javascript
// Lines 51-61
const handleSignatureUpload = (event) => {
  const file = event.target.files[0];
  ...
}
```

"When you select a file, this function:
1. Gets the file from the input
2. Checks if it's PNG or JPG
3. Reads it for preview
4. Saves to state"

**Drag logic (4 min):**
```javascript
// Lines 111-168
const handleMouseDown = (e) => { ... }
const handleMouseMove = (e) => { ... }
```

Draw diagram while explaining:
```
Mouse Down → Remember offset
    ↓
Mouse Move → Calculate new position
    ↓
Clamp to bounds → Update state
    ↓
React re-renders → Signature moves
```

"The tricky part is coordinate conversion:
- Browser uses top-left origin
- PDF uses bottom-left origin
- We convert back and forth"

Show the math:
```javascript
const pdfY = pdfHeight - screenY - signatureHeight;
```

**Sending to backend (1 min):**
```javascript
// Lines 182-205
const formData = new FormData();
formData.append('signatureFile', signatureFile);
```

"FormData is like a form submission. We attach files and text fields, then POST to the server."

---

**Part 3: Backend Code (8 min)**

*Open `backend/src/main/java/com/example/PdfSignResource.java`*

**The endpoint (2 min):**
```java
// Lines 23-37
@POST
@Path("/sign")
public Response signPdf(...) {
```

"This is like an Express route:
- `@POST` = handle POST requests
- `@Path("/sign")` = at /pdf/sign
- `@RestForm` = read form fields"

Point out full URL: `http://localhost:8081/pdf/sign`

*Open `PdfSignService.java`*

**Reading files (1 min):**
```java
// Lines 52-56
byte[] pdfBytes = Files.readAllBytes(pdfFile.uploadedFile());
byte[] signatureBytes = Files.readAllBytes(signatureFile.uploadedFile());
```

"Convert uploaded files to byte arrays - raw binary data."

**Loading PDF (2 min):**
```java
// Lines 61-65
try (PDDocument document = Loader.loadPDF(pdfBytes)) {
    int totalPages = document.getNumberOfPages();
```

"PDFBox is like Microsoft Word automation, but for PDFs. We can:
- Read pages
- Add images
- Draw shapes
- Save changes"

**Coordinate calculation (2 min):**
```java
// Lines 173-191
if (isManualMode && normalizedX != null && normalizedY != null) {
    signatureX = normalizedX * pageWidth;
    signatureY = normalizedY * pageHeight;
```

Walk through example:
```
Frontend sends: x=0.5 (50%)
Page width: 600 points
Calculate: 0.5 × 600 = 300 points
```

**Drawing (1 min):**
```java
// Lines 204-205
contentStream.drawImage(signatureImage, signatureX, signatureY,
                        signatureWidth, signatureHeight);
```

"Like using a stamp on paper:
1. Load image
2. Place at coordinates
3. Save PDF"

---

**Part 4: How It All Connects (2 min)**

Draw flow diagram:
```
Browser                          Server
  │                               │
  │ 1. Upload files               │
  ├──────────────────────────────>│
  │    POST /pdf/sign             │
  │                               │
  │                          2. Read files
  │                          3. Load PDF
  │                          4. Calculate position
  │                          5. Draw signature
  │                          6. Save PDF
  │                               │
  │ 7. Download result            │
  │<──────────────────────────────┤
  │    application/pdf            │
  │                               │
```

"The magic happens when frontend coordinates (pixels) become PDF coordinates (points)."

---

**Closing (1 min):**

"Key takeaways:
1. React handles UI and drag interactions
2. Coordinates need conversion between screen and PDF space
3. PDFBox manipulates PDF files on server
4. FormData sends files over HTTP
5. Normalization makes coordinates work on any PDF size

Questions?"

---

## 8. Q&A Preparation

### Expected Questions & Answers

**Q: Why do we need two coordinate systems?**
A: Browser measures from top-left (like reading a book). PDF measures from bottom-left (math convention, Y goes up). We need to convert between them so drag position matches final PDF placement.

**Q: What if PDF is huge? Won't it be slow?**
A: Good question! Currently, we load entire PDF into memory. For production:
- Add file size limits (e.g., max 10MB)
- Use streaming for large files
- Process in background with progress indicator

**Q: Can multiple people sign the same PDF?**
A: Not yet! This is a single-signer POC. For multi-signer:
- Store PDFs on server
- Track signing order
- Add authentication
- Merge signatures at end

**Q: What about security? Can someone upload malicious files?**
A: Great question! Currently minimal validation. For production:
- Verify file signatures (magic bytes)
- Scan for malware
- Limit file types strictly
- Run PDF processing in sandbox

**Q: Why Java for backend? Why not Node.js?**
A: Java ecosystem has mature PDF libraries (PDFBox, iText). Also:
- Strong typing (fewer runtime errors)
- Good for enterprise environments
- Quarkus makes it modern and fast

**Q: What's the difference between PDFBox and iText?**
A:
- **PDFBox**: Free, Apache licensed, good for basic PDF editing
- **iText**: Commercial (paid), more features, better for complex documents
- We chose PDFBox because it's free and sufficient for POC

**Q: How do you handle different PDF page sizes?**
A: Normalization! By converting to 0-1 range:
- Small PDF (A5): x=0.5 → center
- Large PDF (A3): x=0.5 → still center
Same percentage works across all sizes.

**Q: Can we sign encrypted/password-protected PDFs?**
A: Not currently. Need to add:
- Password input field
- Decrypt PDF first
- Process it
- Re-encrypt with same password

**Q: What happens if backend is down?**
A: Browser shows error. Should add:
- Retry logic (3 attempts)
- Better error messages
- Offline detection
- Server health check endpoint

**Q: How big can the signature image be?**
A: No limit currently! Should add:
- Max file size (e.g., 2MB)
- Image dimension check
- Compression if too large

**Q: Why react-pdf instead of showing PDF in iframe?**
A:
- `<iframe>`: Simple but no overlay control
- **react-pdf**: Full control, can place elements on top, better for drag-and-drop

**Q: What's the unique code for?**
A: Audit trail! Each signature gets UUID:
- Track in logs
- Verify authenticity later
- Prevent forgery
- Compliance (who signed when)

**Q: Can we undo a signature?**
A: Not currently - PDFs are edited destructively. To add:
- Keep original PDF on server
- Store edit history
- Allow revert to previous version

**Q: How do you test this?**
A: Good practices:
- **Unit tests**: Test coordinate conversion logic
- **Integration tests**: Test file upload/download flow
- **E2E tests**: Automated browser testing
- **Manual testing**: Try edge cases (huge PDFs, tiny signatures)

**Q: What's FormData vs JSON?**
A:
- **JSON**: Text data only, `{"name": "John"}`
- **FormData**: Files + text, like HTML form submission
- Can't send files as JSON (need multipart)

**Q: Why normalize coordinates instead of sending pixels?**
A: PDF might be scaled differently:
- Frontend renders at 600px wide
- Original PDF might be 792 points wide (A4)
- 300 pixels ≠ 300 points!
- But 50% = 50% on any size

**Q: What's the data flow for manual mode?**
A:
```
1. User drags → pixels (200, 150)
2. Normalize → (0.33, 0.19)
3. Send to backend → "x=0.33&y=0.19"
4. Backend scales → 0.33 × 600 = 198 points
5. Draw at 198 points
```

---

## 9. Additional Resources

### Learn More

**React:**
- [Official React Docs](https://react.dev)
- [React Hooks Guide](https://react.dev/reference/react)

**Quarkus:**
- [Quarkus Getting Started](https://quarkus.io/get-started/)
- [Quarkus Guides](https://quarkus.io/guides/)

**PDFBox:**
- [Apache PDFBox Documentation](https://pdfbox.apache.org/)
- [PDFBox Examples](https://github.com/apache/pdfbox/tree/trunk/examples)

**PDF.js (react-pdf uses this):**
- [PDF.js Documentation](https://mozilla.github.io/pdf.js/)

### Debugging Tips

**Frontend:**
```bash
# See console logs
Browser DevTools → Console

# See React state
Install React DevTools extension

# See network requests
DevTools → Network tab
```

**Backend:**
```bash
# See logs in terminal running quarkus:dev
# Add more logging:
LOG.info("Debug: " + variableName);

# Check if endpoint is reachable
curl http://localhost:8081/pdf/sign
```

### Common Issues

| Problem | Solution |
|---------|----------|
| CORS error | Check `application.properties` has correct origin |
| 404 on POST | Verify backend is running, check port |
| PDF not loading | Check browser console, verify file is valid PDF |
| Drag not working | Ensure manual mode is active (orange button) |
| Signature in wrong place | Check coordinate conversion logic |

---

## 10. Presentation Tips

### Before You Start
- [ ] Test demo on clean browser (no cache)
- [ ] Have sample files ready (esig.png, document.pdf)
- [ ] Open all files in tabs beforehand
- [ ] Prepare whiteboard/screen sharing
- [ ] Have diagram ready

### During Presentation
- **Speak slowly** - complex concepts need time
- **Use analogies** - relate to things they know
- **Draw diagrams** - visual helps understanding
- **Show, don't tell** - demo first, then explain code
- **Encourage questions** - pause frequently
- **Avoid jargon** - or define it when you use it

### After Presentation
- Share this document
- Share GitHub repo link
- Provide task for practice: "Add rotate signature feature"
- Schedule follow-up Q&A session

---

**Good luck with your presentation! 🚀**

*Last updated: 2025-09-30*
*Version: 2.0 (Manual Plot Edition)*