import { test, expect } from '@playwright/test';
import path from 'path';

test('switches to manual plot mode when the feature is enabled', async ({ page }) => {
  await page.goto('/');

  await page
    .getByTestId('pdf-input')
    .setInputFiles(path.join(__dirname, '../../examples/sample-document.pdf'));
  await page
    .getByTestId('signature-input')
    .setInputFiles(path.join(__dirname, '../../examples/sample-signature.png'));

  const manualButton = page.getByTestId('manual-mode-button');
  await expect(manualButton).toBeVisible();
  await manualButton.click();

  // pdf.js canvas should render
  await expect(page.getByTestId('plot-canvas')).toBeVisible();
});
