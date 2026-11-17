import puppeteer from "puppeteer-core";
import fs from "node:fs/promises";

const chrome = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
const outDir = "/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/nudgey-shots";
await fs.mkdir(outDir, { recursive: true });

const browser = await puppeteer.launch({
  executablePath: chrome,
  headless: true,
  args: ["--hide-scrollbars", "--force-color-profile=srgb"],
});

const results = {};

// Desktop behaviour
{
  const page = await browser.newPage();
  const consoleErrors = [];
  const pageErrors = [];
  const failedRequests = [];
  page.on("console", (msg) => {
    if (msg.type() === "error") consoleErrors.push(msg.text());
  });
  page.on("pageerror", (error) => pageErrors.push(String(error)));
  page.on("requestfailed", (request) =>
    failedRequests.push(`${request.url()} :: ${request.failure()?.errorText}`),
  );

  await page.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
  await page.goto("http://localhost:3000", { waitUntil: "networkidle0" });
  await page.evaluate(() => new Promise((r) => setTimeout(r, 900)));

  // anchor navigation through Lenis
  await page.evaluate(() => {
    const link = Array.from(document.querySelectorAll("a")).find(
      (a) => a.textContent?.trim() === "Features",
    );
    link?.dispatchEvent(new MouseEvent("click", { bubbles: true, cancelable: true, view: window }));
  });
  await page.evaluate(() => new Promise((r) => setTimeout(r, 1600)));
  const afterFeatures = await page.evaluate(() => ({
    scrollY: window.scrollY,
    featuresTop: document.getElementById("features")?.getBoundingClientRect().top,
  }));

  // open early access dialog from nav
  await page.evaluate(() => {
    const button = Array.from(document.querySelectorAll("button")).find(
      (b) => b.textContent?.trim().startsWith("Get Nudgey"),
    );
    button?.click();
  });
  await page.evaluate(() => new Promise((r) => setTimeout(r, 500)));
  const dialogState = await page.evaluate(() => {
    const dialog = document.querySelector("dialog");
    return {
      open: dialog?.open ?? false,
      label: dialog?.getAttribute("aria-labelledby"),
      heading: document.getElementById("early-access-title")?.textContent,
      activeElement: document.activeElement?.tagName,
      mailto: dialog?.querySelector('a[href^="mailto:"]')?.getAttribute("href")?.slice(0, 80),
    };
  });
  await page.screenshot({ path: `${outDir}/qa-dialog.png` });

  await page.keyboard.press("Escape");
  await page.evaluate(() => new Promise((r) => setTimeout(r, 300)));
  const dialogClosed = await page.evaluate(() => document.querySelector("dialog")?.open ?? false);

  // FAQ
  await page.evaluate(() => {
    const btn = document.getElementById("faq-question-1");
    btn?.click();
  });
  await page.evaluate(() => new Promise((r) => setTimeout(r, 450)));
  const faqState = await page.evaluate(() => ({
    q1Expanded: document.getElementById("faq-question-1")?.getAttribute("aria-expanded"),
    q0Expanded: document.getElementById("faq-question-0")?.getAttribute("aria-expanded"),
    answerVisible: Boolean(document.getElementById("faq-answer-1")),
  }));

  // warm page + broken images
  const total = await page.evaluate(() => document.documentElement.scrollHeight);
  for (let y = 0; y < total; y += 700) {
    await page.evaluate((top) => window.scrollTo({ top, behavior: "instant" }), y);
    await page.evaluate(() => new Promise((r) => setTimeout(r, 60)));
  }
  const brokenImages = await page.evaluate(() =>
    Array.from(document.images)
      .filter((img) => img.complete && img.naturalWidth === 0)
      .map((img) => img.currentSrc || img.src),
  );
  const h1 = await page.evaluate(() => document.querySelector("h1")?.textContent?.trim());

  results.desktop = {
    consoleErrors,
    pageErrors,
    failedRequests,
    afterFeatures,
    dialogState,
    dialogClosed,
    faqState,
    brokenImages,
    h1,
  };
  await page.close();
}

// Mobile menu
{
  const page = await browser.newPage();
  const consoleErrors = [];
  const pageErrors = [];
  page.on("console", (msg) => {
    if (msg.type() === "error") consoleErrors.push(msg.text());
  });
  page.on("pageerror", (error) => pageErrors.push(String(error)));

  await page.setViewport({ width: 390, height: 844, deviceScaleFactor: 2, isMobile: true, hasTouch: true });
  await page.goto("http://localhost:3000", { waitUntil: "networkidle0" });
  await page.evaluate(() => new Promise((r) => setTimeout(r, 900)));

  await page.evaluate(() => {
    const button = document.querySelector('button[aria-controls="mobile-menu"]');
    button?.dispatchEvent(new MouseEvent("click", { bubbles: true }));
  });
  await page.evaluate(() => new Promise((r) => setTimeout(r, 700)));
  const menuState = await page.evaluate(() => ({
    expanded: document
      .querySelector('button[aria-controls="mobile-menu"]')
      ?.getAttribute("aria-expanded"),
    menu: Boolean(document.getElementById("mobile-menu")),
    bodyOverflow: document.body.style.overflow,
    activeElement: document.activeElement?.textContent?.trim().slice(0, 30),
  }));
  await page.screenshot({ path: `${outDir}/qa-mobile-menu.png` });

  await page.evaluate(() => {
    const link = Array.from(document.querySelectorAll("#mobile-menu a")).find(
      (a) => a.textContent?.trim() === "Features",
    );
    link?.click();
  });
  await page.evaluate(() => new Promise((r) => setTimeout(r, 1700)));
  const afterMenuLink = await page.evaluate(() => ({
    menuGone: !document.getElementById("mobile-menu"),
    scrollY: window.scrollY,
    featuresTop: document.getElementById("features")?.getBoundingClientRect().top,
    bodyOverflow: document.body.style.overflow,
  }));

  results.mobile = { consoleErrors, pageErrors, menuState, afterMenuLink };
  await page.close();
}

await browser.close();
console.log(JSON.stringify(results, null, 2));
