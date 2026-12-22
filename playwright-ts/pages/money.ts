/** "$122.00" -> 12200 cents. Whole cents, because 122.1 * 3 is 366.29999999999995 in JavaScript. */
export const money = (text: string) => Math.round(Number(text.replace(/[$,]/g, '')) * 100);

/** 12200 -> "$122.00" */
export const dollars = (cents: number) => `$${(cents / 100).toFixed(2)}`;
