// scratch only: stands in for @types/node, which npm init playwright installs
declare const process: { env: Record<string, string | undefined> };
declare module "node:fs" { export function appendFileSync(file: string, data: string): void; }
