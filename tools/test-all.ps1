param(
    [string]$JavaHome = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$env:JAVA_HOME = (Resolve-Path -LiteralPath $JavaHome).ProviderPath
$env:GRADLE_USER_HOME = Join-Path $project '.gradle-home'

Push-Location $project
try {
    Write-Output "=== [1/3] Gradle Build, JUnit Tests, Asset & Java 8 Bytecode Verification ==="
    & .\gradlew.bat build reobfRuntimeTests --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle build/test failed: $LASTEXITCODE" }

    Write-Output "=== [2/3] Release Artifact Verification (TinkersExtraModifiers-0.1.0.jar) ==="
    & (Join-Path $PSScriptRoot 'verify-artifact.ps1') -JavaHome $env:JAVA_HOME

    Write-Output "=== [3/3] In-Game Minecraft 1.12.2 Server Runtime Integration Tests ==="
    $testRoot = Join-Path $project 'run\cleanroom-smoke'
    $serverJar = (Join-Path $project '.gradle-home\caches\retro_futura_gradle\mc-vanilla\1.12.2\server.jar').Replace('\', '/')
    $javaArgsFile = Join-Path $testRoot 'java.args'
    $javaArgsContent = Get-Content -LiteralPath $javaArgsFile -Raw
    $javaArgsContent = $javaArgsContent -replace '[^;"]+/.gradle-home/caches/retro_futura_gradle/mc-vanilla/1\.12\.2/server\.jar', $serverJar
    [IO.File]::WriteAllText($javaArgsFile, $javaArgsContent, [Text.UTF8Encoding]::new($false))

    Remove-Item -LiteralPath "$testRoot\mods\EmbossLimit-0.1.0.jar",
        "$testRoot\mods\EmbossLimit-0.1.0-runtime-tests.jar",
        "$testRoot\mods\tinkersHoemodiifer-0.1.0.jar" -Force -ErrorAction SilentlyContinue
    Copy-Item -LiteralPath "$project\build\libs\TinkersExtraModifiers-0.1.0.jar",
        "$project\build\libs\TinkersExtraModifiers-0.1.0-runtime-tests.jar" -Destination "$testRoot\mods" -Force

    Push-Location $testRoot
    try {
        & "$env:JAVA_HOME\bin\java.exe" '@java.args' 2>&1 | Tee-Object -FilePath 'console.log'
        if ($LASTEXITCODE -ne 0) { throw "Server exited with code $LASTEXITCODE" }
        if (-not (Select-String -LiteralPath 'console.log' -Pattern 'TINKERSHOEMODIFIER_RUNTIME_TESTS_PASSED' -Quiet)) {
            throw 'TinkersExtraModifiers runtime integration checks did not pass. Inspect run/cleanroom-smoke/console.log.'
        }
        if (-not (Select-String -LiteralPath 'console.log' -Pattern 'EMBOSSLIMIT_RUNTIME_TESTS_PASSED' -Quiet)) {
            throw 'EmbossLimit runtime integration checks did not pass. Inspect run/cleanroom-smoke/console.log.'
        }
    } finally { Pop-Location }

    Write-Output "ALL UNIT, ARTIFACT, AND IN-GAME INTEGRATION TESTS PASSED!"
} finally { Pop-Location }
