# Compiles Bench.java into run/client/mods/modbench.jar using this workspace's compiled MC+Forge jar.
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..\..\..')).Path
$benchDir = Join-Path $root 'run\client\bench'
$modsDir = Join-Path $root 'run\client\mods'
$scenDir = Join-Path $benchDir 'scenarios'
New-Item -ItemType Directory -Force $benchDir, $modsDir, $scenDir, (Join-Path $benchDir 'screenshots') | Out-Null

$mcJar = Join-Path $root 'build\rfg\recompiled_minecraft-1.7.10.jar'
if (-not (Test-Path $mcJar)) {
    throw "Missing $mcJar. Run './gradlew compileJava' first."
}

$tmpOut = Join-Path $benchDir '_classes'
if (Test-Path $tmpOut) { Remove-Item -Recurse -Force $tmpOut }
New-Item -ItemType Directory -Force $tmpOut | Out-Null

$benchSrc = Join-Path $PSScriptRoot 'Bench.java'
& javac --release 8 -cp $mcJar -d $tmpOut $benchSrc
if ($LASTEXITCODE -ne 0) { throw "javac failed with code $LASTEXITCODE" }

$outJar = Join-Path $modsDir 'modbench.jar'
& jar cf $outJar -C $tmpOut .
Remove-Item -Recurse -Force $tmpOut

Copy-Item -Force $benchSrc (Join-Path $benchDir 'Bench.java')
Copy-Item -Force (Join-Path $PSScriptRoot 'lib.js') (Join-Path $benchDir 'lib.js')
Copy-Item -Force (Join-Path $PSScriptRoot 'smoke_client.js') (Join-Path $scenDir 'smoke_client.js')
Copy-Item -Force (Join-Path $PSScriptRoot 'multiplayer_sync.js') (Join-Path $scenDir 'multiplayer_sync.js')
Write-Output "Built $outJar and synced bench helpers."
