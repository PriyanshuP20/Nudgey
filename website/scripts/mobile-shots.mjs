import puppeteer from "puppeteer-core";
import fs from "node:fs/promises";

const chrome = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
const outDir = "/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/nudgey-shots";
await fs.mkdir(outDir, { recursive: true });

const browser = await puppeteer.launch({
  executablePath: chrome,
  headless: true,
  args: ["--hide-scrollbars", "--force-color-profile=srgb", "--disable-lcd-text"],
});
const page = await browser.newPage();
await page.setViewport({ width: 390, height: 844, deviceScaleFactor: 2, isMobile: true, hasTouch: true });
await page.goto("http://localhost:3000", { waitUntil: "domcontentloaded" });
await page.evaluate(() => new Promise((r) => setTimeout(r, 1800)));

const metrics = await page.evaluate(() => ({
  scrollWidth: document.documentElement.scrollWidth,
  clientWidth: document.documentElement.clientWidth,
  scrollHeight: document.documentElement.scrollHeight,
  viewport: window.innerHeight,
}));
console.log("metrics", JSON.stringify(metrics));

const totalHeight = await page.evaluate(() => document.documentElement.scrollHeight);
for (let y = 0; y < totalHeight; y += 600) {
  await page.evaluate((top) => window.scrollTo({ top, behavior: "instant" }), y);
  await page.evaluate(() => new Promise((r) => setTimeout(r, 60)));
}
await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
await page.evaluate(() => new Promise((r) => setTimeout(r, 800)));

const targets = [
  ["top", "top"],
  ["problem", "problem"],
  ["approach", "approach"],
  ["features", "features"],
  ["focus", "feature-focus"],
  ["activities", "feature-activities"],
  ["missions", "feature-missions"],
  ["progress", "feature-progress"],
  ["nudges", "feature-nudges"],
  ["how", "how-it-works"],
  ["benefits", "benefits"],
  ["faq", "faq"],
  ["cta", "get-started"],
];

const shots = {};
for (const [name, id] of targets) {
  console.log("shot", name);
  await page.evaluate((sectionId) => {
    const el = document.getElementById(sectionId);
    if (el) {
      const y = el.getBoundingClientRect().top + window.scrollY;
      window.scrollTo({ top: Math.max(0, y - 20), behavior: "instant" });
    }
  }, id);
  await page.evaluate(() => new Promise((r) => setTimeout(r, 650)));
  const path = `${outDir}/mobile-${name}.png`;
  await page.screenshot({ path });
  shots[name] = path;
}

await page.evaluate(() => window.scrollTo({ top: document.documentElement.scrollHeight, behavior: "instant" }));
await page.evaluate(() => new Promise((r) => setTimeout(r, 700)));
const footerPath = `${outDir}/mobile-footer.png`;
await page.screenshot({ path: footerPath });
shots.footer = footerPath;

// Horizontal overflow offenders by right edge.
const overflow = await page.evaluate(() => {
  return Array.from(document.querySelectorAll("body *"))
    .map((el) => {
      const rect = el.getBoundingClientRect();
      return { tag: el.tagName, cls: String(el.className).slice(0, 80), left: rect.left, right: rect.right };
    })
    .filter((item) => item.right > window.innerWidth + 2 || item.left < -2)
    .slice(0, 20);
});

await browser.close();
console.log(JSON.stringify({ metrics, shots, overflow }, null, 2));
