import puppeteer from "puppeteer-core";
import fs from "node:fs/promises";

const BASE = "https://nudgey-littlebridge.web.app";
const OUT = "/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/nudgey-qa";
await fs.mkdir(OUT, { recursive: true });

const chrome = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
const browser = await puppeteer.launch({
  executablePath: chrome,
  headless: true,
  args: ["--hide-scrollbars", "--force-color-profile=srgb"],
});
const context = browser.defaultBrowserContext();
await context.overridePermissions(BASE, ["clipboard-read", "clipboard-write"]);

const report = {
  base: BASE,
  startedAt: new Date().toISOString(),
  consoleErrors: [],
  pageErrors: [],
  failedRequests: [],
  checks: {},
  pages: {},
};

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

function watch(page, label) {
  page.on("console", (message) => {
    if (message.type() === "error") {
      report.consoleErrors.push({ page: label, text: message.text() });
    }
  });
  page.on("pageerror", (error) => {
    report.pageErrors.push({ page: label, text: String(error) });
  });
  page.on("requestfailed", (request) => {
    report.failedRequests.push({
      page: label,
      url: request.url(),
      reason: request.failure()?.errorText,
    });
  });
}

async function waitForScrollToSettle(page, maxMs = 7000) {
  const start = Date.now();
  let last = -1;
  let stable = 0;
  while (Date.now() - start < maxMs) {
    const current = await page.evaluate(() => window.scrollY);
    if (Math.abs(current - last) < 1) stable += 1;
    else stable = 0;
    last = current;
    if (stable >= 4) break;
    await sleep(120);
  }
  return last;
}

async function resetScroll(page) {
  await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
  await sleep(350);
}

async function clickVisibleByText(page, selector, text) {
  const handles = await page.$$(selector);
  for (const handle of handles) {
    const matches = await handle.evaluate(
      (element, wanted) => {
        const rect = element.getBoundingClientRect();
        return (
          rect.width > 0 &&
          rect.height > 0 &&
          element.textContent?.trim().startsWith(wanted)
        );
      },
      text,
    );
    if (matches) {
      await handle.click();
      return true;
    }
  }
  return false;
}

async function getDialogState(page) {
  return page.evaluate(() => {
    const dialog = document.querySelector("dialog");
    const active = document.activeElement;
    return {
      open: dialog?.open ?? false,
      heading: document.getElementById("early-access-title")?.textContent?.trim(),
      mailto: dialog
        ?.querySelector('a[href^="mailto:"]')
        ?.getAttribute("href"),
      activeTag: active?.tagName,
      activeLabel: active?.getAttribute("aria-label") ?? active?.textContent?.trim().slice(0, 50),
      activeInsideDialog: dialog ? dialog.contains(active) : false,
    };
  });
}

async function openDialogFromHeader(page) {
  await clickVisibleByText(page, "header button", "Get Nudgey");
  await sleep(500);
}

// ---------------------------------------------------------------- desktop page
const page = await browser.newPage();
watch(page, "desktop");
await page.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
const homeResponse = await page.goto(BASE + "/", { waitUntil: "networkidle0" });
await sleep(900);
report.pages.homeStatus = homeResponse?.status();

report.pages.metadata = await page.evaluate(() => {
  const meta = (selector) => document.querySelector(selector)?.getAttribute("content");
  const jsonLd = document.querySelector('script[type="application/ld+json"]');
  return {
    title: document.title,
    description: meta('meta[name="description"]'),
    canonical: document.querySelector('link[rel="canonical"]')?.getAttribute("href"),
    ogTitle: meta('meta[property="og:title"]'),
    ogImage: meta('meta[property="og:image"]'),
    twitterCard: meta('meta[name="twitter:card"]'),
    manifest: document.querySelector('link[rel="manifest"]')?.getAttribute("href"),
    themeColor: meta('meta[name="theme-color"]'),
    h1: document.querySelector("h1")?.getAttribute("aria-label"),
    sectionCount: document.querySelectorAll("main section").length,
    jsonLd: jsonLd ? JSON.parse(jsonLd.textContent) : null,
  };
});

const inventory = await page.evaluate(() => {
  const anchors = [...document.querySelectorAll("a[href]")].map((anchor) => {
    const rect = anchor.getBoundingClientRect();
    return {
      text: anchor.textContent?.replace(/\s+/g, " ").trim(),
      href: anchor.getAttribute("href"),
      visible: rect.width > 0 && rect.height > 0,
      target: anchor.getAttribute("target"),
    };
  });
  const buttons = [...document.querySelectorAll("button")].map((button) => {
    const rect = button.getBoundingClientRect();
    return {
      text: button.textContent?.replace(/\s+/g, " ").trim(),
      ariaLabel: button.getAttribute("aria-label"),
      visible: rect.width > 0 && rect.height > 0,
    };
  });
  const ids = [...document.querySelectorAll("[id]")].map((element) => element.id);
  const duplicates = [...new Set(ids.filter((id, index) => ids.indexOf(id) !== index))];
  return { anchors, buttons, duplicates };
});

