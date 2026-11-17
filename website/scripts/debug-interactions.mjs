import puppeteer from "puppeteer-core";

const BASE = "https://nudgey-littlebridge.web.app";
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
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 800)));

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
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 500)));

const focusStates = [];
for (let index = 0; index < 10; index += 1) {
  const state = await page.evaluate(() => {
    const dialog = document.querySelector("dialog");
    const active = document.activeElement;
    return {
      tag: active?.tagName,
      text: active?.textContent?.replace(/\s+/g, " ").trim().slice(0, 50),
      aria: active?.getAttribute("aria-label"),
      inside: dialog ? dialog.contains(active) : false,
      isDialog: active === dialog,
      isBody: active === document.body,
    };
  });
  focusStates.push({ index, ...state });
  await page.keyboard.press("Tab");
  await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 120)));
}
console.log("FOCUS", JSON.stringify(focusStates, null, 2));

await page.evaluate(() =>
  document.querySelector('[aria-label="Close early access dialog"]')?.click(),
);
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 300)));
await clickText("header button", "Get Nudgey");
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 400)));
const copyBefore = await page.evaluate(() => ({
  secure: window.isSecureContext,
  hasClipboard: Boolean(navigator.clipboard),
  active: document.activeElement?.textContent?.trim().slice(0, 40),
}));
await clickText("dialog button", "Copy email");
await page.evaluate(() => new Promise((resolve) => setTimeout(resolve, 600)));
const copyAfter = await page.evaluate(async () => ({
  buttons: [...document.querySelectorAll("dialog button")].map((button) =>
    button.textContent?.trim(),
  ),
  clip: await navigator.clipboard
    .readText()
    .catch((error) => `ERR:${String(error)}`),
}));
console.log("CLIPBOARD", JSON.stringify({ copyBefore, copyAfter }, null, 2));

const unsplash = await browser.newPage();
let response;
try {
  response = await unsplash.goto("https://unsplash.com", {
    waitUntil: "networkidle2",
    timeout: 30000,
  });
} catch (error) {
  console.log("UNSPLASH_NAV_ERROR", String(error));
}
console.log(
  "UNSPLASH",
  JSON.stringify(
    {
      status: response?.status(),
      url: unsplash.url(),
      title: await unsplash.title().catch(() => null),
    },
    null,
    2,
  ),
);

await browser.close();
