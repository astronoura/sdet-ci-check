import { expect, type Locator, type Page } from '@playwright/test';
import { money } from './money';
import { ProductPage } from './product-page';
import { step } from './step';

export class SearchPage {
  readonly page: Page;
  readonly heading: Locator;
  readonly names: Locator;
  readonly prices: Locator;
  readonly products: Locator;
  readonly noResults: Locator;
  readonly sortBy: Locator;

  constructor(page: Page) {
    this.page = page;
    this.heading = page.getByRole('heading', { level: 1 });
    this.products = page.locator('.product-thumb');
    this.names = page.locator('#product-search').getByRole('heading', { level: 4 });
    this.prices = this.products.locator('.price');
    this.noResults = page.getByText('There is no product that matches the search criteria.');
    this.sortBy = page.getByLabel('Sort By');
  }

  @step
  async goto(text: string) {
    await this.page.goto('index.php?route=product/search&search=' + encodeURIComponent(text));
    await this.waitFor(text);
  }

  async waitFor(text: string) {
    await expect(this.heading).toHaveText(`Search - ${text}`);
  }

  @step
  async sort(label: string) {
    await this.sortBy.selectOption({ label });
    await expect(this.page).toHaveURL(/[?&]sort=/);
  }

  async priceList() {
    return (await this.prices.allInnerTexts()).map(money);
  }

  @step
  async open(name: string) {
    await this.page.getByRole('heading', { name, exact: true }).getByRole('link').first().click();
    const product = new ProductPage(this.page);
    await expect(product.heading).toHaveText(name);
    return product;
  }
}
