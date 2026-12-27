# Extracts ref/assets/, ref/data/, ref/version.json and decompiles ref/client.jar (+ server-only classes from ref/server.jar) into ref/src/ using Vineflower.
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..\..\..')).Path
$refDir = Join-Path $root 'ref'
$clientJar = Join-Path $refDir 'client.jar'
$serverJar = Join-Path $refDir 'server.jar'

if (-not (Test-Path $clientJar)) { throw "Missing $clientJar" }

# Locate Vineflower jar from local Gradle cache
$vf = Get-ChildItem -Recurse -Filter 'vineflower-*.jar' "$env:USERPROFILE\.gradle\caches" -ErrorAction SilentlyContinue |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1 -ExpandProperty FullName
if (-not $vf) { throw "Vineflower jar not found in $env:USERPROFILE\.gradle\caches" }
Write-Output "Using Vineflower: $vf"

# 1. Extract assets/, data/, version.json from client.jar
Push-Location $refDir
& jar xf client.jar assets data version.json
Pop-Location

# 2. Extract classes from client.jar (and optional server-only classes + libraries from server.jar)
Add-Type -AssemblyName System.IO.Compression.FileSystem
$workDir = Join-Path $refDir 'work'
$classesDir = Join-Path $workDir 'classes'
if (Test-Path $workDir) { Remove-Item -Recurse -Force $workDir }
New-Item -ItemType Directory -Force $classesDir, (Join-Path $refDir 'src') | Out-Null

$clientZip = [System.IO.Compression.ZipFile]::OpenRead($clientJar)
$clientClasses = New-Object 'System.Collections.Generic.HashSet[string]'
foreach ($e in $clientZip.Entries) {
    if ($e.FullName.EndsWith('.class') -and ($e.FullName.StartsWith('net/minecraft/') -or $e.FullName.StartsWith('com/mojang/'))) {
        [void]$clientClasses.Add($e.FullName)
        $dest = Join-Path $classesDir $e.FullName
        $dir = Split-Path $dest -Parent
        if (-not (Test-Path $dir)) { [void][System.IO.Directory]::CreateDirectory($dir) }
        [System.IO.Compression.ZipFileExtensions]::ExtractToFile($e, $dest, $true)
    }
}
$clientZip.Dispose()

$libArgs = @()
$serverOnlyCount = 0
if (Test-Path $serverJar) {
    Push-Location $workDir
    & jar xf $serverJar META-INF/versions.list META-INF/libraries
    $verLine = (Get-Content META-INF/versions.list | Select-Object -First 1) -split "`t"
    $bundledServerRel = "META-INF/versions/$($verLine[2])"
    & jar xf $serverJar $bundledServerRel
    Pop-Location

    $bundledServerJar = Join-Path $workDir $bundledServerRel
    if (Test-Path $bundledServerJar) {
        $serverZip = [System.IO.Compression.ZipFile]::OpenRead($bundledServerJar)
        foreach ($e in $serverZip.Entries) {
            if ($e.FullName.EndsWith('.class') -and ($e.FullName.StartsWith('net/minecraft/') -or $e.FullName.StartsWith('com/mojang/')) -and (-not $clientClasses.Contains($e.FullName))) {
                $dest = Join-Path $classesDir $e.FullName
                $dir = Split-Path $dest -Parent
                if (-not (Test-Path $dir)) { [void][System.IO.Directory]::CreateDirectory($dir) }
                [System.IO.Compression.ZipFileExtensions]::ExtractToFile($e, $dest, $true)
                $serverOnlyCount++
            }
        }
        $serverZip.Dispose()
    }
    Get-ChildItem -Recurse -Filter '*.jar' (Join-Path $workDir 'META-INF\libraries') -ErrorAction SilentlyContinue |
        ForEach-Object { $libArgs += "-e=$($_.FullName)" }
}

Write-Output "Decompiling $($clientClasses.Count) client/common classes + $serverOnlyCount server-only classes..."
& java -Xmx4g -jar $vf -dgs=1 -rsy=1 -jrt=1 -log=WARN -thr=8 @libArgs $classesDir (Join-Path $refDir 'src')
if ($LASTEXITCODE -ne 0) { throw "Vineflower failed with code $LASTEXITCODE" }

Remove-Item -Recurse -Force $workDir -ErrorAction SilentlyContinue
$javaCount = (Get-ChildItem -Recurse -Filter '*.java' (Join-Path $refDir 'src')).Count
Write-Output "DONE! Decompiled $javaCount Java files into $refDir\src"
