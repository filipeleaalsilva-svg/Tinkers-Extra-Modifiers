param([Parameter(Mandatory=$true)][string]$JavaHome)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$env:JAVA_HOME = (Resolve-Path -LiteralPath $JavaHome).ProviderPath
$env:GRADLE_USER_HOME = Join-Path $project '.gradle-home'
$results = @()
Push-Location $project
try {
    foreach ($attempt in 1,2) {
        $log = Join-Path $project "docs\build-clean-$attempt.log"
        & .\gradlew.bat clean build reobfRuntimeTests --console=plain *> $log
        if ($LASTEXITCODE -ne 0) { Get-Content -LiteralPath $log -Tail 30; throw "Clean build $attempt failed" }
        $hash = (Get-FileHash -LiteralPath 'build\libs\EmbossLimit-0.1.0.jar' -Algorithm SHA256).Hash.ToLowerInvariant()
        $results += [PSCustomObject]@{build=$attempt;sha256=$hash}
        Write-Output "Clean build $attempt passed: $hash"
    }
    if ($results[0].sha256 -ne $results[1].sha256) { throw 'Clean builds are not reproducible' }
    $results | ConvertTo-Json | Set-Content -LiteralPath 'docs\REPRODUCIBILITY.json' -Encoding utf8NoBOM
    Write-Output 'REPRODUCIBLE_BUILDS_PASSED'
} finally { Pop-Location }
