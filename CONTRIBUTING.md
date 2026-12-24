# Contributing / 貢献ガイド

Reports and focused pull requests are welcome in English or Japanese.

## Reports

For a rendering issue, please include the library version or commit, Android API version, device/emulator model, rendering backend, material preset/custom values, hardware acceleration status, and a minimal reproducible example. The most helpful first report from a new app is whether the lens renders on the target device and where integration first fails.

For the Glass Signal demo, note the version, Android version and the first step where it failed. Installing the demo is optional; users can still review the source.

Only attach your own sanitized screenshots and source. Do not include personal images, device identifiers, account credentials or unrelated logs.

## Pull requests

1. Open an issue before a large API or shader change.
2. Keep changes focused and preserve fallbacks for API 26–32.
3. Build the sample and library and run the lint + signal-field checks in the README.
4. Explain what was actually tested (device/emulator/static) and what remains unverified.
5. Compare the same background and lens when proposing visual changes. For performance claims, provide measured frame times, hardware and settings; distinguish runtime data from previews.

Submit code you have permission to contribute under this project's MIT license.

## 日本語

英語・日本語どちらでも報告できます。機種、Androidバージョン、利用した描画方式、再現手順を明記してください。性能や見た目の変更は同じ条件で比較し、実測とプレビューを区別してください。個人情報を含む添付は避けてください。
