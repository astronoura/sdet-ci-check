import { type Locator, type Page } from '@playwright/test';
import { SearchPage } from './search-page';
import { step } from './step';

export class Header {
  readonly page: Page;
  readonly searchBox: Locator;

  constructor(page: Page) {
    this.page = page;
    this.searchBox = page.getByRole('textbox', { name: 'Search For Products' });
  }

  @step
  async search(text: string) {
    await this.searchBox.fill(text);
    await this.searchBox.press('Enter');
    const results = new SearchPage(this.page);
    await results.waitFor(text);
    return results;
  }
}
