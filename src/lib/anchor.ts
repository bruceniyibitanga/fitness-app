/**
 * "Tuck planche" → "tuck-planche": a stable in-page id, so search results, the
 * session table and people can link straight to one stage or exercise.
 */
export function anchorId(name: string): string {
  return name
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-|-$/g, "");
}
