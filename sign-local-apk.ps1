param(
    [Parameter(Mandatory=$true)][string]$Signer,
    [string]$InputApk = 'build/aligned.apk',
    [string]$OutputApk = 'dist/PingVox.apk'
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Security
$dir = Join-Path $env:LOCALAPPDATA 'PingVox\signing'
$key = Join-Path $dir 'release.p12'
$secret = Join-Path $dir 'release-password.dpapi'
if (!(Test-Path -LiteralPath $key) -or !(Test-Path -LiteralPath $secret)) {
    throw 'Configure the existing PingVox release key and DPAPI password, or supply external signing credentials as documented.'
}
$plain = [Security.Cryptography.ProtectedData]::Unprotect([IO.File]::ReadAllBytes($secret),$null,[Security.Cryptography.DataProtectionScope]::CurrentUser)
try {
    $env:PINGVOX_LOCAL_SIGNING_PASSWORD = [Text.Encoding]::UTF8.GetString($plain)
    & $Signer sign --ks $key --ks-key-alias pingvox-release --ks-pass env:PINGVOX_LOCAL_SIGNING_PASSWORD --key-pass env:PINGVOX_LOCAL_SIGNING_PASSWORD --out $OutputApk $InputApk
    if ($LASTEXITCODE -ne 0) { throw 'APK signing failed' }
} finally {
    [Array]::Clear($plain,0,$plain.Length)
    Remove-Item Env:PINGVOX_LOCAL_SIGNING_PASSWORD -ErrorAction SilentlyContinue
}
