import { test, expect } from '@playwright/test';

// Student: 202310255
const STUDENT_ID = '202310255';

test('user places a valid order and sees PAID', async ({ page }) => {
  await page.goto('/');

  await page.getByLabel('Customer ID').fill(`C-${STUDENT_ID}`);
  await page.getByLabel('Quantity').fill('2');
  await page.getByLabel('Unit price').fill('30');
  await page.getByRole('button', { name: 'Place order' }).click();

  await expect(page.getByText(/Order PAID/)).toBeVisible();
  await expect(page.getByText(/total 60/)).toBeVisible();
});

test('user enters an invalid quantity and sees the error message', async ({ page }) => {
  await page.goto('/');

  await page.getByLabel('Customer ID').fill('C-1');
  await page.getByLabel('Quantity').fill('0');
  await page.getByLabel('Unit price').fill('30');
  await page.getByRole('button', { name: 'Place order' }).click();

  await expect(page.getByText(/Request rejected/)).toBeVisible();
  await expect(page.getByText(/Quantity must be positive/)).toBeVisible();
});
