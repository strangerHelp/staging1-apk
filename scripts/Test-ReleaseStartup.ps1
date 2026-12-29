param(
    [Parameter(Mandatory = $true)][string]$Apk,
    [string]$Serial = 'emulator-5554',
    [string]$Adb = "$env:LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe"
)
$ErrorActionPreference = 'Stop'
if (-not $Serial.StartsWith('emulator-')) { throw 'Run this smoke test on an emulator.' }
& $Adb -s $Serial install -r $Apk
if ($LASTEXITCODE -ne 0) { throw 'APK installation failed. Use an emulator with a matching signing key.' }
& $Adb -s $Serial logcat -c
& $Adb -s $Serial shell am force-stop com.strangerhelp.app
& $Adb -s $Serial shell am start -W -n com.strangerhelp.app/.MainActivity
if ($LASTEXITCODE -ne 0) { throw 'Activity launch failed.' }
Start-Sleep -Seconds 10
$appProcess = & $Adb -s $Serial shell pidof com.strangerhelp.app
$crashes = & $Adb -s $Serial logcat -d -b crash
$anrs = & $Adb -s $Serial logcat -d -s ActivityManager:E | Select-String 'ANR in com.strangerhelp.app'
if (-not $appProcess -or ($crashes -match 'Process: com.strangerhelp.app') -or $anrs) {
    $crashes | Write-Output
    $anrs | Write-Output
    throw 'Release startup failed.'
}
Write-Output 'PASS: release process survived startup with no recorded app crash.'
