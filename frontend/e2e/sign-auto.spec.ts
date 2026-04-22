import { test, expect } from '@playwright/test';
import path from 'path';

test('signs a PDF in auto mode and downloads a valid PDF', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'PDF E-Signature' })).toBeVisible();

  await page.getByLabel('Your Name').fill('E2E Test');

  await page
    .getByTestId('pdf-input')
    .setInputFiles(path.join(__dirname, '../../examples/sample-document.pdf'));
  await page
    .getByTestId('signature-input')
    .setInputFiles(path.join(__dirname, '../../examples/sample-signature.png'));

  const downloadPromise = page.waitForEvent('download');
  await page.getByTestId('sign-submit').click();
  const download = await downloadPromise;

  const stream = await download.createReadStream();
  expect(stream).not.toBeNull();
  const chunks: Buffer[] = [];
  for await (const chunk of stream!) chunks.push(chunk as Buffer);
  const bytes = Buffer.concat(chunks);
  expect(bytes.length).toBeGreaterThan(1000);
  expect(bytes.slice(0, 5).toString()).toBe('%PDF-');
});
