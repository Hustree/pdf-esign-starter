import React, { useState, useRef, useEffect } from 'react';
import { Document, Page, pdfjs } from 'react-pdf';
import './App.css';

// Configure PDF.js worker
pdfjs.GlobalWorkerOptions.workerSrc = `//unpkg.com/pdfjs-dist@${pdfjs.version}/build/pdf.worker.min.mjs`;

function App() {
  const [signatureFile, setSignatureFile] = useState(null);
  const [pdfFile, setPdfFile] = useState(null);
  const [userName, setUserName] = useState('');
  const [isProcessing, setIsProcessing] = useState(false);
  const [signaturePreview, setSignaturePreview] = useState(null);

  // Customization options
  const [pageOption, setPageOption] = useState('last');
  const [specificPages, setSpecificPages] = useState('');
  const [signatureSize, setSignatureSize] = useState('medium');
  const [signaturePosition, setSignaturePosition] = useState('left');

  // Manual plot feature
  const [placementMode, setPlacementMode] = useState('auto'); // 'auto' or 'manual'
  const [numPages, setNumPages] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [pdfDimensions, setPdfDimensions] = useState({ width: 0, height: 0 });
  const [pdfScale, setPdfScale] = useState(1); // Scale factor between rendered and actual

  // Draggable signature state
  const [signaturePos, setSignaturePos] = useState({ x: 50, y: 80 }); // Initial position
  const [isDragging, setIsDragging] = useState(false);
  const [dragOffset, setDragOffset] = useState({ x: 0, y: 0 });
  const [isOutOfBounds, setIsOutOfBounds] = useState(false);

  const pdfContainerRef = useRef(null);
  const signatureOverlayRef = useRef(null);

  // Get signature dimensions based on size
  const getSignatureDimensions = () => {
    switch (signatureSize) {
      case 'small':
        return { width: 120, height: 50 };
      case 'large':
        return { width: 280, height: 110 };
      case 'medium':
      default:
        return { width: 200, height: 80 };
    }
  };

  const handleSignatureUpload = (event) => {
    const file = event.target.files[0];
    if (file && (file.type === 'image/png' || file.type === 'image/jpeg')) {
      setSignatureFile(file);
      const reader = new FileReader();
      reader.onload = (e) => setSignaturePreview(e.target.result);
      reader.readAsDataURL(file);
    } else {
      alert('Please select a PNG or JPEG file for signature');
    }
  };

  const handlePdfUpload = (event) => {
    const file = event.target.files[0];
    if (file && file.type === 'application/pdf') {
      setPdfFile(file);
      setCurrentPage(1); // Reset to first page
    } else {
      alert('Please select a PDF file');
    }
  };

  const onDocumentLoadSuccess = ({ numPages }) => {
    setNumPages(numPages);
  };

  const onPageLoadSuccess = (page) => {
    const { width, height, originalWidth, originalHeight } = page;

    // Calculate scale factor between rendered size and original size
    const scale = width / originalWidth;
    setPdfScale(scale);

    // Store the rendered dimensions
    setPdfDimensions({ width, height });

    // Reset signature position to default when page loads
    if (placementMode === 'auto') {
      const sigDims = getSignatureDimensions();
      if (signaturePosition === 'right') {
        setSignaturePos({ x: width - sigDims.width - 50, y: 80 });
      } else {
        setSignaturePos({ x: 50, y: 80 });
      }
    }
  };

  // Update signature position when auto settings change
  useEffect(() => {
    if (placementMode === 'auto' && pdfDimensions.width > 0) {
      const sigDims = getSignatureDimensions();
      if (signaturePosition === 'right') {
        setSignaturePos({ x: pdfDimensions.width - sigDims.width - 50, y: 80 });
      } else {
        setSignaturePos({ x: 50, y: 80 });
      }
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [signaturePosition, signatureSize, placementMode, pdfDimensions]);

  // Dragging logic
  const handleMouseDown = (e) => {
    if (placementMode !== 'manual') return;
    e.preventDefault();

    setIsDragging(true);

    // Calculate offset from mouse to signature top-left corner
    const container = pdfContainerRef.current;
    if (container) {
      const containerRect = container.getBoundingClientRect();

      // Current signature position in pixels from container top-left
      const currentX = signaturePos.x;
      const currentY = pdfDimensions.height - signaturePos.y - getSignatureDimensions().height;

      // Offset from mouse to signature top-left
      setDragOffset({
        x: e.clientX - containerRect.left - currentX,
        y: e.clientY - containerRect.top - currentY
      });
    }
  };

  const handleMouseMove = (e) => {
    if (!isDragging || placementMode !== 'manual') return;

    const container = pdfContainerRef.current;
    if (!container) return;

    const containerRect = container.getBoundingClientRect();
    const sigDims = getSignatureDimensions();

    // Calculate position relative to PDF container (top-left origin)
    const mouseXInContainer = e.clientX - containerRect.left;
    const mouseYInContainer = e.clientY - containerRect.top;

    // Subtract the offset to get signature top-left position
    let topLeftX = mouseXInContainer - dragOffset.x;
    let topLeftY = mouseYInContainer - dragOffset.y;

    // Clamp to PDF bounds (screen space: top-left origin)
    topLeftX = Math.max(0, Math.min(topLeftX, pdfDimensions.width - sigDims.width));
    topLeftY = Math.max(0, Math.min(topLeftY, pdfDimensions.height - sigDims.height));

    // Convert to PDF coordinate system (bottom-left origin) for storage
    const pdfX = topLeftX;
    const pdfY = pdfDimensions.height - topLeftY - sigDims.height;

    // Check if out of bounds
    const outOfBounds =
      topLeftX < 0 ||
      topLeftY < 0 ||
      topLeftX + sigDims.width > pdfDimensions.width ||
      topLeftY + sigDims.height > pdfDimensions.height;

    setIsOutOfBounds(outOfBounds);
    setSignaturePos({ x: pdfX, y: pdfY });
  };

  const handleMouseUp = () => {
    setIsDragging(false);
    setIsOutOfBounds(false);
  };

  useEffect(() => {
    if (isDragging) {
      const handleMove = (e) => handleMouseMove(e);
      const handleUp = () => handleMouseUp();

      document.addEventListener('mousemove', handleMove);
      document.addEventListener('mouseup', handleUp);

      return () => {
        document.removeEventListener('mousemove', handleMove);
        document.removeEventListener('mouseup', handleUp);
      };
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isDragging, dragOffset, pdfDimensions, signatureSize]);

  const togglePlacementMode = () => {
    setPlacementMode(prev => prev === 'auto' ? 'manual' : 'auto');
  };

  const handleSign = async () => {
    if (!signatureFile || !pdfFile || !userName.trim()) {
      alert('Please upload both signature and PDF files, and enter your name');
      return;
    }

    if (pageOption === 'specific' && !specificPages.trim()) {
      alert('Please specify page numbers (e.g., 1,3,5 or 1-3)');
      return;
    }

    setIsProcessing(true);

    try {
      const formData = new FormData();
      formData.append('signatureFile', signatureFile);
      formData.append('pdfFile', pdfFile);
      formData.append('userName', userName);
      formData.append('pageOption', pageOption);
      formData.append('specificPages', specificPages);
      formData.append('signatureSize', signatureSize);
      formData.append('signaturePosition', signaturePosition);

      // Add manual placement data if in manual mode
      if (placementMode === 'manual') {
        formData.append('mode', 'manual');
        formData.append('page', String(currentPage - 1)); // 0-indexed

        // Normalize coordinates (0..1) relative to page dimensions
        // PDFBox uses bottom-left origin, so we need to convert Y coordinate
        const normalizedX = signaturePos.x / pdfDimensions.width;
        const normalizedY = signaturePos.y / pdfDimensions.height;

        formData.append('x', String(normalizedX));
        formData.append('y', String(normalizedY));
      } else {
        formData.append('mode', 'auto');
      }

      const response = await fetch('http://localhost:8081/pdf/sign', {
        method: 'POST',
        body: formData,
      });

      if (response.ok) {
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `signed_${pdfFile.name}`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
      } else {
        alert('Error signing PDF. Please try again.');
      }
    } catch (error) {
      console.error('Error:', error);
      alert('Error signing PDF. Please try again.');
    } finally {
      setIsProcessing(false);
    }
  };

  const sigDims = getSignatureDimensions();

  return (
    <div className="App">
      <header className="App-header">
        <h1>PDF E-Signature Tool</h1>

        <div className="main-container">
          {/* Left: Form Section */}
          <div className="upload-section">
            <div className="form-group">
              <label>Your Name:</label>
              <input
                type="text"
                value={userName}
                onChange={(e) => setUserName(e.target.value)}
                placeholder="Enter your full name"
                className="name-input"
              />
            </div>

            <div className="form-group">
              <label>Upload Signature (PNG/JPG):</label>
              <input
                type="file"
                accept="image/png,image/jpeg"
                onChange={handleSignatureUpload}
                className="file-input"
              />
              {signaturePreview && (
                <div className="preview">
                  <img src={signaturePreview} alt="Signature preview" className="signature-preview" />
                </div>
              )}
            </div>

            <div className="form-group">
              <label>Upload PDF:</label>
              <input
                type="file"
                accept="application/pdf"
                onChange={handlePdfUpload}
                className="file-input"
              />
              {pdfFile && <p className="file-name">Selected: {pdfFile.name}</p>}
            </div>

            <div className="form-group">
              <label>Placement Mode:</label>
              <button
                onClick={togglePlacementMode}
                className={`mode-toggle-button ${placementMode === 'manual' ? 'manual-active' : ''}`}
                disabled={!pdfFile || !signatureFile}
              >
                {placementMode === 'auto' ? 'Switch to Manual Plot' : 'Switch to Auto Placement'}
              </button>
              {placementMode === 'manual' && (
                <p className="mode-hint">Drag the signature in the preview to position it</p>
              )}
            </div>

            {placementMode === 'auto' && (
              <>
                <div className="form-group">
                  <label>Page Selection:</label>
                  <select
                    value={pageOption}
                    onChange={(e) => setPageOption(e.target.value)}
                    className="select-input"
                  >
                    <option value="last">Last Page Only</option>
                    <option value="all">All Pages</option>
                    <option value="specific">Specific Pages</option>
                  </select>
                  {pageOption === 'specific' && (
                    <input
                      type="text"
                      value={specificPages}
                      onChange={(e) => setSpecificPages(e.target.value)}
                      placeholder="e.g., 1,3,5 or 1-3"
                      className="name-input"
                      style={{marginTop: '10px'}}
                    />
                  )}
                </div>

                <div className="form-group">
                  <label>Signature Position:</label>
                  <select
                    value={signaturePosition}
                    onChange={(e) => setSignaturePosition(e.target.value)}
                    className="select-input"
                  >
                    <option value="left">Bottom Left</option>
                    <option value="right">Bottom Right</option>
                  </select>
                </div>
              </>
            )}

            <div className="form-group">
              <label>Signature Size:</label>
              <select
                value={signatureSize}
                onChange={(e) => setSignatureSize(e.target.value)}
                className="select-input"
              >
                <option value="small">Small</option>
                <option value="medium">Medium</option>
                <option value="large">Large</option>
              </select>
            </div>

            <button
              onClick={handleSign}
              disabled={!signatureFile || !pdfFile || !userName.trim() || isProcessing}
              className="sign-button"
            >
              {isProcessing ? 'Signing PDF...' : 'Sign PDF'}
            </button>
          </div>

          {/* Right: PDF Preview Section */}
          {pdfFile && (
            <div className="pdf-preview-section">
              <div className="pdf-header">
                <h3>PDF Preview</h3>
                {numPages && (
                  <div className="page-controls">
                    <button
                      onClick={() => setCurrentPage(Math.max(1, currentPage - 1))}
                      disabled={currentPage <= 1}
                      className="page-nav-button"
                    >
                      ← Prev
                    </button>
                    <span className="page-indicator">
                      Page {currentPage} of {numPages}
                    </span>
                    <button
                      onClick={() => setCurrentPage(Math.min(numPages, currentPage + 1))}
                      disabled={currentPage >= numPages}
                      className="page-nav-button"
                    >
                      Next →
                    </button>
                  </div>
                )}
              </div>

              <div
                className="pdf-container"
                ref={pdfContainerRef}
                style={{ position: 'relative' }}
              >
                <Document
                  file={pdfFile}
                  onLoadSuccess={onDocumentLoadSuccess}
                  className="pdf-document"
                >
                  <Page
                    pageNumber={currentPage}
                    onLoadSuccess={onPageLoadSuccess}
                    renderTextLayer={false}
                    renderAnnotationLayer={false}
                    width={600}
                  />
                </Document>

                {/* Draggable Signature Overlay */}
                {signaturePreview && pdfDimensions.width > 0 && (() => {
                  // Calculate top position from bottom position
                  const topY = pdfDimensions.height - signaturePos.y - sigDims.height;

                  return (
                    <div
                      ref={signatureOverlayRef}
                      className={`signature-overlay ${placementMode === 'manual' ? 'draggable' : ''} ${isDragging ? 'dragging' : ''} ${isOutOfBounds ? 'out-of-bounds' : ''}`}
                      style={{
                        position: 'absolute',
                        left: `${signaturePos.x}px`,
                        top: `${topY}px`,
                        width: `${sigDims.width}px`,
                        height: `${sigDims.height}px`,
                        cursor: placementMode === 'manual' ? (isDragging ? 'grabbing' : 'grab') : 'default',
                        pointerEvents: placementMode === 'manual' ? 'auto' : 'none',
                      }}
                      onMouseDown={handleMouseDown}
                    >
                      <img
                        src={signaturePreview}
                        alt="Signature"
                        style={{
                          width: '100%',
                          height: '100%',
                          objectFit: 'contain',
                          opacity: isDragging ? 0.7 : 0.9
                        }}
                        draggable={false}
                      />
                      {placementMode === 'manual' && (
                        <div className="position-tooltip">
                          x: {Math.round(signaturePos.x)}, y: {Math.round(signaturePos.y)}
                        </div>
                      )}
                    </div>
                  );
                })()}
              </div>
            </div>
          )}
        </div>
      </header>
    </div>
  );
}

export default App;