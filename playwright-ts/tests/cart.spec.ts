import { test, expect } from '../fixtures';
import { dollars } from '../pages/money';

test.describe('cart', () => {
  test('adds one product', { tag: '@smoke' }, async ({ filledCart: { cart, price }, productName }) => {
    await expect(cart.rows).toHaveCount(1);
    await expect(cart.row(productName).quantity).toHaveValue('1');
    await expect(cart.orderTotal).toHaveText(dollars(price));
  });

  test('adding twice makes two', async ({ search, cart, productName }) => {
    await search.goto(productName);
    const product = await search.open(productName);
    const price = await product.addToCart();
    await product.addToCart();
    await cart.goto();
    await expect(cart.rows).toHaveCount(1);
    await expect(cart.row(productName).quantity).toHaveValue('2');
    await expect(cart.orderTotal).toHaveText(dollars(price * 2));
  });

  test('changes the quantity', async ({ filledCart: { cart, price }, productName }) => {
    const row = cart.row(productName);
    await row.setQuantity(3);
    await expect(cart.orderTotal).toHaveText(dollars(price * 3));
    await row.setQuantity(2);
    await expect(cart.orderTotal).toHaveText(dollars(price * 2));
  });

  test('removes one of two', async ({ addToCart, cart }) => {
    await addToCart('iPod Classic');
    const left = await addToCart('iPod Nano');
    await cart.goto();
    await expect(cart.rows).toHaveCount(2);
    await cart.row('iPod Classic').remove();
    await expect(cart.rows).toHaveCount(1);
    await expect(cart.row('iPod Nano').root).toBeVisible();
    await expect(cart.orderTotal).toHaveText(dollars(left));
  });

  test('row total is price times quantity', async ({ filledCart: { cart, price }, productName }) => {
    test.fail(true, 'Known bug: the fixed eco tax is added once per row');
    const row = cart.row(productName);
    await row.setQuantity(3);
    await expect(cart.orderTotal).toHaveText(dollars(price * 3));
    await expect(row.total).toHaveText(dollars(price * 3));
  });
});
