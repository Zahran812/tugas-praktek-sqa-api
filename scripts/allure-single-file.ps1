#Requires -Version 5.1
<#
.SYNOPSIS
    Membuat Allure report self-contained (satu file HTML) yang bisa dibuka dengan double-click.

.DESCRIPTION
    Allure 2 adalah single page application yang memuat data lewat XHR. Membuka
    target/site/allure-maven-plugin/index.html langsung dari file:// akan berhenti di
    "Loading..." karena browser memblokir request tersebut.

    Script ini memakai Allure CLI (yang sudah diunduh otomatis oleh `mvn allure:report`
    ke folder .allure) untuk menghasilkan report dengan flag --single-file, sehingga
    seluruh data tertanam di dalam index.html.

.EXAMPLE
    .\scripts\allure-single-file.ps1
    .\scripts\allure-single-file.ps1 -Results target/allure-results -Output target/allure-report
#>
param(
    [string]$Results = "target/allure-results",
    [string]$Output = "target/allure-report",
    [switch]$NoBrowser
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $Results)) {
    throw "Allure results tidak ditemukan di '$Results'. Jalankan test terlebih dahulu: mvn test"
}

function Resolve-AllureCli {
    $downloaded = Get-ChildItem -Path ".allure" -Recurse -Filter "allure.bat" -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending |
        Select-Object -First 1
    if ($downloaded) {
        return $downloaded.FullName
    }

    $unixCli = Get-ChildItem -Path ".allure" -Recurse -Filter "allure" -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Extension -eq "" } |
        Sort-Object FullName -Descending |
        Select-Object -First 1
    if ($unixCli) {
        return $unixCli.FullName
    }

    $onPath = Get-Command allure -ErrorAction SilentlyContinue
    if ($onPath) {
        return $onPath.Source
    }

    throw "Allure CLI tidak ditemukan. Jalankan sekali 'mvn allure:report' (CLI diunduh ke .allure) atau install Allure CLI."
}

$cli = Resolve-AllureCli
Write-Host "Allure CLI : $cli"
Write-Host "Results    : $Results"
Write-Host "Output     : $Output"

& $cli generate $Results -o $Output --clean --single-file
if ($LASTEXITCODE -ne 0) {
    throw "Gagal membuat Allure report (exit code $LASTEXITCODE)"
}

$index = Join-Path (Resolve-Path $Output).Path "index.html"
if (-not (Test-Path $index)) {
    throw "index.html tidak dihasilkan di $Output"
}

$sizeKb = [math]::Round((Get-Item $index).Length / 1KB)
Write-Host ""
Write-Host "Report siap: $index ($sizeKb KB, single file)" -ForegroundColor Green

if (-not $NoBrowser) {
    Start-Process $index
}
