import { test, expect } from '../fixtures';

test.describe('search', () => {
  test('finds products by name', { tag: '@smoke' }, async ({ home }) => {
    await home.goto();
    const results = await home.header.search('ipod');
    await expect(results.names.first()).toBeVisible();
    for (const name of await results.names.allInnerTexts()) expect(name).toContain('iPod');
  });

  test('says when nothing matches', async ({ home }) => {
    await home.goto();
    const results = await home.header.search('zzzz');
    await expect(results.noResults).toBeVisible();
    await expect(results.products).toHaveCount(0);
  });

  test('sorts by price, low to high', async ({ search }) => {
    await search.goto('ipod');
    await search.sort('Price (Low > High)');
    await expect(search.page).toHaveURL(/sort=p\.price&order=ASC/);
    const prices = await search.priceList();
    expect(prices.length).toBeGreaterThan(1);
    expect(prices).toEqual([...prices].sort((a, b) => a - b));
  });
});
