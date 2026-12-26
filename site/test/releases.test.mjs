import test from 'node:test';
import assert from 'node:assert/strict';
import { selectDownloads, resolveDownloads } from '../public/releases.mjs';

const apk = 'IronKey-v12-universal.apk';
const zip = 'ironkey-extension-mv3.zip';
const checksum = 'SHA256SUMS.txt';
function release(day, names) {
  const tag = 'v' + day;
  return {
    tag_name: tag, published_at: '2026-12-' + day + 'T00:00:00Z', prerelease: true,
    assets: names.map(name => ({ name, browser_download_url: 'https://github.com/Pyrexus/ironkey/releases/download/' + tag + '/' + name })),
  };
}

test('resolve independent prereleases, prioritize universal APK, ignore drafts', () => {
  const files = selectDownloads([
    release(10, [zip, 'androidApp-universal-release.apk', checksum]),
    { ...release(13, [apk, zip]), draft: true },
    release(12, ['androidApp-x86_64-release.apk', apk, checksum]),
  ]);
  assert.equal(files.apk.tag, 'v12');
  assert.equal(files.checksum.tag, 'v12');
  assert.equal(files.extension.tag, 'v10');
  assert.equal(files.apk.preview, true);
});

test('skip third-party links, never pair an APK with a different checksum', () => {
  const changed = release(14, [apk]);
  changed.assets[0].browser_download_url = 'https://example.org/file.apk';
  const files = selectDownloads([changed, release(12, [apk]), release(11, [checksum])]);
  assert.equal(files.apk.tag, 'v12');
  assert.equal(files.checksum, null);
});

test('find the extension even if it is only on the next page', async () => {
  const files = await resolveDownloads(async url => url.endsWith('page=1')
    ? Response.json([release(15, ['IronKey-v15-universal.apk'])], { headers: { Link: '<next>; rel="next"' } })
    : Response.json([release(12, [zip])]));
  assert.equal(files.extension.tag, 'v12');
  assert.equal(files.apk.tag, 'v15');
});

test('surface rate limiting to the archived download fallback', async () => {
  await assert.rejects(resolveDownloads(async () => new Response('', { status: 403 })));
})
