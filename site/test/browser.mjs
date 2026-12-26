import { chromium } from 'playwright-core';
import { mkdir, symlink } from 'node:fs/promises';
import { resolve } from 'node:path';
import { spawn } from 'node:child_process';
import { setTimeout as wait } from 'node:timers/promises';
import assert from 'node:assert/strict';

const dist = 'build/dist/wasmJs/productionExecutable';
await mkdir('build/review', { recursive: true });
await mkdir('build/serve', { recursive: true });
await symlink(resolve(dist), 'build/serve/ironkey', 'dir');
const server = spawn('python3', ['-m', 'http.server', '8765', '--bind', '127.0.0.1', '--directory', 'build/serve']);
const browser = await chromium.launch({ channel: 'chrome', args: ['--enable-unsafe-swiftshader'] });
const page = await browser.newPage({ viewport: { width: 1440, height: 900 }, reducedMotion: 'reduce' });
const errors = [];
page.on('pageerror', error => { console.error(error); errors.push(error.message); });
page.on('console', message => console.log(message.text().slice(0, 350)));
page.on('response', response => { if (response.status() >= 400) console.log(response.url(), response.status()); });
async function snap(name) {
  await wait(900);
  await page.screenshot({ path: 'build/review/' + name + '.png' });
}
async function tap(locator) {
  await locator.first().waitFor({ state: 'attached', timeout: 15000 });
  const box = await locator.first().boundingBox();
  assert.ok(box, 'Missing element ' + locator);
  await page.mouse.click(box.x + box.width / 2, box.y + box.height / 2);
  await wait(650);
}
try {
  await page.goto('http://127.0.0.1:8765/ironkey/');
  await page.waitForSelector('html.ready canvas', { timeout: 45000 });
  await snap('desktop');
  const app = page.locator('#compose');
  console.log((await app.ariaSnapshot()).slice(0, 3000));
  await tap(app.getByText('Watch film', { exact: true }));
  await page.waitForSelector('dialog[open]');
  await page.waitForFunction(() => document.querySelector('#cinema video').currentTime > 0, null, { timeout: 20000 });
  await snap('film');
  await page.keyboard.press('Escape');
  await page.waitForFunction(() => document.querySelector('#cinema video').paused);
  await tap(app.getByRole('tab', { name: 'Settings' }));
  await snap('settings');
  await tap(app.getByRole('checkbox', { name: 'Violet' }));
  await wait(800);
  if ((await page.evaluate(() => document.documentElement.dataset.mode)) !== 'dark') {
    await app.getByRole('checkbox', { name: 'Dark', exact: true }).first().click({ force: true });
    await wait(800);
  }
  if ((await page.evaluate(() => document.documentElement.dataset.palette)) !== 'Violet') {
    await app.getByRole('checkbox', { name: 'Violet' }).first().click({ force: true });
    await wait(800);
  }
  console.log('THEME STATE:', await page.evaluate(() => document.documentElement.dataset.palette + '/' + document.documentElement.dataset.mode));
  await page.waitForSelector('html[data-palette="Violet"][data-mode="dark"]', { state: 'attached' });
  await snap('theme');
  await tap(app.getByText('Features', { exact: true }));
  await snap('features');
  await tap(app.getByText('Gallery', { exact: true }));
  await snap('gallery');
  await tap(app.getByText('View overview', { exact: true }));
  await page.waitForFunction(() => document.querySelector('#overview img').naturalWidth === 1200);
  await page.keyboard.press('Escape');
  await tap(app.getByText('Downloads', { exact: true }));
  await snap('downloads');
  assert.match(await page.locator('#apk').getAttribute('href'), /androidApp-(universal-)?(release|github)\.apk$/);
  assert.match(await page.locator('#extension').getAttribute('href'), /extension-mv3.zip$/);
  await page.setViewportSize({ width: 390, height: 844 });
  await page.reload();
  await page.waitForSelector('html.ready canvas');
  await snap('mobile');
  await page.mouse.move(200, 650);
  await page.mouse.wheel(0, 490);
  await snap('mobile-demo');
  await tap(app.locator('[aria-label="Add sample account"]'));
  await app.getByRole('button', { name: /Quanta Lab/ }).waitFor({ state: 'attached', timeout: 6000 });
  await snap('mobile-added');
  await tap(app.locator('[aria-label="Remove sample account"]'));
  await app.getByRole('button', { name: /Quanta Lab/ }).waitFor({ state: 'detached', timeout: 6000 });
  assert.deepEqual(errors, []);
} finally {
  await snap('last');
  await browser.close();
  server.kill();
}
