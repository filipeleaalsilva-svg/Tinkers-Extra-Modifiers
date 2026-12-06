param([string]$JavaHome = $env:JAVA_HOME, [string]$ModsPath, [string]$ForgeJar)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
if (-not $JavaHome -or -not (Test-Path -LiteralPath "$JavaHome\bin\java.exe")) {
    throw 'Specify -JavaHome with a JDK supported by Gradle 9.7 (tested with JDK 25).'
}
$env:JAVA_HOME = (Resolve-Path -LiteralPath $JavaHome).ProviderPath
$env:GRADLE_USER_HOME = Join-Path $project '.gradle-home'
New-Item -ItemType Directory -Force -Path "$project\libs" | Out-Null
if ($ModsPath) {
    foreach ($name in @('Mantle-1.12-1.3.3.55.jar','TinkersAntique-1.12.2-2.13.0.210.jar','tconmodmod-1.12.2-1.0.5.jar')) {
        Copy-Item -LiteralPath (Join-Path $ModsPath $name) -Destination "$project\libs\$name"
    }
}
if ($ForgeJar) { Copy-Item -LiteralPath $ForgeJar -Destination "$project\libs\forge-1.12.2-14.23.5.2864-universal.jar" }
Push-Location $project
try {
    & .\gradlew.bat clean build reobfRuntimeTests --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed: $LASTEXITCODE" }
} finally { Pop-Location }
