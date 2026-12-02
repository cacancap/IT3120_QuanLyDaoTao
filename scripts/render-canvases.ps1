<#
.SYNOPSIS
    Render toàn bộ tệp Canvas HTML (*.html) trong thư mục diagrams/ thành ảnh PNG Retina 2x trong thư mục renders/.
.DESCRIPTION
    Sử dụng Google Chrome hoặc Microsoft Edge chế độ headless để kết xuất ảnh PNG sắc nét theo kích thước khai báo trong <!-- canvas-size: WxH -->.
#>

param(
    [string]$DiagramsDir = "$PSScriptRoot\..\diagrams",
    [string]$RendersDir = "$PSScriptRoot\..\renders"
)

Write-Host "====================================================" -ForegroundColor Cyan
Write-Host "   BẮT ĐẦU RENDER CANVAS HTML SANG PNG (2X)         " -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan

$browserCandidates = @(
    "C:\Program Files\Google\Chrome\Application\chrome.exe",
    "C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
    "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
    "C:\Program Files\Microsoft\Edge\Application\msedge.exe"
)
$browser = $browserCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1

if (-not $browser) {
    Write-Error "Không tìm thấy Google Chrome hoặc Microsoft Edge để render HTML sang PNG."
    exit 1
}

Write-Host "[INFO] Dùng trình duyệt: $browser" -ForegroundColor Green

if (!(Test-Path $RendersDir)) { New-Item -ItemType Directory -Force -Path $RendersDir | Out-Null }
$resolvedDiagrams = (Resolve-Path $DiagramsDir).Path
$resolvedRenders = (Resolve-Path $RendersDir).Path

$htmlFiles = Get-ChildItem -Path $DiagramsDir -Recurse -Filter *.html
if ($htmlFiles.Count -eq 0) {
    Write-Host "[NOTE] Không tìm thấy tệp *.html nào trong $DiagramsDir." -ForegroundColor Yellow
    exit 0
}

$failed = 0
foreach ($file in $htmlFiles) {
    $relDir = $file.DirectoryName.Substring($resolvedDiagrams.Length).TrimStart('\', '/')
    $targetDir = if ($relDir) { Join-Path $resolvedRenders $relDir } else { $resolvedRenders }
    if (!(Test-Path $targetDir)) { New-Item -ItemType Directory -Force -Path $targetDir | Out-Null }

    $targetPng = Join-Path $targetDir ($file.BaseName + ".png")

    $w = 1440
    $h = 920
    $headContent = (Get-Content -Path $file.FullName -TotalCount 5) -join "`n"
    if ($headContent -match 'canvas-size:\s*(\d+)x(\d+)') {
        $w = [int]$Matches[1]
        $h = [int]$Matches[2]
    }

    $uri = ([System.Uri]$file.FullName).AbsoluteUri
    Write-Host "[RENDER] $($file.Name) (${w}x${h} @2x) -> $targetPng" -ForegroundColor Yellow

    if (Test-Path $targetPng) { Remove-Item -Force $targetPng }

    $args = @(
        "--headless=new",
        "--disable-gpu",
        "--hide-scrollbars",
        "--force-device-scale-factor=2",
        "--window-size=$w,$h",
        "--screenshot=$targetPng",
        $uri
    )
    $proc = Start-Process -FilePath $browser -ArgumentList $args -Wait -PassThru -NoNewWindow
    if ($proc.ExitCode -ne 0 -or !(Test-Path $targetPng) -or ((Get-Item $targetPng).Length -eq 0)) {
        Write-Warning "Thử fallback --headless cũ cho $($file.Name)..."
        $args[0] = "--headless"
        $proc = Start-Process -FilePath $browser -ArgumentList $args -Wait -PassThru -NoNewWindow
    }

    if ((Test-Path $targetPng) -and ((Get-Item $targetPng).Length -gt 0)) {
        $sizeKB = [Math]::Round((Get-Item $targetPng).Length / 1KB, 1)
        Write-Host "[OK] Xuất thành công ($sizeKB KB)" -ForegroundColor Green
    } else {
        Write-Error "Không thể xuất PNG cho $($file.FullName)"
        $failed++
    }
}

if ($failed -gt 0) {
    exit 1
}

Write-Host "[SUCCESS] Hoàn thành xuất toàn bộ Canvas PNG vào $RendersDir" -ForegroundColor Green
