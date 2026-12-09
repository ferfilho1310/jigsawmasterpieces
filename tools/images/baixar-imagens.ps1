# Baixa as imagens das obras (dominio publico / NASA) do Wikimedia Commons para
# app/src/main/assets/puzzles/, usando a lista de app/src/main/assets/puzzles/catalog.json.
#
# Como rodar (na pasta do projeto, no PowerShell):
#   powershell -ExecutionPolicy Bypass -File tools\images\baixar-imagens.ps1
# Para baixar de novo as que ja existem:
#   powershell -ExecutionPolicy Bypass -File tools\images\baixar-imagens.ps1 -Force
# Para baixar de novo so algumas obras (ids separados por virgula):
#   powershell -ExecutionPolicy Bypass -File tools\images\baixar-imagens.ps1 -Only curiosity,kambara_snow
#
# Para cada obra:
#   1. tenta os nomes de arquivo listados em "commons", na ordem;
#   2. se nenhum servir, procura no Commons pelo texto de "search" e pega o primeiro JPEG grande;
#   3. regrava em JPEG qualidade 82 com no maximo 1920 px (cerca de 400-600 KB).
# Obras que nao baixarem simplesmente nao aparecem no jogo.
# Imagens de obras que sairam do catalogo sao apagadas da pasta.

param([switch]$Force, [string]$Only = "")

$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
Add-Type -AssemblyName System.Drawing

$root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$assets = Join-Path $root "app\src\main\assets\puzzles"
$catalogPath = Join-Path $assets "catalog.json"
$creditsPath = Join-Path $PSScriptRoot "creditos.txt"
$userAgent = "JigsawMasterpiecesBuild/1.1 (contato: fernandofilho1310@gmail.com)"
$api = "https://commons.wikimedia.org/w/api.php"
$maxSide = 1600
$quality = 80
$minWidth = 1000

function Save-Jpeg([string]$source, [string]$target) {
    $img = [System.Drawing.Image]::FromFile($source)
    try {
        $scale = [Math]::Min(1.0, $maxSide / [Math]::Max($img.Width, $img.Height))
        $w = [int][Math]::Round($img.Width * $scale)
        $h = [int][Math]::Round($img.Height * $scale)
        $bmp = New-Object System.Drawing.Bitmap $w, $h
        $g = [System.Drawing.Graphics]::FromImage($bmp)
        $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $g.DrawImage($img, 0, 0, $w, $h)
        $g.Dispose()
        $codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { $_.MimeType -eq "image/jpeg" }
        $params = New-Object System.Drawing.Imaging.EncoderParameters 1
        $params.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter ([System.Drawing.Imaging.Encoder]::Quality), ([long]$quality)
        $bmp.Save($target, $codec, $params)
        $bmp.Dispose()
    }
    finally {
        $img.Dispose()
    }
}

# Devolve @{ url; title } da miniatura de 1920 px de um arquivo, ou $null.
function Get-FileThumb([string]$title) {
    $q = "?action=query&format=json&prop=imageinfo&iiprop=url|size|mime&iiurlwidth=$maxSide&titles=" + [uri]::EscapeDataString("File:" + $title)
    $r = Invoke-RestMethod -Uri ($api + $q) -UserAgent $userAgent -TimeoutSec 60
    foreach ($p in $r.query.pages.PSObject.Properties) {
        $page = $p.Value
        if ($null -eq $page.imageinfo) { continue }
        $ii = $page.imageinfo[0]
        if ($ii.mime -ne "image/jpeg" -or $ii.width -lt $minWidth) { continue }
        $url = if ($ii.thumburl) { $ii.thumburl } else { $ii.url }
        return @{ url = $url; title = $page.title }
    }
    return $null
}

# Procura no Commons e devolve o primeiro JPEG grande, ou $null.
function Find-Thumb([string]$text) {
    $q = "?action=query&format=json&generator=search&gsrnamespace=6&gsrlimit=10&prop=imageinfo&iiprop=url|size|mime&iiurlwidth=$maxSide&gsrsearch=" + [uri]::EscapeDataString($text)
    $r = Invoke-RestMethod -Uri ($api + $q) -UserAgent $userAgent -TimeoutSec 60
    if ($null -eq $r.query) { return $null }
    $pages = $r.query.pages.PSObject.Properties | ForEach-Object { $_.Value } | Sort-Object { $_.index }
    foreach ($page in $pages) {
        if ($null -eq $page.imageinfo) { continue }
        $ii = $page.imageinfo[0]
        if ($ii.mime -ne "image/jpeg" -or $ii.width -lt $minWidth) { continue }
        $url = if ($ii.thumburl) { $ii.thumburl } else { $ii.url }
        return @{ url = $url; title = $page.title }
    }
    return $null
}

