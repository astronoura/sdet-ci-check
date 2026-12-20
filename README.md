# Shop test framework

A Java test framework for a demo web shop: UI, API, database and contract tests, run on every push.

[![Tests](https://github.com/astronoura/sdet-ci-check/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/astronoura/sdet-ci-check/actions/workflows/tests.yml) · [Latest report](https://astronoura.github.io/sdet-ci-check/)

> A scratch repository for checking a lesson's steps. It will be deleted.

## What it tests

| Level | Tests | Runs on |
| --- | --- | --- |
| Unit, component, database | 86 | every push |
| Contract | 8 | every push |
| API and UI, against a private copy of the shop | 37 | every push |
| Phone | 7 | by hand |

## Run it

You need a JDK 21 or newer and Maven.

```bash
mvn test                                        # fast tests: no browser, no network
./scripts/shop-up.sh                            # the shop in Docker, on ports 4200 and 8091
mvn test -Denv=own-shop -Dgroups=api,ui
docker compose -f docker/shop/docker-compose.yml down -v
```

## How it's built

```mermaid
flowchart TD
  T[Tests] --> F[Flows]
  F --> P[Page objects]
  F --> A[API clients]
  P --> C[Core: driver, settings, waits, data]
  A --> C
```

## Credits

The shop is [Practice Software Testing](https://github.com/testsmith-io/practice-software-testing) by Testsmith. This repository has none of its code. The pipeline runs its Docker images privately, for practice, under [its licence](https://github.com/testsmith-io/practice-software-testing/blob/main/LICENSE).
