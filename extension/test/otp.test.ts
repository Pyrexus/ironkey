import assert from 'node:assert/strict';
import test from 'node:test';
import {
  decodeBase32,
  formatOtpCode,
  generateHotp,
  generateTotp,
  parseOtpAuthUri,
} from '../src/core/otp.ts';

test('RFC 4226 Appendix D HOTP test vectors', async () => {
  const secret = new TextEncoder().encode('12345678901234567890');
  const expected = [
    '755224',
    '287082',
    '359152',
    '969429',
    '338314',
    '254676',
    '287922',
    '162583',
    '399871',
    '520489',
  ];

  for (let counter = 0; counter < expected.length; counter++) {
    const code = await generateHotp(secret, counter, 6, 'SHA1');
    assert.equal(code, expected[counter]);
  }
});

test('RFC 6238 Appendix B TOTP test vectors', async () => {
  const sha1Secret = new TextEncoder().encode('12345678901234567890');
  const sha256Secret = new TextEncoder().encode('12345678901234567890123456789012');
  const sha512Secret = new TextEncoder().encode(
    '1234567890123456789012345678901234567890123456789012345678901234',
  );

  const vectors: Array<[number, string, 'SHA1' | 'SHA256' | 'SHA512', Uint8Array]> = [
    [59, '94287082', 'SHA1', sha1Secret],
    [59, '46119246', 'SHA256', sha256Secret],
    [59, '90693936', 'SHA512', sha512Secret],
    [1111111109, '07081804', 'SHA1', sha1Secret],
    [1111111109, '68084774', 'SHA256', sha256Secret],
    [1111111109, '25091201', 'SHA512', sha512Secret],
    [1234567890, '89005924', 'SHA1', sha1Secret],
    [1234567890, '91819424', 'SHA256', sha256Secret],
    [1234567890, '93441116', 'SHA512', sha512Secret],
    [20000000000, '65353130', 'SHA1', sha1Secret],
    [20000000000, '77737706', 'SHA256', sha256Secret],
    [20000000000, '47863826', 'SHA512', sha512Secret],
  ];

  for (const [time, expected, alg, secret] of vectors) {
    const code = await generateTotp(secret, time, 30, 8, alg);
    assert.equal(code, expected);
  }
});

test('Base32 & otpauth URI parser & formatting', () => {
  const bytes = decodeBase32('JBSW Y3DP-EHPK 3PXP');
  assert.equal(bytes.length, 10);
  assert.equal(formatOtpCode('123456'), '123 456');
  assert.equal(formatOtpCode('12345678'), '1234 5678');

  const acc = parseOtpAuthUri(
    'otpauth://totp/GitHub:octocat%40github.com?secret=JBSWY3DPEHPK3PXP&issuer=GitHub&algorithm=SHA256&digits=8',
  );
  assert.equal(acc.issuer, 'GitHub');
  assert.equal(acc.label, 'octocat@github.com');
  assert.equal(acc.algorithm, 'SHA256');
  assert.equal(acc.digits, 8);
});
