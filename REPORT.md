# Report - Automated Testing Pipeline

Student: 202310255

## 1. Which defect did I find first, and which test exposed it?

I found two defects, and both showed up the first time I ran the unit tests (10 tests, 2 failed).

The first one in the output was in `OrderService.checkout`. The check was `if (quantity < 0)`, so a quantity of 0 was accepted and an order with total 0 was created. The README says quantity must be greater than zero. The test that exposed it was `quantityZeroIsRejected`, which failed with "Expected IllegalArgumentException to be thrown, but nothing was thrown". The fix was changing it to `quantity <= 0`.

The second one was in `applyDiscount`: `if (subtotal >= 100)` gave the 10% discount at exactly 100, but the README says the discount is only for subtotals greater than 100. The test `subtotalExactlyOneHundredHasNoDiscount` (4 x 25 = 100) expected 100.0 but got 90.0. The fix was changing it to `subtotal > 100`.

I wrote the tests from the README rules, not from the code, and I committed the failing tests before the fix, so the history shows the tests catching the bugs.

## 2. Which level gave feedback fastest and which was slowest?

From the Actions page of my green runs:

| Job | Time |
| --- | --- |
| unit-tests | 14s (another run: 28s) |
| api-tests | 15s (another run: 20s) |
| ui-tests | 45s (another run: 43s) |

So unit tests were the fastest and UI tests were the slowest. Looking at the steps of one run, the tests themselves are tiny. The two UI tests and the API tests took about 2 seconds each. Most of the time goes to setup: installing Chromium took about 21 seconds and waiting for the backend to start took 8 to 12 seconds. So the UI job is slow mostly because of the browser, not because of the test code.

## 3. Why do the UI tests run last, and what if the order was reversed?

They are the most expensive: they need Chromium installed and a real browser, and they are the most likely to be flaky. The unit and API tests are cheap and tell me quickly if something basic is broken. With `needs:`, if an earlier job fails the later jobs don't start at all. I saw this in my red run: api-tests failed and ui-tests was skipped, so no time was spent on the browser.

If the order was reversed, every small bug would have to wait for the browser setup (around 45 seconds) before I hear about it, even if a 15 second unit test could have shown it. When everything passes the total time is about the same (around 1m20s in my green run), but when something fails the feedback is slower and more runner time is wasted.

## 4. What did I change so the tests could run on the pipeline?

The test files themselves needed almost no change, because they use a relative `baseURL` and they create their own data (the read-back test creates an order first and then reads it with the returned id). What changed was the pipeline setup, because every job starts on an empty machine:

- Installing Java 25 and Node in each job (`setup-java`, `setup-node`).
- Starting the backend in the background with `nohup mvn spring-boot:run &`, because on my machine I started it by hand in another terminal.
- A "wait for backend" step that polls `curl` until the app answers on port 8080. Without it the tests could start before Spring Boot is ready.
- `npm ci` instead of `npm install`, so the exact versions from `package-lock.json` are used (I had to commit the lock file).
- `npx playwright install --with-deps chromium` to install the browser and the Linux libraries it needs.
- Uploading the Playwright HTML report only when the UI job fails (`if: failure()`).

## 5. One failure I did not expect

On my pull request, `ui-tests` failed in the `pull_request` run even though the same code had passed in the `push` run (45s). The tests did not fail. The step that failed was "Wait for backend": the loop tried for 2 minutes and the backend never answered, so "Run UI tests" was skipped. I used "Re-run failed jobs" and it passed without any code change.

I did not find out the exact reason. I did not read the backend log from that run. My guess is a slow cold start of the backend on that runner, but I have not confirmed it. What I learned is that a red job does not always mean a bug in the code, and that the first thing to check is which step failed.
