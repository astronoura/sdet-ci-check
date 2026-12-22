import { type Locator, type Page } from '@playwright/test';
import { step } from './step';

export class CheckoutPage {
  readonly page: Page;
  readonly password: Locator;
  readonly guest: Locator;
  readonly country: Locator;
  readonly region: Locator;

  constructor(page: Page) {
    this.page = page;
    this.password = page.getByLabel('Password');
    this.guest = page.getByLabel('Guest Checkout');
    this.country = page.getByLabel('Country');
    this.region = page.getByLabel('Region / State');
  }

  @step
  async goto() {
    await this.page.goto('index.php?route=checkout/checkout');
  }

  @step
  async checkOutAsGuest() {
    await this.guest.check();
  }

  @step
  async chooseAddress(country: string, region: string) {
    await this.country.selectOption(country);
    await this.region.selectOption(region);
  }
}
