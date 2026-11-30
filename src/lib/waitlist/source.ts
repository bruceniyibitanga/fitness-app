/** Longest path we keep. Our own URLs are far shorter; anything longer isn't one of them. */
const MAX_PATH = 80;

/** Lowercase letters, digits, hyphens and slashes: the only characters our page URLs use. */
const OUR_PATHS = /^\/[a-z0-9/-]*$/;

/**
 * The page a signup came from, read from the Referer header.
 *
 * The header is set by the browser but anyone can send their own, so it's only
 * trusted as far as this check goes: it must be one of our hosts and look like one
 * of our paths. The query string and fragment are dropped, so nothing a visitor
 * arrived with (an ad click ID, a search term) is ever stored. Returns undefined
 * when there's no usable value, and the signup simply has no page recorded.
 */
export function sourcePage(referer: string | null, host: string | null): string | undefined {
  if (!referer || !host) return undefined;
  let url: URL;
  try {
    url = new URL(referer);
  } catch {
    return undefined;
  }
  if (url.host !== host) return undefined;
  const path = url.pathname;
  return path.length <= MAX_PATH && OUR_PATHS.test(path) ? path : undefined;
}
