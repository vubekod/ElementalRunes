$ErrorActionPreference = 'Stop'
$javaVersion = (& java -version 2>&1 | Out-String)
if ($javaVersion -notmatch 'version "17\.') {
    Write-Host "A 64-bit JDK 17 is required. Detected Java:" -ForegroundColor Yellow
    Write-Host $javaVersion
    Write-Host "Install JDK 17 and set JAVA_HOME / PATH to it, then run build.bat again."
    exit 1
}

$gradleVersion = '8.8'
$cacheRoot = Join-Path $env:LOCALAPPDATA "ElementalRunes\gradle-$gradleVersion"
$gradleExe = Join-Path $cacheRoot "gradle-$gradleVersion\bin\gradle.bat"

if (-not (Test-Path $gradleExe)) {
    New-Item -ItemType Directory -Force -Path $cacheRoot | Out-Null
    $zipPath = Join-Path $cacheRoot "gradle-$gradleVersion-bin.zip"
    $url = "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip"
    Write-Host "Downloading Gradle $gradleVersion..."
    Invoke-WebRequest -Uri $url -OutFile $zipPath
    Expand-Archive -Path $zipPath -DestinationPath $cacheRoot -Force
}

Push-Location $PSScriptRoot
try {
    & $gradleExe --no-daemon clean build
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    Write-Host ""
    Write-Host "Build complete: $PSScriptRoot\build\libs\elementalrunes-1.0.0.jar" -ForegroundColor Green
}
finally {
    Pop-Location
}
