(async () => {
  const select = document.querySelector('[data-version-picker]');
  const download = document.querySelector('[data-version-apk]');
  const controls = document.querySelector('[data-version-controls]');
  if (!select || !download || !controls) return;

  const api = 'https://api.github.com/repos/kevinmooy/pingvox/releases';
  const base = 'https://github.com/kevinmooy/pingvox/releases/download/';
  const versions = new Map();
  try {
    const signal = AbortSignal.timeout(6000);
    for (let page = 1; ; page += 1) {
      const response = await fetch(`${api}?per_page=100&page=${page}`, {
        credentials: 'omit', headers: { Accept: 'application/vnd.github+json' }, signal
      });
      if (!response.ok) return;
      const releases = await response.json();
      if (!Array.isArray(releases)) return;
      for (const release of releases) {
        const tag = release?.tag_name;
        if (release?.draft !== false || release?.prerelease !== false ||
            typeof tag !== 'string' || !/^v\d{1,9}\.\d{1,9}\.\d{1,9}$/.test(tag)) continue;
        const url = `${base}${tag}/PingVox.apk`;
        if (Array.isArray(release.assets) && release.assets.some(asset =>
          asset?.name === 'PingVox.apk' && asset.state === 'uploaded' && asset.browser_download_url === url)) {
          versions.set(tag, url);
        }
      }
      if (!(response.headers.get('Link') || '').includes('rel="next"')) break;
    }
  } catch { return; } // The GitHub release history link remains usable.

  if (!versions.size) return;
  const parts = tag => tag.slice(1).split('.').map(Number);
  const tags = [...versions.keys()].sort((a, b) => {
    const x = parts(a), y = parts(b);
    return y[0]-x[0] || y[1]-x[1] || y[2]-x[2];
  });
  select.replaceChildren(...tags.map(tag => new Option(tag, tag)));
  const sync = () => { download.href = versions.get(select.value); };
  select.addEventListener('change', sync);
  sync();
  controls.hidden = false;
})();
