#!/usr/bin/env node
// Records a walkthrough of the sign flow as a webm for README embedding.
// Requires: backend on :8081, frontend on :5173.
//
// Run: cd frontend && node scripts/record-demo.mjs
// Output: docs/assets/demo.webm (converted to demo.gif by the caller)

import { chromium } from '@playwright/test';
import { fileURLToPath } from 'node:url';
import path from 'node:path';
import fs from 'node:fs';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const repoRoot = path.resolve(__dirname, '../..');
const outDir = path.join(repoRoot, 'docs/assets');
fs.mkdirSync(outDir, { recursive: true });

const viewport = { width: 1280, height: 900 };

const browser = await chromium.launch({ headless: true });
const context = await browser.newContext({
  viewport,
  recordVideo: { dir: outDir, size: viewport },
});
const page = await context.newPage();

try {
  await page.goto('http://localhost:5173');
  await page.waitForSelector('heading:has-text("PDF E-Signature"), h1:has-text("PDF E-Signature")');
  await page.waitForTimeout(800);

  // Click Load demo files
  await page.getByTestId('load-demo-button').click();
  await page.waitForTimeout(1500);

  // Wait for auto preview to render
  await page.waitForSelector('[data-testid="plot-canvas"]', { timeout: 5000 });
  await page.waitForTimeout(1200);

  // Cycle through sizes to show responsiveness
  await page.getByRole('button', { name: 'Large' }).click();
  await page.waitForTimeout(800);
  await page.getByRole('button', { name: 'Small' }).click();
  await page.waitForTimeout(800);
  await page.getByRole('button', { name: 'Medium' }).click();
  await page.waitForTimeout(600);

  // Position: switch to Bottom Left briefly
  await page.getByRole('button', { name: 'Bottom Left' }).click();
  await page.waitForTimeout(900);
  await page.getByRole('button', { name: 'Bottom Right' }).click();
  await page.waitForTimeout(600);

  // Switch to Manual Plot
  await page.getByTestId('manual-mode-button').click();
  await page.waitForTimeout(1200);

  // Drag the signature — click at a visible position on the canvas
  const canvas = page.getByTestId('plot-canvas');
  const box = await canvas.boundingBox();
  if (box) {
    const startX = box.x + box.width * 0.25;
    const startY = box.y + box.height * 0.6;
    const endX = box.x + box.width * 0.55;
    const endY = box.y + box.height * 0.4;

    await page.mouse.move(startX, startY);
    await page.mouse.down();
    await page.waitForTimeout(200);
    // Glide from start to end
    const steps = 20;
    for (let i = 1; i <= steps; i++) {
      const x = startX + (endX - startX) * (i / steps);
      const y = startY + (endY - startY) * (i / steps);
      await page.mouse.move(x, y);
      await page.waitForTimeout(30);
    }
    await page.mouse.up();
    await page.waitForTimeout(900);
  }

  // Sign it
  const [download] = await Promise.all([
    page.waitForEvent('download'),
    page.getByTestId('sign-submit').click(),
  ]);
  await download.path();
  await page.waitForTimeout(1200);
} finally {
  await context.close();
  await browser.close();
}

// Move + rename the recorded video from its random filename
const files = fs.readdirSync(outDir).filter((f) => f.endsWith('.webm'));
if (files.length > 0) {
  files.sort((a, b) => fs.statSync(path.join(outDir, b)).mtimeMs - fs.statSync(path.join(outDir, a)).mtimeMs);
  const latest = files[0];
  const targetWebm = path.join(outDir, 'demo.webm');
  if (latest !== 'demo.webm') {
    fs.renameSync(path.join(outDir, latest), targetWebm);
  }
  // Clean up any older recordings
  for (const f of files.slice(1)) {
    try { fs.unlinkSync(path.join(outDir, f)); } catch { /* ignore */ }
  }
  console.log('Recorded:', targetWebm);
}
