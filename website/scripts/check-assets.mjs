import fs from "node:fs";
import path from "node:path";

function walk(directory) {
  return fs.readdirSync(directory, { withFileTypes: true }).flatMap((entry) =>
    entry.isDirectory()
      ? walk(path.join(directory, entry.name))
      : [path.join(directory, entry.name)],
  );
}

const files = walk("src").filter((file) => /\.(tsx?|css)$/.test(file));
const refs = new Set();
for (const file of files) {
  const source = fs.readFileSync(file, "utf8");
  for (const match of source.matchAll(/["'`](\/images\/[^"'`\s)]+)["'`]/g)) {
    refs.add(match[1]);
  }
}
const missing = [...refs].filter(
  (ref) => !fs.existsSync(path.join("public", ref)),
);
console.log(JSON.stringify({ references: refs.size, missing }, null, 2));
