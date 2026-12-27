param([string]$Apk = "$PSScriptRoot\WhyTok-0.1.0-alpha.4.apk", [switch]$Install)
$ErrorActionPreference = 'Stop'
if (-not (Test-Path -LiteralPath $Apk -PathType Leaf)) { throw "APK missing: $Apk" }
$expected = '3d1da4f5eaeb9b4e5704a3acd5e28130cdeca18dd6f6b72c824489faa8fbf7ab'
if ((Get-FileHash -LiteralPath $Apk -Algorithm SHA256).Hash -ne $expected) {
    throw 'File differs from the verified WhyTok build. Download it again.'
}
Write-Host 'SHA-256 OK.'
$adb = (Get-Command adb.exe -ErrorAction SilentlyContinue).Source
if (!$adb) { $adb = "$PSScriptRoot\platform-tools\adb.exe" }
if (!(Test-Path -LiteralPath $adb)) { throw 'Android SDK Platform Tools required. Put platform-tools beside this script.' }
$devices = @(& $adb devices | Where-Object { $_ -match '^\S+\s+device$' })
if ($devices.Count -ne 1) { throw 'Connect one authorized Android device.' }
$serial = ($devices[0] -split '\s+')[0]
$pkg = 'com.zhiliaoapp.musically'
$old = & $adb -s $serial shell pm path $pkg
if ($old -match '^package:') {
    Write-Host "Existing $pkg detected. Android requires the same signing certificate."
    & $adb -s $serial shell dumpsys package $pkg | Select-String 'version(Name|Code)=' | Select-Object -First 2
}
if (!$Install) { Write-Host 'Check complete. Use -Install to attempt installation. Nothing will be uninstalled.'; return }
$ErrorActionPreference = 'Continue'
$output = & $adb -s $serial install -r $Apk 2>&1 | Out-String
$ErrorActionPreference = 'Stop'
Write-Host $output
if ($output -match 'UPDATE_INCOMPATIBLE|signatures do not match') {
    throw 'Signing certificates conflict. Save drafts before manually removing the other app.'
}
if ($output -match 'VERSION_DOWNGRADE') { throw 'The installed app has a higher version code.' }
if ($output -notmatch 'Success') { throw 'Installation did not complete. See the Android status above.' }
