import { describe, expect, it } from "vitest";
import { anchorId } from "./anchor";

describe("anchorId", () => {
  it("turns names into lowercase hyphenated ids", () => {
    expect(anchorId("Tuck planche")).toBe("tuck-planche");
    expect(anchorId("Australian row, knees bent")).toBe("australian-row-knees-bent");
    expect(anchorId("Chest-to-bar pull-up")).toBe("chest-to-bar-pull-up");
  });

  it("drops leading and trailing separators", () => {
    expect(anchorId("  Pull-up! ")).toBe("pull-up");
    expect(anchorId("")).toBe("");
  });
});
