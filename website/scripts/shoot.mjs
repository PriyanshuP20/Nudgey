import puppeteer from "puppeteer-core";
import fs from "node:fs/promises";

const chrome = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
const outDir = "/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/nudgey-shots";
await fs.mkdir(outDir, { recursive: true });

const mode = process.argv[2] ?? "desktop";
const isMobile = mode === "mobile";

const browser = await puppeteer.launch({
  executablePath: chrome,
  headless: true,
  args: [
    "--hide-scrollbars",
    "--force-color-profile=srgb",
    "--disable-lcd-text",
    isMobile ? "--window-size=390,844" : "--window-size=1440,900",
  ],
});

const page = await browser.newPage();
await page.setViewport(
  isMobile
    ? { width: 390, height: 844, deviceScaleFactor: 2, isMobile: true, hasTouch: true }
    : { width: 1440, height: 900, deviceScaleFactor: 1 },
);

await page.goto("http://localhost:3000", { waitUntil: "networkidle0" });
await page.evaluate(() => new Promise((r) => setTimeout(r, 500)));

// Warm every section so lazy images and reveal animations have run.
const totalHeight = await page.evaluate(() => document.documentElement.scrollHeight);
for (let y = 0; y < totalHeight; y += isMobile ? 650 : 750) {
  await page.evaluate((top) => window.scrollTo({ top, behavior: "instant" }), y);
  await page.evaluate(() => new Promise((r) => setTimeout(r, 80)));
}
await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
await page.evaluate(() => new Promise((r) => setTimeout(r, 1000)));

const metrics = await page.evaluate(() => ({
  scrollWidth: document.documentElement.scrollWidth,
  clientWidth: document.documentElement.clientWidth,
  scrollHeight: document.documentElement.scrollHeight,
  viewport: window.innerHeight,
}));

const viewportSections = ["top", "problem", "approach", "features", "how-it-works", "benefits", "faq", "get-started"];
const shots = {};

for (const id of viewportSections) {
  await page.evaluate((sectionId) => {
    const el = document.getElementById(sectionId);
    if (el) {
      const y = el.getBoundingClientRect().top + window.scrollY;
      window.scrollTo({ top: Math.max(0, y - 40), behavior: "instant" });
    }
  }, id);
  await page.evaluate(() => new Promise((r) => setTimeout(r, 800)));
  const path = `${outDir}/${mode}-${id}.png`;
  await page.screenshot({ path });
  shots[id] = path;
}

const elementSections = isMobile
  ? ["problem", "approach", "feature-focus", "feature-activities", "benefits", "get-started"]
  : ["problem", "approach", "feature-focus", "feature-activities", "feature-missions", "feature-progress", "feature-nudges", "how-it-works", "benefits", "faq", "get-started"];

for (const id of elementSections) {
  const handle = await page.$(`#${id}`);
  if (!handle) continue;
  await page.evaluate((sectionId) => {
    const el = document.getElementById(sectionId);
    if (el) {
      const y = el.getBoundingClientRect().top + window.scrollY;
      window.scrollTo({ top: Math.max(0, y - 10), behavior: "instant" });
    }
  }, id);
  await page.evaluate(() => new Promise((r) => setTimeout(r, 500)));
  const path = `${outDir}/${mode}-section-${id}.png`;
  await handle.screenshot({ path });
  shots[`section-${id}`] = path;
}

const footer = await page.$("footer");
if (footer) {
  await page.evaluate(() => window.scrollTo({ top: document.documentElement.scrollHeight, behavior: "instant" }));
  await page.evaluate(() => new Promise((r) => setTimeout(r, 500)));
  const path = `${outDir}/${mode}-footer.png`;
  await footer.screenshot({ path });
  shots.footer = path;
}

const brokenImages = await page.evaluate(() =>
  Array.from(document.querySelectorAll("img"))
    .filter((img) => img.complete && img.naturalWidth === 0)
    .map((img) => img.currentSrc || img.src),
);

await browser.close();
console.log(JSON.stringify({ mode, metrics, shots, brokenImages }, null, 2));