function Download-To([string]$url, [string]$target) {
    $tmp = $target + ".part"
    $tmp2 = $target + ".recode.jpg"
    try {
        Invoke-WebRequest -Uri $url -OutFile $tmp -UserAgent $userAgent -UseBasicParsing -TimeoutSec 180
        $bytes = [IO.File]::ReadAllBytes($tmp)
        if ($bytes.Length -lt 20000 -or $bytes[0] -ne 0xFF -or $bytes[1] -ne 0xD8) { return $false }
        Save-Jpeg $tmp $tmp2
        Move-Item -Force $tmp2 $target
        return $true
    }
    finally {
        if (Test-Path $tmp) { Remove-Item -Force $tmp }
        if (Test-Path $tmp2) { Remove-Item -Force $tmp2 }
    }
}

$catalog = Get-Content -Path $catalogPath -Raw -Encoding UTF8 | ConvertFrom-Json
$ok = 0
$failed = @()
$searched = @()
$credits = @("Imagens do Wikimedia Commons (dominio publico ou NASA).", "")
$previous = @{}
if (Test-Path $creditsPath) {
    foreach ($line in Get-Content -Path $creditsPath -Encoding UTF8) {
        $parts = $line -split " \| "
        if ($parts.Count -ge 3) { $previous[$parts[0]] = $line }
    }
}

$onlyIds = @()
if ($Only) { $onlyIds = $Only.Split(",") | ForEach-Object { $_.Trim() } }

foreach ($art in $catalog.artworks) {
    $target = Join-Path $assets ($art.id + ".jpg")
    $forceThis = $Force -or ($onlyIds -contains $art.id)

    if ((Test-Path $target) -and -not $forceThis) {
        # imagens antigas grandes demais sao regravadas menores
        if ((Get-Item $target).Length -gt 600KB) {
            $tmp2 = $target + ".recode.jpg"
            Save-Jpeg $target $tmp2
            Move-Item -Force $tmp2 $target
            Write-Host ("[regravada] " + $art.id)
        }
        else {
            Write-Host ("[ja existe] " + $art.id)
        }
        $ok++
        if ($previous.ContainsKey($art.id)) { $credits += $previous[$art.id] }
        else { $credits += ($art.id + " | " + $art.artist + " | https://commons.wikimedia.org/wiki/File:" + $art.commons[0]) }
        continue
    }

    $found = $null
    foreach ($name in $art.commons) {
        try { $found = Get-FileThumb $name } catch { $found = $null }
        if ($found) {
            try { if (Download-To $found.url $target) { break } } catch { Write-Host ("[falhou] " + $name + " -> " + $_.Exception.Message) }
            $found = $null
        }
        Start-Sleep -Milliseconds 500
    }
    if (-not $found -and $art.search) {
        try { $found = Find-Thumb $art.search } catch { $found = $null }
        if ($found) {
            try {
                if (Download-To $found.url $target) { $searched += ($art.id + " -> " + $found.title) }
                else { $found = $null }
            }
            catch { $found = $null }
        }
    }

    if ($found) {
        $ok++
        $kb = [math]::Round((Get-Item $target).Length / 1KB)
        Write-Host ("[ok] " + $art.id + "  (" + $kb + " KB)  " + $found.title)
        $credits += ($art.id + " | " + $art.artist + " | https://commons.wikimedia.org/wiki/" + ($found.title -replace " ", "_"))
    }
    else {
        $failed += $art.id
        Write-Host ("[nao encontrada] " + $art.id)
    }
    Start-Sleep -Milliseconds 800
}

# apaga imagens de obras que sairam do catalogo
$ids = @{}
foreach ($art in $catalog.artworks) { $ids[$art.id + ".jpg"] = $true }
foreach ($file in Get-ChildItem -Path $assets -Filter "*.jpg") {
    if (-not $ids.ContainsKey($file.Name)) {
        Remove-Item -Force $file.FullName
        Write-Host ("[removida] " + $file.Name)
    }
}

$credits | Set-Content -Path $creditsPath -Encoding UTF8

Write-Host ""
Write-Host ("Baixadas: " + $ok + " de " + $catalog.artworks.Count)
if ($searched.Count -gt 0) {
    Write-Host "Achadas pela busca (conferir se e a obra certa):"
    $searched | ForEach-Object { Write-Host ("  " + $_) }
}
if ($failed.Count -gt 0) {
    Write-Host ("Nao encontradas (ficam fora do jogo): " + ($failed -join ", "))
}
