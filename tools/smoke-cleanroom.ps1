param(
    [Parameter(Mandatory=$true)][string]$ModsPath,
    [Parameter(Mandatory=$true)][string]$AcceptedEulaFile,
    [string]$JavaHome = "$env:USERPROFILE\.cleanroom\java\azul_zulu-25\zulu25.28.85-ca-jdk25.0.0-win_x64",
    [string]$CleanroomRoot = "$env:USERPROFILE\.cleanroom\relauncher"
)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$testRoot = Join-Path $project 'run\cleanroom-smoke'
if (-not (Select-String -LiteralPath $AcceptedEulaFile -Pattern '^eula=true$' -Quiet)) {
    throw 'Supply an existing EULA file accepted by the user. This script does not accept the EULA.'
}
New-Item -ItemType Directory -Force -Path "$testRoot\mods","$testRoot\config" | Out-Null
foreach ($name in @('Mantle-1.12-1.3.3.55.jar','TinkersAntique-1.12.2-2.13.0.209.jar',
        'tconmodmod-1.12.2-1.0.5.jar','AntiqueArmory-1.12.2-1.3.0.jar',
        'tconevo-1.12.2-1.1.7.jar','libnine-1.12.2-1.2.2.jar',
        '+Fugue-0.24.4.jar','Scalar Legacy-1.0.1.jar')) {
    Copy-Item -LiteralPath (Join-Path $ModsPath $name) -Destination "$testRoot\mods"
}
Copy-Item -LiteralPath (Join-Path (Split-Path $ModsPath -Parent) 'config\fugue.cfg') -Destination "$testRoot\config\fugue.cfg"
Copy-Item -LiteralPath "$project\build\libs\TinkersExtraModifiers-0.1.0.jar","$project\build\libs\TinkersExtraModifiers-0.1.0-runtime-tests.jar" -Destination "$testRoot\mods"
Copy-Item -LiteralPath $AcceptedEulaFile -Destination "$testRoot\eula.txt"
@'
general {
    B:globalUnlimitedEmboss=false
    B:globalUnlimitedEmbossConArm=false
}
'@ | Set-Content -LiteralPath "$testRoot\config\tconmodmod.cfg" -Encoding ascii
@'
level-name=embosslimit-test-world
level-type=FLAT
generate-structures=false
server-ip=127.0.0.1
server-port=25578
online-mode=false
view-distance=2
spawn-protection=0
max-tick-time=180000
allow-nether=false
'@ | Set-Content -LiteralPath "$testRoot\server.properties" -Encoding ascii
$metadata = Get-Content -LiteralPath "$CleanroomRoot\0.6.11-alpha\net.minecraftforge.json" -Raw | ConvertFrom-Json
$classpath = [Collections.Generic.List[string]]::new()
$classpath.Add("$CleanroomRoot\libraries\com\cleanroommc\cleanroom\0.6.11-alpha\cleanroom-0.6.11-alpha.jar")
foreach ($library in $metadata.libraries) {
    $relative = $library.downloads.artifact.path
    if (-not $relative) {
        $parts = $library.name.Split(':')
        $relative = $parts[0].Replace('.', '/') + '/' + $parts[1] + '/' + $parts[2] + '/' + $parts[1] + '-' + $parts[2] + '.jar'
    }
    $file = Join-Path "$CleanroomRoot\libraries" $relative
    if (Test-Path -LiteralPath $file) { $classpath.Add($file) }
}
$classpath.Add("$project\.gradle-home\caches\retro_futura_gradle\mc-vanilla\1.12.2\server.jar")
foreach ($entry in $classpath) { if (-not (Test-Path -LiteralPath $entry)) { throw "Missing runtime library: $entry" } }
$arguments = @('--enable-native-access=ALL-UNNAMED','-Xmx2G','-Dfile.encoding=UTF-8',
    '-Dembosslimit.runtimeTests=true','-Dfml.queryResult=confirm','-Dterminal.jline=false',
    '-cp',('"' + (($classpath | Select-Object -Unique) -join ';').Replace('\','/') + '"'),
    'net.minecraftforge.fml.relauncher.ServerLaunchWrapper','nogui')
[IO.File]::WriteAllLines("$testRoot\java.args", [string[]]$arguments, [Text.UTF8Encoding]::new($false))
Push-Location $testRoot
try {
    & "$JavaHome\bin\java.exe" '@java.args' 2>&1 | Tee-Object -FilePath 'console.log'
    if ($LASTEXITCODE -ne 0) { throw "Cleanroom exited with code $LASTEXITCODE" }
    if (-not (Select-String -LiteralPath 'console.log' -Pattern 'EMBOSSLIMIT_RUNTIME_TESTS_PASSED' -Quiet)) {
        throw 'Runtime checks did not finish successfully. Inspect run/cleanroom-smoke/console.log.'
    }
} finally { Pop-Location }
