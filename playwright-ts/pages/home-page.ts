import { type Page } from '@playwright/test';
import { Header } from './header';

export class HomePage {
  readonly page: Page;
  readonly header: Header;

  constructor(page: Page) {
    this.page = page;
    this.header = new Header(page);
  }

  async goto() {
    await this.page.goto('index.php?route=common/home');
  }
}
