import puppeteer from "puppeteer-core";

const BASE = "http://localhost:4176";
const browser = await puppeteer.launch({
  executablePath: "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
  headless: true,
  args: ["--hide-scrollbars"],
});
const context = browser.defaultBrowserContext();
await context.overridePermissions(BASE, ["clipboard-read", "clipboard-write"]);

const page = await browser.newPage();
await page.setViewport({ width: 1440, height: 900 });
await page.goto(BASE, { waitUntil: "networkidle0" });
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 700)));

async function clickText(selector, text) {
  for (const handle of await page.$$(selector)) {
    const ok = await handle.evaluate((element, wanted) => {
      const rect = element.getBoundingClientRect();
      return (
        rect.width > 0 &&
        rect.height > 0 &&
        element.textContent?.trim().startsWith(wanted)
      );
    }, text);
    if (ok) {
      await handle.click();
      return true;
    }
  }
  return false;
}

await clickText("header button", "Get Nudgey");
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 400)));
const focusStates = [];
for (let index = 0; index < 10; index += 1) {
  focusStates.push(
    await page.evaluate(() => {
      const dialog = document.querySelector("dialog");
      const active = document.activeElement;
      return {
        tag: active?.tagName,
        aria: active?.getAttribute("aria-label"),
        text: active?.textContent?.trim().slice(0, 30),
        inside: dialog ? dialog.contains(active) : false,
      };
    }),
  );
  await page.keyboard.press("Tab");
  await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 80)));
}
console.log("FOCUS", JSON.stringify(focusStates, null, 2));

await page.evaluate(() =>
  document.querySelector('[aria-label="Close early access dialog"]')?.click(),
);
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 300)));
await clickText("header button", "Get Nudgey");
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 300)));
await clickText("dialog button", "Copy email");
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 500)));
console.log(
  "COPY",
  JSON.stringify(
    await page.evaluate(async () => ({
      buttons: [...document.querySelectorAll("dialog button")].map((button) =>
        button.textContent?.trim(),
      ),
      status: [...document.querySelectorAll('dialog [role="status"]')].map(
        (element) => element.textContent?.trim(),
      ),
      clip: await navigator.clipboard
        .readText()
        .catch((error) => `ERR:${String(error)}`),
    })),
    null,
    2,
  ),
);
await page.screenshot({
  path: "/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/nudgey-qa/local-dialog-copy.png",
});
await page.close();

const notFound = await browser.newPage();
await notFound.setViewport({ width: 1440, height: 900 });
await notFound.goto(BASE + "/does-not-exist", { waitUntil: "networkidle0" });
await notFound.evaluate(() => new Promise((resolve) => setTimeout(resolve, 500)));
console.log(
  "404 LINKS",
  JSON.stringify(
    await notFound.evaluate(() =>
      [...document.querySelectorAll("a[href]")]
        .filter((anchor) => anchor.getBoundingClientRect().width > 0)
        .map((anchor) => ({
          text: anchor.textContent?.replace(/\s+/g, " ").trim(),
          href: anchor.getAttribute("href"),
        })),
    ),
    null,
    2,
  ),
);
await notFound.close();

const tablet = await browser.newPage();
await tablet.setViewport({ width: 768, height: 900 });
await tablet.goto(BASE, { waitUntil: "networkidle0" });
await tablet.evaluate(() => new Promise((resolve) => setTimeout(resolve, 500)));
console.log(
  "TABLET",
  JSON.stringify(
    await tablet.evaluate(() => {
      const buttons = [...document.querySelectorAll("header button")].map((b) => ({
        text: b.textContent?.trim(),
        visible: b.getBoundingClientRect().width > 0,
      }));
      return {
        scrollWidth: document.documentElement.scrollWidth,
        clientWidth: document.documentElement.clientWidth,
        buttons,
      };
    }),
    null,
    2,
  ),
);
await tablet.screenshot({
  path: "/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/nudgey-qa/local-tablet-768.png",
});
await tablet.close();

await browser.close();
