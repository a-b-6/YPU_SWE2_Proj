import { test, expect } from '@playwright/test';

// Student: 202310255
const STUDENT_ID = '202310255';

test.describe('Orders API', () => {
  test(`valid request returns 201 with id, status and total [${STUDENT_ID}]`, async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: `C-${STUDENT_ID}`, quantity: 2, unitPrice: 30 },
    });

    expect(response.status()).toBe(201);
    const body = await response.json();
    expect(body.id).toBeTruthy();
    expect(body.status).toBe('PAID');
    expect(body.total).toBe(60);
  });

  test('total follows the discount rule (no discount at 100, 10% above)', async ({ request }) => {
    const atBoundary = await request.post('/api/orders', {
      data: { customerId: 'C-1', quantity: 4, unitPrice: 25 },
    });
    expect(atBoundary.status()).toBe(201);
    expect((await atBoundary.json()).total).toBe(100);

    const above = await request.post('/api/orders', {
      data: { customerId: 'C-1', quantity: 5, unitPrice: 30 },
    });
    expect(above.status()).toBe(201);
    expect((await above.json()).total).toBeCloseTo(135, 5);
  });

  test('empty customer id returns 400 with a message', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: '', quantity: 1, unitPrice: 10 },
    });

    expect(response.status()).toBe(400);
    expect(await response.text()).toContain('Customer id');
  });

  test('quantity of zero returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: 'C-1', quantity: 0, unitPrice: 10 },
    });

    expect(response.status()).toBe(400);
    expect(await response.text()).toContain('Quantity');
  });

  test('unknown order id returns 404', async ({ request }) => {
    const response = await request.get('/api/orders/does-not-exist');

    expect(response.status()).toBe(404);
  });

  test('created order can be read back with GET', async ({ request }) => {
    const created = await request.post('/api/orders', {
      data: { customerId: 'C-readback', quantity: 3, unitPrice: 10 },
    });
    expect(created.status()).toBe(201);
    const order = await created.json();

    const fetched = await request.get(`/api/orders/${order.id}`);

    expect(fetched.status()).toBe(200);
    const body = await fetched.json();
    expect(body.id).toBe(order.id);
    expect(body.customerId).toBe('C-readback');
    expect(body.quantity).toBe(3);
    expect(body.total).toBe(30);
    expect(body.status).toBe('PAID');
  });
});
