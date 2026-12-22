import { test } from '@playwright/test';

/** Puts a page object method in the report as a step: "CartRow.setQuantity". */
export function step<This extends object, Args extends unknown[], Return>(
  target: (this: This, ...args: Args) => Promise<Return>,
  context: ClassMethodDecoratorContext<This, (this: This, ...args: Args) => Promise<Return>>,
) {
  return function (this: This, ...args: Args): Promise<Return> {
    const name = `${this.constructor.name}.${String(context.name)}`;
    return test.step(name, () => target.call(this, ...args), { box: true });
  };
}

/** The same step, without box, to compare where an error points. */
export function openStep<This extends object, Args extends unknown[], Return>(
  target: (this: This, ...args: Args) => Promise<Return>,
  context: ClassMethodDecoratorContext<This, (this: This, ...args: Args) => Promise<Return>>,
) {
  return function (this: This, ...args: Args): Promise<Return> {
    const name = `${this.constructor.name}.${String(context.name)}`;
    return test.step(name, () => target.call(this, ...args));
  };
}
