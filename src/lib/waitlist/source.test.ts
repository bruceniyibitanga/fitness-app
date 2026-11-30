import { describe, expect, it } from "vitest";
import { sourcePage } from "./source";

const HOST = "www.levitx.app";

describe("sourcePage", () => {
  it("keeps the path of one of our pages", () => {
    expect(sourcePage("https://www.levitx.app/guides/planche", HOST)).toBe("/guides/planche");
    expect(sourcePage("https://www.levitx.app/", HOST)).toBe("/");
  });

  it("drops the query string and fragment", () => {
    expect(sourcePage("https://www.levitx.app/guides/planche?gclid=abc&q=secret#plan", HOST)).toBe("/guides/planche");
  });

  it("ignores other sites, even ones that look close", () => {
    expect(sourcePage("https://evil.example/guides/planche", HOST)).toBeUndefined();
    expect(sourcePage("https://www.levitx.app.evil.example/", HOST)).toBeUndefined();
  });

  it("ignores paths that aren't shaped like ours", () => {
    expect(sourcePage("https://www.levitx.app/Guides/<script>", HOST)).toBeUndefined();
    expect(sourcePage("https://www.levitx.app/a%0Ab", HOST)).toBeUndefined();
    expect(sourcePage(`https://www.levitx.app/${"a".repeat(200)}`, HOST)).toBeUndefined();
  });

  it("returns nothing when a header is missing or isn't a URL", () => {
    expect(sourcePage(null, HOST)).toBeUndefined();
    expect(sourcePage("https://www.levitx.app/", null)).toBeUndefined();
    expect(sourcePage("not a url", HOST)).toBeUndefined();
  });
});
