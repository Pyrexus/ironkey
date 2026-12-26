const project = 'https://github.com/Pyrexus/ironkey/releases';
const api = 'https://api.github.com/repos/Pyrexus/ironkey/releases';
const apkNames = ['IronKey-universal-github.apk', 'androidApp-universal-github.apk', 'androidApp-universal-release.apk', 'androidApp-github.apk'];
const archive = 'ironkey-extension-mv3.zip';

function apkCandidates(release) {
  return release && release.tag_name
    ? ['IronKey-' + release.tag_name + '-universal.apk', ...apkNames]
    : apkNames;
}

function pickAsset(release, names) {
  if (!release || !Array.isArray(release.assets)) return null;
  for (const name of names) {
    const url = project + '/download/' + encodeURIComponent(release.tag_name) + '/' + name;
    const asset = release.assets.find(item => item.name === name && item.browser_download_url === url);
    if (asset) return { url, name, tag: release.tag_name, preview: release.prerelease };
  }
  return null;
}

// A checksum from a different release would give incorrect verification instructions.
export function selectDownloads(releases) {
  const published = releases.filter(r => !r.draft && r.published_at && r.tag_name)
    .sort((a, b) => Date.parse(b.published_at) - Date.parse(a.published_at));
  const android = published.find(r => pickAsset(r, apkCandidates(r)));
  const browser = published.find(r => pickAsset(r, [archive]));
  return {
    apk: pickAsset(android, apkCandidates(android)),
    checksum: pickAsset(android, ['SHA256SUMS.txt']),
    extension: pickAsset(browser, [archive]),
  };
}

export async function resolveDownloads(request = fetch) {
  const signal = AbortSignal.timeout(9000);
  const releases = [];
  for (let page = 1; ; page++) {
    const response = await request(api + '?per_page=100&page=' + page, {
      headers: { Accept: 'application/vnd.github+json' }, signal, credentials: 'omit',
    });
    if (!response.ok) throw new Error('Release lookup failed');
    releases.push(...await response.json());
    const result = selectDownloads(releases);
    if ((result.apk && result.extension) || !response.headers.get('link')?.includes('rel="next"')) return result;
  }
}
