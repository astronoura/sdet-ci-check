import { test as base } from '@playwright/test';
import { appendFileSync } from 'node:fs';
import { CartPage } from './pages/cart-page';
import { CheckoutPage } from './pages/checkout-page';
import { HomePage } from './pages/home-page';
import { SearchPage } from './pages/search-page';

export type Options = {
  productName: string;
};

type Shop = {
  home: HomePage;
  search: SearchPage;
  cart: CartPage;
  checkout: CheckoutPage;
  addToCart: (name: string) => Promise<number>;
  filledCart: { cart: CartPage; price: number };
  guestCheckout: CheckoutPage;
  browserErrors: string[];
};

export const test = base.extend<Options & Shop>({
  productName: ['iPod Classic', { option: true }],

  home: async ({ page }, use) => {
    await use(new HomePage(page));
  },
  search: async ({ page }, use) => {
    await use(new SearchPage(page));
  },
  cart: async ({ page }, use) => {
    await use(new CartPage(page));
  },
  checkout: async ({ page }, use) => {
    await use(new CheckoutPage(page));
  },

  addToCart: async ({ search }, use) => {
    await use(async (name: string) => {
      await search.goto(name);
      const product = await search.open(name);
      return product.addToCart();
    });
  },

  filledCart: async ({ addToCart, cart, productName }, use) => {
    const price = await addToCart(productName);
    await cart.goto();
    await use({ cart, price });
  },

  guestCheckout: async ({ addToCart, checkout, productName }, use) => {
    await addToCart(productName);
    await checkout.goto();
    await use(checkout);
  },

  browserErrors: [
    async ({ page }, use, testInfo) => {
      const errors: string[] = [];
      page.on('pageerror', (error) => errors.push(`pageerror: ${error.message}`));
      page.on('console', (message) => {
        if (message.type() === 'error') errors.push(`console: ${message.text()}`);
      });
      await use(errors);
      if (process.env.ERRLOG) appendFileSync(process.env.ERRLOG, JSON.stringify({ t: testInfo.title, p: testInfo.project.name, errors }) + '\n');
      if (testInfo.status !== testInfo.expectedStatus && errors.length > 0) {
        await testInfo.attach('browser errors', { body: errors.join('\n'), contentType: 'text/plain' });
      }
    },
    { auto: true },
  ],
});

export { expect } from '@playwright/test';
