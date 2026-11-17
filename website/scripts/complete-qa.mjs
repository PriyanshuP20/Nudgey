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

// --------------------------------------------------------- history behavior
{
  const page = await browser.newPage();
  const warnings = [];
  const errors = [];
  page.on("console", (message) => {
    if (message.type() === "warning") warnings.push(message.text());
    if (message.type() === "error") errors.push(message.text());
  });
  page.on("pageerror", (error) => errors.push(String(error)));
  await page.setViewport({ width: 1440, height: 900 });
  await page.goto(BASE, { waitUntil: "networkidle0" });
  await sleep(700);

  await page.click('nav[aria-label="Primary"] a[href="#features"]');
  await sleep(1700);
  const afterFeatures = await page.evaluate(() => ({
    hash: location.hash,
    top: Math.round(document.getElementById("features")?.getBoundingClientRect().top ?? -1),
  }));

  await page.click('nav[aria-label="Primary"] a[href="#benefits"]');
  await sleep(1900);
  const afterBenefits = await page.evaluate(() => ({
    hash: location.hash,
    top: Math.round(document.getElementById("benefits")?.getBoundingClientRect().top ?? -1),
  }));

  await page.goBack({ waitUntil: "domcontentloaded" }).catch(() => null);
  await sleep(900);
  const afterBack = await page.evaluate(() => ({
    hash: location.hash,
    top: Math.round(document.getElementById("features")?.getBoundingClientRect().top ?? -1),
  }));

  await page.goForward({ waitUntil: "domcontentloaded" }).catch(() => null);
  await sleep(900);
  const afterForward = await page.evaluate(() => ({
    hash: location.hash,
    top: Math.round(document.getElementById("benefits")?.getBoundingClientRect().top ?? -1),
  }));

  result.history = { afterFeatures, afterBenefits, afterBack, afterForward };
  result.console = {
    warnings,
    errors: errors.filter((text) => !text.includes("favicon")),
  };
  await page.close();
}

// ------------------------------------------------------------ mobile touch
{
  const page = await browser.newPage();
  await page.setViewport({
    width: 390,
    height: 844,
    deviceScaleFactor: 2,
    isMobile: true,
    hasTouch: true,
  });
  await page.goto(BASE, { waitUntil: "networkidle0" });
  await sleep(700);

  await page.tap('button[aria-controls="mobile-menu"]');
  await sleep(500);
  const opened = await page.evaluate(() => ({
    open: Boolean(document.getElementById("mobile-menu")),
    overflow: document.body.style.overflow,
  }));

  const featuresLink = await page.evaluateHandle(() =>
    [...document.querySelectorAll("#mobile-menu a")].find(
      (anchor) => anchor.textContent?.trim() === "Features",
    ),
  );
  await featuresLink.asElement()?.tap();
  await sleep(2000);
  const afterFeaturesTap = await page.evaluate(() => ({
    hash: location.hash,
    menuClosed: !document.getElementById("mobile-menu"),
    top: Math.round(document.getElementById("features")?.getBoundingClientRect().top ?? -1),
  }));

  await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
  await sleep(500);
  const cta = await page.evaluateHandle(() =>
    [...document.querySelectorAll("main a")].find(
      (anchor) => anchor.textContent?.trim().startsWith("Explore Nudgey"),
    ),
  );
  await cta.asElement()?.tap();
  await sleep(2200);
  const afterCtaTap = await page.evaluate(() => ({
    hash: location.hash,
    top: Math.round(document.getElementById("features")?.getBoundingClientRect().top ?? -1),
  }));

  result.touch = { opened, afterFeaturesTap, afterCtaTap };
  await page.screenshot({ path: `${OUT}/touch-final.png` });
  await page.close();
}

// -------------------------------------------------------------- 404 mobile
{
  const page = await browser.newPage();
  await page.setViewport({
    width: 390,
    height: 844,
    deviceScaleFactor: 2,
    isMobile: true,
    hasTouch: true,
  });
  const response = await page.goto(BASE + "/missing-page", {
    waitUntil: "networkidle0",
  });
  await sleep(500);
  result.mobile404 = await page.evaluate(() => ({
    statusTitle: document.title,
    h1: document.querySelector("h1")?.textContent?.trim(),
    scrollWidth: document.documentElement.scrollWidth,
    clientWidth: document.documentElement.clientWidth,
    homeLink: document.querySelector('main a[href="/"]')?.getAttribute("href"),
    productLink: document
      .querySelector('main a[href="/#features"]')
      ?.getAttribute("href"),
    menuToggleVisible:
      (document.querySelector('button[aria-controls="mobile-menu"]')?.getBoundingClientRect()
        .width ?? 0) > 0,
  }));
  result.mobile404.httpStatus = response?.status();
  await page.screenshot({ path: `${OUT}/mobile-404.png` });
  await page.close();
}

// ------------------------------------------------------- headers / metadata
{
  const response = await fetch(BASE, {
    redirect: "follow",
    headers: { "accept-encoding": "br, gzip" },
  });
  result.headers = {
    status: response.status,
    encoding: response.headers.get("content-encoding"),
    cache: response.headers.get("cache-control"),
    hsts: response.headers.get("strict-transport-security"),
    frame: response.headers.get("x-frame-options"),
    referrer: response.headers.get("referrer-policy"),
    permissions: response.headers.get("permissions-policy"),
  };
  const html = await response.text();
  result.metadata = {
    lang: /<html[^>]*lang="([^"]+)"/.exec(html)?.[1],
    viewport: /<meta name="viewport" content="([^"]+)"/.exec(html)?.[1],
    title: /<title>([^<]+)<\/title>/.exec(html)?.[1],
    canonical: /<link rel="canonical" href="([^"]+)"/.exec(html)?.[1],
    ogImage: /<meta property="og:image" content="([^"]+)"/.exec(html)?.[1],
    twitterCard: /<meta name="twitter:card" content="([^"]+)"/.exec(html)?.[1],
    manifest: /<link rel="manifest" href="([^"]+)"/.exec(html)?.[1],
  };
}

console.log(JSON.stringify(result, null, 2));
await browser.close();
