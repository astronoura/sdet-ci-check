import { expect, type Locator, type Page } from '@playwright/test';
import { money } from './money';
import { step } from './step';

export class ProductPage {
  readonly page: Page;
  readonly heading: Locator;
  readonly price: Locator;
  readonly addButton: Locator;
  readonly alert: Locator;

  constructor(page: Page) {
    this.page = page;
    this.heading = page.getByRole('heading', { level: 1 });
    this.price = page.getByRole('heading', { level: 2 }).filter({ hasText: '$' }).first();
    this.addButton = page.getByRole('button', { name: 'Add to Cart' });
    this.alert = page.locator('#alert');
  }

  /** Adds the product to the cart and returns its price in cents. */
  @step
  async addToCart() {
    const name = await this.heading.innerText();
    const price = money(await this.price.innerText());
    // The message from an earlier add still matches, so wait for this add's own answer.
    const added = this.page.waitForResponse(
      (r) => r.url().includes('route=checkout/cart.add') && r.request().method() === 'POST',
    );
    await this.addButton.click();
    await added;
    await expect(this.alert).toContainText(`You have added ${name} to your shopping cart`);
    return price;
  }
}
