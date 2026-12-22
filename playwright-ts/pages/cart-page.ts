import { type Locator, type Page } from '@playwright/test';
import { step } from './step';

export class CartRow {
  readonly root: Locator;
  readonly quantity: Locator;
  readonly updateButton: Locator;
  readonly removeLink: Locator;
  readonly total: Locator;

  constructor(root: Locator) {
    this.root = root;
    this.quantity = root.getByRole('textbox');
    // The only button in the row. Its name is gone after the first update (JS project 1).
    this.updateButton = root.getByRole('button');
    this.removeLink = root.locator('a[href*="cart.remove"]');
    this.total = root.getByRole('cell').last();
  }

  @step
  async setQuantity(n: number) {
    await this.quantity.fill(String(n));
    await this.updateButton.click();
  }

  @step
  async remove() {
    await this.removeLink.click();
  }
}

export class CartPage {
  readonly page: Page;
  readonly rows: Locator;
  readonly orderTotal: Locator;
  readonly emptyMessage: Locator;

  constructor(page: Page) {
    this.page = page;
    this.rows = page.locator('#output-cart tbody').getByRole('row');
    this.orderTotal = page.locator('#checkout-total').getByRole('row').last().getByRole('cell').last();
    this.emptyMessage = page.locator('#shopping-cart');
  }

  @step
  async goto() {
    await this.page.goto('index.php?route=checkout/cart');
  }

  row(name: string) {
    return new CartRow(this.rows.filter({ has: this.page.getByRole('link', { name, exact: true }) }));
  }
}
