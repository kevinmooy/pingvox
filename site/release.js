(async () => {
  const endpoint = 'https://api.github.com/repos/kevinmooy/pingvox/releases/latest';
  const base = 'https://github.com/kevinmooy/pingvox/releases/download/';
  try {
    const response = await fetch(endpoint, {
      credentials: 'omit',
      headers: { Accept: 'application/vnd.github+json' },
      signal: AbortSignal.timeout(4000)
    });
    if (!response.ok) return;
    const release = await response.json();
    if (release.draft !== false || release.prerelease !== false ||
        !/^v\d+\.\d+\.\d+$/.test(release.tag_name)) return;

    const url = `${base}${release.tag_name}/PingVox.apk`;
    if (!Array.isArray(release.assets) || !release.assets.some(asset =>
      asset.name === 'PingVox.apk' && asset.state === 'uploaded' && asset.browser_download_url === url)) return;

    document.querySelectorAll('[data-release-download]').forEach(link => { link.href = url; });
    document.querySelectorAll('[data-release-label]').forEach(label => {
      label.textContent = label.dataset.releaseLabel === 'apk' ? `PingVox ${release.tag_name}.apk` : release.tag_name;
    });
  } catch {
    // The page already links to a verified stable APK when GitHub is unavailable.
  }
})();