report.pages.inventory = {
  anchorCount: inventory.anchors.length,
  visibleAnchorCount: inventory.anchors.filter((anchor) => anchor.visible).length,
  buttonCount: inventory.buttons.length,
  duplicateIds: inventory.duplicates,
  emptyLinks: inventory.anchors.filter((anchor) => !anchor.href),
  hashOnlyLinks: inventory.anchors.filter((anchor) => anchor.href === "#"),
};

// Validate all external and mailto links without leaving the page.
const hrefs = [...new Set(inventory.anchors.map((anchor) => anchor.href))];
report.pages.hrefCategories = {
  internal: hrefs.filter((href) => href?.startsWith("#")),
  external: hrefs.filter((href) => /^https?:\/\//.test(href ?? "")),
  mailto: hrefs.filter((href) => href?.startsWith("mailto:")),
  other: hrefs.filter(
    (href) =>
      !href?.startsWith("#") &&
      !href?.startsWith("mailto:") &&
      !/^https?:\/\//.test(href ?? ""),
  ),
};

const externalResults = [];
for (const url of report.pages.hrefCategories.external) {
  try {
    const response = await fetch(url, {
      redirect: "follow",
      headers: { "user-agent": "Mozilla/5.0 (Nudgey QA)" },
    });
    externalResults.push({ url, status: response.status, finalUrl: response.url });
  } catch (error) {
    externalResults.push({ url, error: String(error) });
  }
}
report.pages.externalLinks = externalResults;

report.pages.mailtoLinks = report.pages.hrefCategories.mailto.map((href) => {
  const decoded = decodeURIComponent(href);
  return {
    href,
    address: decoded.replace(/^mailto:/, "").split("?")[0],
    valid: /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(
      decoded.replace(/^mailto:/, "").split("?")[0],
    ),
  };
});

// Test every unique internal anchor target by clicking a visible link.
const internalHrefs = report.pages.hrefCategories.internal.filter(
  (href) => href !== "#main",
);
const anchorResults = [];
for (const href of internalHrefs) {
  await resetScroll(page);
  const clicked = await page.evaluate((targetHref) => {
    const candidates = [...document.querySelectorAll("a[href]")].filter(
      (anchor) => anchor.getAttribute("href") === targetHref,
    );
    const visible = candidates.find((anchor) => {
      const rect = anchor.getBoundingClientRect();
      return rect.width > 0 && rect.height > 0;
    });
    if (!visible) return false;
    visible.click();
    return true;
  }, href);

  if (!clicked) {
    anchorResults.push({ href, clicked: false, error: "No visible link" });
    continue;
  }

  await waitForScrollToSettle(page);
  await sleep(150);
  const result = await page.evaluate((targetHref) => {
    const id = targetHref.slice(1);
    const target = document.getElementById(id);
    const top = target?.getBoundingClientRect().top;
    const current = document.querySelector(`nav[aria-label="Primary"] a[aria-current="location"]`);
    const progress = document.querySelector("[data-scroll-progress]");
    return {
      hash: window.location.hash,
      scrollY: Math.round(window.scrollY),
      targetTop: top === undefined ? null : Math.round(top),
      targetExists: Boolean(target),
      activeNav: current?.getAttribute("href") ?? null,
      progressWidth: progress?.getBoundingClientRect().width ?? null,
    };
  }, href);

  anchorResults.push({
    href,
    clicked: true,
    ...result,
    topWithinExpectedRange:
      href === "#top"
        ? result.scrollY === 0
        : result.targetTop !== null &&
          Math.abs(result.targetTop - 96) <= 20,
    hashUpdated: result.hash === href,
  });
}
report.pages.anchorResults = anchorResults;

// Nav active state in both directions.
await resetScroll(page);
await page.evaluate(() => {
  const target = document.getElementById("features");
  window.scrollTo({ top: target.getBoundingClientRect().top + window.scrollY - 96, behavior: "instant" });
});
await sleep(800);
report.checks.activeNavAtFeatures = await page.evaluate(() => ({
  current: document
    .querySelector('nav[aria-label="Primary"] a[aria-current="location"]')
    ?.getAttribute("href"),
  pillCount: document.querySelectorAll('nav[aria-label="Primary"] .rounded-full').length,
}));
await page.evaluate(() => {
  const target = document.getElementById("faq");
  window.scrollTo({ top: target.getBoundingClientRect().top + window.scrollY - 96, behavior: "instant" });
});
await sleep(800);
report.checks.activeNavAtFaq = await page.evaluate(() => ({
  current: document
    .querySelector('nav[aria-label="Primary"] a[aria-current="location"]')
    ?.getAttribute("href"),
}));
await resetScroll(page);
await sleep(1100);

// Top progress bar should start empty.
report.checks.progressAtTop = await page.evaluate(() => {
  const progress = document.querySelector("[data-scroll-progress]");
  return {
    width: progress?.getBoundingClientRect().width,
    transform: progress ? getComputedStyle(progress).transform : null,
    scrollY: window.scrollY,
  };
});

// Glass toolbar actual computed effect.
report.checks.glassAtTop = await page.evaluate(() => {
  const bar = document.querySelector(".liquid-toolbar");
  const style = bar ? getComputedStyle(bar) : null;
  return style
    ? {
        backdropFilter: style.backdropFilter,
        borderRadius: style.borderRadius,
        backgroundColor: style.backgroundColor,
        dataScrolled: bar.getAttribute("data-scrolled"),
      }
    : null;
});

// Header CTA dialog: open, backdrop close, Escape close, copy email, close button.
await openDialogFromHeader(page);
report.checks.dialogOpened = await getDialogState(page);
await page.screenshot({ path: `${OUT}/desktop-dialog.png` });

const focusTrap = [];
for (let i = 0; i < 8; i += 1) {
  await page.keyboard.press("Tab");
  focusTrap.push(await getDialogState(page));
}
report.checks.dialogFocusTrap = focusTrap.every((state) => state.activeInsideDialog);

await page.mouse.click(30, 300);
await sleep(400);
report.checks.dialogBackdropClosed = !(await getDialogState(page)).open;

await openDialogFromHeader(page);
await page.keyboard.press("Escape");
await sleep(400);
report.checks.dialogEscapeClosed = !(await getDialogState(page)).open;

await openDialogFromHeader(page);
await clickVisibleByText(page, "dialog button", "Copy email");
await sleep(500);
report.checks.copyEmail = await page.evaluate(async () => {
  let clipboardText = "";
  try {
    clipboardText = await navigator.clipboard.readText();
  } catch {
    clipboardText = "";
  }
  const button = [...document.querySelectorAll("dialog button")].find((item) =>
    item.textContent?.trim().startsWith("Copied"),
  );
  const status = document.querySelector('dialog [role="status"]')?.textContent?.trim();
  return {
    clipboardText,
    buttonLabel: button?.textContent?.trim() ?? null,
    status,
    okay:
      /@/.test(clipboardText) ||
      Boolean(button) ||
      status?.toLowerCase().includes("copied"),
  };
});
await page.evaluate(() => document.querySelector('[aria-label="Close early access dialog"]')?.click());
await sleep(300);
report.checks.dialogCloseButton = !(await getDialogState(page)).open;

// Final CTA opens the dialog.
await page.evaluate(() => {
  const target = document.getElementById("get-started");
  window.scrollTo({ top: target.getBoundingClientRect().top + window.scrollY - 20, behavior: "instant" });
});
await sleep(500);
await clickVisibleByText(page, "main button", "Get started with Nudgey");
await sleep(400);
report.checks.finalCtaDialog = (await getDialogState(page)).open;
await page.keyboard.press("Escape");
await sleep(300);

// Approach tabs, including keyboard arrows.
await page.evaluate(() => {
  const target = document.getElementById("approach");
  window.scrollTo({ top: target.getBoundingClientRect().top + window.scrollY - 20, behavior: "instant" });
});
await sleep(500);
const tabResults = [];
for (const tab of await page.$$('[role="tab"]')) {
  await tab.click();
  await sleep(800);
  tabResults.push(
    await page.evaluate(() => {
      const selected = document.querySelector('[role="tab"][aria-selected="true"]');
      const panel = document.getElementById("approach-panel");
      return {
        selected: selected?.id,
        panelLabel: panel?.getAttribute("aria-labelledby"),
        imageAlt: panel
          ?.querySelector('img[alt]:not([alt=""])')
          ?.getAttribute("alt"),
      };
    }),
  );
}
await page.focus('[role="tab"][aria-selected="true"]');
await page.keyboard.press("ArrowRight");
await sleep(300);
tabResults.push({
  keyboardArrow: await page.evaluate(() => ({
    selected: document.querySelector('[role="tab"][aria-selected="true"]')?.id,
    panelLabel: document.getElementById("approach-panel")?.getAttribute("aria-labelledby"),
  })),
});
report.checks.approachTabs = tabResults;

// FAQ: every item expands and collapses.
await page.evaluate(() => {
  const target = document.getElementById("faq");
  window.scrollTo({ top: target.getBoundingClientRect().top + window.scrollY - 20, behavior: "instant" });
});
await sleep(500);
const faqResults = [];
// Close the initially open item so every item can be tested from a clean state.
await page.evaluate(() => {
  const expanded = document.querySelector('[id^="faq-question-"][aria-expanded="true"]');
  expanded?.click();
});
await sleep(700);
for (let i = 0; i < 6; i += 1) {
  await page.click(`#faq-question-${i}`);
  await sleep(650);
  const opened = await page.evaluate((index) => {
    const button = document.getElementById(`faq-question-${index}`);
    return {
      question: index,
      expanded: button?.getAttribute("aria-expanded"),
      answerVisible: Boolean(document.getElementById(`faq-answer-${index}`)),
      openCount: document.querySelectorAll('[id^="faq-answer-"]').length,
    };
  }, i);
  await page.click(`#faq-question-${i}`);
  await sleep(650);
  const closed = await page.evaluate((index) => ({
    expanded: document
      .getElementById(`faq-question-${index}`)
      ?.getAttribute("aria-expanded"),
    answerVisible: Boolean(document.getElementById(`faq-answer-${index}`)),
    openCount: document.querySelectorAll('[id^="faq-answer-"]').length,
  }), i);
  faqResults.push({ ...opened, close: closed });
}
// Keyboard toggle check.
await page.focus("#faq-question-0");
await page.keyboard.press("Enter");
await sleep(650);
faqResults.push({
  keyboard: await page.evaluate(() => ({
    expanded: document.getElementById("faq-question-0")?.getAttribute("aria-expanded"),
    answerVisible: Boolean(document.getElementById("faq-answer-0")),
  })),
});
report.checks.faq = faqResults;

// Skip link keyboard behavior on a fresh document.
const skipPage = await browser.newPage();
watch(skipPage, "skip-link");
await skipPage.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
await skipPage.goto(BASE + "/", { waitUntil: "networkidle0" });
await sleep(600);
await skipPage.keyboard.press("Tab");
const skipFirst = await skipPage.evaluate(() => ({
  text: document.activeElement?.textContent?.trim(),
  href: document.activeElement?.getAttribute("href"),
}));
await skipPage.keyboard.press("Enter");
await sleep(400);
const skipAfter = await skipPage.evaluate(() => ({
  activeId: document.activeElement?.id,
  hash: window.location.hash,
}));
report.checks.skipLink = { skipFirst, skipAfter };
await skipPage.close();

// Trigger lazy image loads and check every image.
await page.evaluate(() => {
  const height = document.documentElement.scrollHeight;
  for (let y = 0; y < height; y += 700) window.scrollTo(0, y);
  window.scrollTo(0, 0);
});
await sleep(1200);
report.checks.brokenImages = await page.evaluate(() =>
  [...document.images]
    .filter((image) => image.complete && image.naturalWidth === 0)
    .map((image) => image.currentSrc || image.src),
);
report.checks.imageCount = await page.evaluate(() => document.images.length);

// Header glass on a scrolled page.
await page.evaluate(() => window.scrollTo({ top: 600, behavior: "instant" }));
await sleep(700);
report.checks.glassScrolled = await page.evaluate(() => {
  const bar = document.querySelector(".liquid-toolbar");
  const style = bar ? getComputedStyle(bar) : null;
  return style
    ? {
        backdropFilter: style.backdropFilter,
        dataScrolled: bar.getAttribute("data-scrolled"),
      }
    : null;
});

// ---------------------------------------------------------------- mobile page
const mobile = await browser.newPage();
watch(mobile, "mobile");
await mobile.setViewport({ width: 390, height: 844, deviceScaleFactor: 2, isMobile: true, hasTouch: true });
await mobile.goto(BASE + "/", { waitUntil: "networkidle0" });
await sleep(1000);

report.checks.mobileInitial = await mobile.evaluate(() => ({
  scrollWidth: document.documentElement.scrollWidth,
  clientWidth: document.documentElement.clientWidth,
  bar: document.querySelector(".liquid-toolbar")?.getBoundingClientRect().toJSON(),
  menuButton: document
    .querySelector('button[aria-controls="mobile-menu"]')
    ?.getBoundingClientRect()
    .toJSON(),
  desktopNavVisible:
    (document.querySelector('nav[aria-label="Primary"]')?.getBoundingClientRect().width ?? 0) > 0,
}));

await mobile.click('button[aria-controls="mobile-menu"]');
await sleep(650);
report.checks.mobileMenuOpen = await mobile.evaluate(() => ({
  expanded: document
    .querySelector('button[aria-controls="mobile-menu"]')
    ?.getAttribute("aria-expanded"),
  menuExists: Boolean(document.getElementById("mobile-menu")),
  bodyOverflow: document.body.style.overflow,
  activeRole: document.activeElement?.getAttribute("role"),
  activeLabel: document.activeElement?.getAttribute("aria-label"),
  viewportOverflow:
    document.documentElement.scrollWidth > document.documentElement.clientWidth,
  links: [...document.querySelectorAll("#mobile-menu a[href]")].map((anchor) => ({
    text: anchor.textContent?.replace(/\s+/g, " ").trim(),
    href: anchor.getAttribute("href"),
  })),
}));
await mobile.screenshot({ path: `${OUT}/mobile-menu.png` });

// Keyboard focus should remain in the menu.
await mobile.keyboard.press("Tab");
const menuFirstTab = await mobile.evaluate(() => ({
  text: document.activeElement?.textContent?.replace(/\s+/g, " ").trim(),
  insideMenu: Boolean(document.activeElement?.closest("#mobile-menu")),
}));
report.checks.mobileMenuFirstTab = menuFirstTab;

// Walk the full mobile menu focus cycle while the menu is still open.
const mobileFocusCycle = [];
for (let index = 0; index < 6; index += 1) {
  await mobile.keyboard.press("Tab");
  mobileFocusCycle.push(
    await mobile.evaluate(() => ({
      insideMenu: Boolean(document.activeElement?.closest("#mobile-menu")),
      controlsMenu:
        document.activeElement?.getAttribute("aria-controls") === "mobile-menu",
    })),
  );
}
report.checks.mobileMenuFocusCycle = mobileFocusCycle;

await mobile.keyboard.press("Escape");
await sleep(450);
report.checks.mobileMenuEscape = await mobile.evaluate(() => ({
  menuExists: Boolean(document.getElementById("mobile-menu")),
  bodyOverflow: document.body.style.overflow,
  activeControlsMenu: document.activeElement?.getAttribute("aria-controls") === "mobile-menu",
}));

// Every mobile nav link works.
const mobileNavResults = [];
for (const label of ["Features", "Themes", "How it works", "Benefits", "FAQ"]) {
  await mobile.click('button[aria-controls="mobile-menu"]');
  await sleep(400);
  const link = await mobile.evaluateHandle((wanted) => {
    return [...document.querySelectorAll("#mobile-menu a")].find(
      (anchor) => anchor.textContent?.trim() === wanted,
    );
  }, label);
  const element = link.asElement();
  if (element) {
    await element.click();
    await waitForScrollToSettle(mobile);
    mobileNavResults.push(
      await mobile.evaluate((wanted) => {
        const map = {
          Features: "#features",
          Themes: "#themes",
          "How it works": "#how-it-works",
          Benefits: "#benefits",
          FAQ: "#faq",
        };
        const href = map[wanted];
        const target = document.querySelector(href);
        return {
          label: wanted,
          menuClosed: !document.getElementById("mobile-menu"),
          bodyOverflow: document.body.style.overflow,
          hash: window.location.hash,
          targetTop: target ? Math.round(target.getBoundingClientRect().top) : null,
        };
      }, label),
    );
  } else {
    mobileNavResults.push({ label, error: "link not found" });
  }
}
report.checks.mobileNavLinks = mobileNavResults;

// Mobile CTA opens dialog and closes the menu.
await mobile.click('button[aria-controls="mobile-menu"]');
await sleep(400);
await clickVisibleByText(mobile, "#mobile-menu button", "Get Nudgey");
await sleep(450);
report.checks.mobileCtaDialog = {
  dialogOpen: (await getDialogState(mobile)).open,
  menuClosed: await mobile.evaluate(() => !document.getElementById("mobile-menu")),
};
await mobile.keyboard.press("Escape");
await sleep(300);

// Mobile viewport sweep, from the top of the page.
await mobile.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
await sleep(500);
const mobileWidths = [320, 360, 375, 390, 430];
const mobileWidthResults = [];
for (const width of mobileWidths) {
  await mobile.setViewport({ width, height: 844, deviceScaleFactor: 1, isMobile: true, hasTouch: true });
  await sleep(400);
  mobileWidthResults.push(
    await mobile.evaluate((viewportWidth) => {
      const bar = document.querySelector(".liquid-toolbar")?.getBoundingClientRect();
      const menuButton = document
        .querySelector('button[aria-controls="mobile-menu"]')
        ?.getBoundingClientRect();
      return {
        width: viewportWidth,
        scrollWidth: document.documentElement.scrollWidth,
        clientWidth: document.documentElement.clientWidth,
        overflow: document.documentElement.scrollWidth > document.documentElement.clientWidth + 1,
        barRight: bar ? Math.round(bar.right) : null,
        barLeft: bar ? Math.round(bar.left) : null,
        menuButtonRight: menuButton ? Math.round(menuButton.right) : null,
      };
    }, width),
  );
  if (width === 320 || width === 390) {
    await mobile.screenshot({ path: `${OUT}/mobile-${width}.png` });
  }
}
report.checks.mobileWidths = mobileWidthResults;

// Landscape phone layout.
await mobile.setViewport({ width: 844, height: 390, deviceScaleFactor: 1, isMobile: true, hasTouch: true });
await mobile.reload({ waitUntil: "networkidle0" });
await sleep(500);
report.checks.mobileLandscape = await mobile.evaluate(() => ({
  width: window.innerWidth,
  height: window.innerHeight,
  scrollWidth: document.documentElement.scrollWidth,
  clientWidth: document.documentElement.clientWidth,
  overflow: document.documentElement.scrollWidth > document.documentElement.clientWidth + 1,
  menuVisible:
    (document.querySelector('button[aria-controls="mobile-menu"]')?.getBoundingClientRect()
      .width ?? 0) > 0,
}));
await mobile.screenshot({ path: `${OUT}/mobile-landscape.png` });

// ------------------------------------------------------------ responsive page
const responsive = await browser.newPage();
watch(responsive, "responsive");
await responsive.setViewport({ width: 768, height: 900, deviceScaleFactor: 1 });
await responsive.goto(BASE + "/", { waitUntil: "networkidle0" });
await sleep(700);

const widths = [768, 834, 1024, 1180, 1280, 1440, 1920];
const widthResults = [];
for (const width of widths) {
  await responsive.setViewport({ width, height: 900, deviceScaleFactor: 1 });
  await sleep(400);
  widthResults.push(
    await responsive.evaluate((viewportWidth) => {
      const bar = document.querySelector(".liquid-toolbar")?.getBoundingClientRect();
      const logo = document
        .querySelector('header a[href="#top"]')
        ?.getBoundingClientRect();
      const primary = document
        .querySelector('nav[aria-label="Primary"]')
        ?.getBoundingClientRect();
      const menuButton = document
        .querySelector('button[aria-controls="mobile-menu"]')
        ?.getBoundingClientRect();
      const approach = [...document.querySelectorAll("header a")].find(
        (anchor) => anchor.textContent?.trim() === "Our approach",
      )?.getBoundingClientRect();
      const cta = [...document.querySelectorAll("header button")].find(
        (button) => button.textContent?.trim().startsWith("Get Nudgey"),
      )?.getBoundingClientRect();
      const navVisible = (primary?.width ?? 0) > 0;
      return {
        width: viewportWidth,
        scrollWidth: document.documentElement.scrollWidth,
        clientWidth: document.documentElement.clientWidth,
        overflow: document.documentElement.scrollWidth > document.documentElement.clientWidth + 1,
        barLeft: bar ? Math.round(bar.left) : null,
        barRight: bar ? Math.round(bar.right) : null,
        navVisible,
        menuVisible: (menuButton?.width ?? 0) > 0,
        navOverlap:
          navVisible && primary && cta
            ? primary.right > cta.left
            : false,
        logoNavOverlap:
          navVisible && logo && primary ? logo.right > primary.left : false,
        navApproachOverlap:
          navVisible && primary && approach ? primary.right > approach.left : false,
      };
    }, width),
  );
  if ([768, 1024, 1440, 1920].includes(width)) {
    await responsive.screenshot({ path: `${OUT}/desktop-${width}.png` });
  }
}
report.checks.desktopWidths = widthResults;

// Tablet-only CTA opens the same dialog.
await responsive.setViewport({ width: 768, height: 900, deviceScaleFactor: 1 });
await sleep(350);
await clickVisibleByText(responsive, "header button", "Get Nudgey");
await sleep(450);
report.checks.tabletCtaDialog = (await getDialogState(responsive)).open;
await responsive.keyboard.press("Escape");
await sleep(300);

// --------------------------------------------------------------- reduced motion
const reduced = await browser.newPage();
watch(reduced, "reduced-motion");
await reduced.emulateMediaFeatures([
  { name: "prefers-reduced-motion", value: "reduce" },
]);
await reduced.setViewport({ width: 390, height: 844, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
await reduced.goto(BASE + "/", { waitUntil: "networkidle0" });
await sleep(800);
report.checks.reducedMotion = await reduced.evaluate(() => {
  const h1 = document.querySelector("h1");
  const style = h1 ? getComputedStyle(h1) : null;
  return {
    h1Opacity: style?.opacity,
    h1Visible: Boolean(h1 && h1.getBoundingClientRect().height > 0),
    scrollWidth: document.documentElement.scrollWidth,
    clientWidth: document.documentElement.clientWidth,
  };
});
await reduced.screenshot({ path: `${OUT}/reduced-motion.png` });
await reduced.close();

// ------------------------------------------------------------------------ 404
const notFound = await browser.newPage();
watch(notFound, "404");
await notFound.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
const notFoundResponse = await notFound.goto(BASE + "/does-not-exist", { waitUntil: "networkidle0" });
await sleep(600);
report.checks.notFound = {
  status: notFoundResponse?.status(),
  title: await notFound.title(),
  h1: await notFound.evaluate(() => document.querySelector("h1")?.textContent?.trim()),
  robots: await notFound.evaluate(
    () => document.querySelector('meta[name="robots"]')?.getAttribute("content") ?? null,
  ),
  links: await notFound.evaluate(() =>
    [...document.querySelectorAll("a[href]")]
      .filter((anchor) => anchor.getBoundingClientRect().width > 0)
      .map((anchor) => ({
        text: anchor.textContent?.replace(/\s+/g, " ").trim(),
        href: anchor.getAttribute("href"),
      })),
  ),
};
await notFound.screenshot({ path: `${OUT}/404.png` });

const notFoundHomeNavigation = notFound
  .waitForNavigation({ waitUntil: "networkidle0" })
  .catch(() => null);
await notFound.evaluate(() => {
  const link = [...document.querySelectorAll("a[href]")].find(
    (anchor) => anchor.textContent?.trim().startsWith("Back to Nudgey"),
  );
  link?.click();
});
await notFoundHomeNavigation;
await sleep(500);
report.checks.notFoundHome = {
  url: await notFound.url(),
  title: await notFound.title(),
  h1: await notFound.evaluate(() => document.querySelector("h1")?.getAttribute("aria-label")),
};

// The 404 header/footer section links must lead back to the home page sections.
const notFoundNav = await browser.newPage();
watch(notFoundNav, "404-nav-link");
await notFoundNav.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
await notFoundNav.goto(BASE + "/does-not-exist", { waitUntil: "networkidle0" });
await sleep(400);
const notFoundNavHref = await notFoundNav.evaluate(() => {
  const link = [...document.querySelectorAll('nav[aria-label="Primary"] a[href]')].find(
    (anchor) => anchor.textContent?.trim() === "Features",
  );
  return link?.getAttribute("href") ?? null;
});
const notFoundNavClick = notFoundNav
  .waitForNavigation({ waitUntil: "networkidle0" })
  .catch(() => null);
await notFoundNav.evaluate(() => {
  const link = [...document.querySelectorAll('nav[aria-label="Primary"] a[href]')].find(
    (anchor) => anchor.textContent?.trim() === "Features",
  );
  link?.click();
});
await notFoundNavClick;
await sleep(900);
report.checks.notFoundNav = {
  link: notFoundNavHref,
  url: await notFoundNav.url(),
  targetTop: await notFoundNav.evaluate(() =>
    Math.round(document.getElementById("features")?.getBoundingClientRect().top ?? -1),
  ),
};
await notFoundNav.close();

const notFoundFeatures = await browser.newPage();
watch(notFoundFeatures, "404-product-link");
await notFoundFeatures.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
await notFoundFeatures.goto(BASE + "/does-not-exist", { waitUntil: "networkidle0" });
await sleep(400);
const notFoundProductNavigation = notFoundFeatures
  .waitForNavigation({ waitUntil: "networkidle0" })
  .catch(() => null);
await notFoundFeatures.evaluate(() => {
  const link = [...document.querySelectorAll("a[href]")].find(
    (anchor) => anchor.textContent?.trim().startsWith("Explore the product"),
  );
  link?.click();
});
await notFoundProductNavigation;
await sleep(700);
report.checks.notFoundProduct = await notFoundFeatures.evaluate(() => ({
  url: window.location.href,
  targetTop: Math.round(document.getElementById("features")?.getBoundingClientRect().top ?? -1),
}));
await notFoundFeatures.close();
await notFound.close();

// ------------------------------------------------------- direct section URLs
const directResults = [];
for (const hash of ["#features", "#faq", "#feature-missions"]) {
  const direct = await browser.newPage();
  watch(direct, `direct-${hash}`);
  await direct.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
  await direct.goto(BASE + "/" + hash, { waitUntil: "networkidle0" });
  await sleep(900);
  directResults.push(
    await direct.evaluate((targetHash) => {
      const target = document.querySelector(targetHash);
      return {
        hash: window.location.hash,
        targetExists: Boolean(target),
        targetTop: target ? Math.round(target.getBoundingClientRect().top) : null,
        scrollY: Math.round(window.scrollY),
      };
    }, hash),
  );
  await direct.close();
}
report.checks.directHashLinks = directResults;

// --------------------------------------------------------------- HTTP assets
const assetPaths = [
  "/og/nudgey-og.jpg",
  "/images/brand/nudgey-icon.png",
  "/images/brand/apple-touch-icon.png",
  "/images/brand/favicon-32.png",
  "/images/brand/nudgey-mark-96.webp",
  "/images/brand/nudgey-mark-192.png",
  "/site.webmanifest",
  "/robots.txt",
  "/sitemap.xml",
];
const assetResults = [];
for (const asset of assetPaths) {
  const response = await fetch(BASE + asset, {
    redirect: "follow",
    headers: { "user-agent": "Mozilla/5.0 (Nudgey QA)" },
  });
  assetResults.push({
    path: asset,
    status: response.status,
    contentType: response.headers.get("content-type"),
  });
}
report.checks.assets = assetResults;

const robotsText = await (await fetch(BASE + "/robots.txt")).text();
const sitemapText = await (await fetch(BASE + "/sitemap.xml")).text();
report.checks.seoFiles = {
  robotsHasSitemap: robotsText.includes("Sitemap:"),
  sitemapHasHome: sitemapText.includes("nudgey-littlebridge.web.app"),
};

// ---------------------------------------------------------------- finalize
report.pages.inventory.buttons = inventory.buttons;
report.finishedAt = new Date().toISOString();
await fs.writeFile(`${OUT}/report.json`, JSON.stringify(report, null, 2));

const failedAnchors = report.pages.anchorResults.filter(
  (result) =>
    !result.clicked ||
    !result.targetExists ||
    !result.topWithinExpectedRange ||
    !result.hashUpdated,
);
const failedMobileNav = report.checks.mobileNavLinks.filter(
  (result) =>
    result.error ||
    !result.menuClosed ||
    Math.abs((result.targetTop ?? 999) - 96) > 20,
);
const brokenImages = report.checks.brokenImages;
const badExternal = report.pages.externalLinks.filter(
  (result) => !result.status || result.status >= 400,
);
const badAssets = report.checks.assets.filter((result) => result.status !== 200);
const failedWidths = [...report.checks.mobileWidths, ...report.checks.desktopWidths].filter(
  (result) => result.overflow || result.navOverlap || result.logoNavOverlap || result.navApproachOverlap,
);

console.log(
  JSON.stringify(
    {
      url: BASE,
      summary: {
        consoleErrors: report.consoleErrors.length,
        pageErrors: report.pageErrors.length,
        failedRequests: report.failedRequests.length,
        anchorsTested: report.pages.anchorResults.length,
        failedAnchors,
        mobileNavTested: report.checks.mobileNavLinks.length,
        failedMobileNav,
        brokenImages,
        badExternal,
        badAssets,
        failedWidths,
        duplicateIds: report.pages.inventory.duplicateIds,
        dialog: {
          opened: report.checks.dialogOpened?.open,
          focusTrap: report.checks.dialogFocusTrap,
          backdropClosed: report.checks.dialogBackdropClosed,
          escapeClosed: report.checks.dialogEscapeClosed,
          closeButton: report.checks.dialogCloseButton,
          copyEmail: report.checks.copyEmail,
          finalCta: report.checks.finalCtaDialog,
          tabletCta: report.checks.tabletCtaDialog,
        },
        faqExpanded: report.checks.faq?.map((item) => item.expanded ?? item.keyboard?.expanded),
        approach: report.checks.approachTabs,
        skipLink: report.checks.skipLink,
        activeNavAtFeatures: report.checks.activeNavAtFeatures,
        activeNavAtFaq: report.checks.activeNavAtFaq,
        glass: { top: report.checks.glassAtTop, scrolled: report.checks.glassScrolled },
        progressAtTop: report.checks.progressAtTop,
        notFound: report.checks.notFound,
        notFoundHome: report.checks.notFoundHome,
        notFoundProduct: report.checks.notFoundProduct,
        notFoundNav: report.checks.notFoundNav,
        directHashLinks: report.checks.directHashLinks,
        mobileFocusCycle: report.checks.mobileMenuFocusCycle,
        mobileLandscape: report.checks.mobileLandscape,
        responsiveWidths: [...report.checks.mobileWidths, ...report.checks.desktopWidths],
      },
    },
    null,
    2,
  ),
);

await browser.close();
