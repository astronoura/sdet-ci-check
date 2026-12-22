import { test, expect } from '../fixtures';

test('an empty cart cannot check out', async ({ page, checkout, cart }) => {
  await checkout.goto();
  await expect(page).toHaveTitle('Shopping Cart');
  await expect(cart.emptyMessage).toContainText('Your shopping cart is empty!');
});

test('the account page asks for a login', async ({ page }) => {
  await page.goto('index.php?route=account/account');
  await expect(page).toHaveTitle('Account Login');
  await expect(page.getByRole('button', { name: 'Login' })).toBeVisible();
});

test('logs in', async ({ page }) => {
  const email = process.env.SHOP_EMAIL;
  const password = process.env.SHOP_PASSWORD;
  test.skip(!email || !password, 'Set SHOP_EMAIL and SHOP_PASSWORD to run this test');
  await page.goto('index.php?route=account/login');
  throw new Error('not tried here');
});

test.describe('guest checkout', () => {
  test.use({ productName: 'iPod Nano' });

  test('needs no password', async ({ guestCheckout }) => {
    await expect(guestCheckout.password).toBeVisible();
    await guestCheckout.checkOutAsGuest();
    await expect(guestCheckout.password).toBeHidden();
  });

  test('regions follow the country', async ({ guestCheckout }) => {
    await guestCheckout.chooseAddress('Egypt', 'Al Iskandariyah');
    await expect(guestCheckout.region.getByRole('option', { name: 'Al Qahirah' })).toBeAttached();
  });
});
