import puppeteer from "puppeteer-core";

const BASE = "https://nudgey-littlebridge.web.app";
const OUT = "/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/nudgey-qa";
const browser = await puppeteer.launch({
  executablePath: "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
  headless: true,
  args: ["--hide-scrollbars"],
});
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
const result = {};

// 404 early-access CTA
{
  const page = await browser.newPage();
  await page.setViewport({ width: 1440, height: 900 });
  await page.goto(BASE + "/does-not-exist", { waitUntil: "networkidle0" });
  await sleep(400);
  result.notFoundCtaVisible = await page.evaluate(() => {
    const button = [...document.querySelectorAll("header button")].find((item) =>
      item.textContent?.trim().startsWith("Get Nudgey"),
    );
    return Boolean(button && button.getBoundingClientRect().width > 0);
  });
  await page.evaluate(() => {
    const button = [...document.querySelectorAll("header button")].find((item) =>
      item.textContent?.trim().startsWith("Get Nudgey"),
    );
    button?.click();
  });
  await sleep(500);
  result.notFoundDialog = await page.evaluate(() => ({
    open: document.querySelector("dialog")?.open,
    heading: document.getElementById("early-access-title")?.textContent?.trim(),
  }));
  await page.close();
}

// 404 footer early-access link
{
  const page = await browser.newPage();
  await page.setViewport({ width: 1440, height: 900 });
  await page.goto(BASE + "/does-not-exist", { waitUntil: "networkidle0" });
  await sleep(400);
  result.notFoundEarlyAccessHref = await page.evaluate(
    () =>
      [...document.querySelectorAll("footer a")].find(
        (anchor) => anchor.textContent?.trim() === "Early access",
      )?.getAttribute("href") ?? null,
  );
  const navigation = page
    .waitForNavigation({ waitUntil: "networkidle0" })
    .catch(() => null);
  await page.evaluate(() => {
    const anchor = [...document.querySelectorAll("footer a")].find(
      (item) => item.textContent?.trim() === "Early access",
    );
    anchor?.click();
  });
  await navigation;
  await sleep(800);
  result.notFoundEarlyAccess = await page.evaluate(() => ({
    url: window.location.href,
    top: Math.round(
      document.getElementById("get-started")?.getBoundingClientRect().top ?? -1,
    ),
  }));
  await page.close();
}

// 320px mobile menu
{
  const page = await browser.newPage();
  await page.setViewport({
    width: 320,
    height: 844,
    deviceScaleFactor: 2,
    isMobile: true,
    hasTouch: true,
  });
  await page.goto(BASE, { waitUntil: "networkidle0" });
  await sleep(500);
  await page.click('button[aria-controls="mobile-menu"]');
  await sleep(600);
  result.menu320 = await page.evaluate(() => ({
    scrollWidth: document.documentElement.scrollWidth,
    clientWidth: document.documentElement.clientWidth,
    email: document
      .querySelector('#mobile-menu a[href^="mailto:"]')
      ?.textContent?.trim(),
    privacy: document
      .querySelector('#mobile-menu a[href*="privacy"]')
      ?.getAttribute("href"),
    cta: document.querySelector("#mobile-menu button")?.textContent?.trim(),
    bodyOverflow: document.body.style.overflow,
    focusInside: Boolean(document.activeElement?.closest("#mobile-menu")),
  }));
  await page.screenshot({ path: `${OUT}/mobile-menu-320.png` });
  await page.close();
}

console.log(JSON.stringify(result, null, 2));
await browser.close();
