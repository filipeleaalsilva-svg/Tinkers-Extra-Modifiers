param(
    [string]$JavaHome = "$env:USERPROFILE\.cleanroom\java\azul_zulu-25\zulu25.28.85-ca-jdk25.0.0-win_x64",
    [string]$CleanroomRoot = "$env:USERPROFILE\.cleanroom\relauncher",
    [string]$AssetsPath = "$env:APPDATA\PrismLauncher\assets"
)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$testRoot = Join-Path $project 'run\cleanroom-client'
$serverRoot = Join-Path $project 'run\cleanroom-smoke'
New-Item -ItemType Directory -Force -Path "$testRoot\mods","$testRoot\config" | Out-Null
foreach ($name in @('Mantle-1.12-1.3.3.55.jar','TinkersAntique-1.12.2-2.13.0.210.jar',
        'tconmodmod-1.12.2-1.0.5.jar','AntiqueArmory-1.12.2-1.3.0.jar',
        'tconevo-1.12.2-1.1.7.jar','libnine-1.12.2-1.2.2.jar','+Fugue-0.24.4.jar','Scalar Legacy-1.0.1.jar')) {
    Copy-Item -LiteralPath "$serverRoot\mods\$name" -Destination "$testRoot\mods"
}
Copy-Item -LiteralPath "$project\build\libs\TinkersExtraModifiers-0.2.0.jar","$project\build\libs\TinkersExtraModifiers-0.2.0-runtime-tests.jar" -Destination "$testRoot\mods"
Copy-Item -LiteralPath "$serverRoot\config\tconmodmod.cfg","$serverRoot\config\fugue.cfg" -Destination "$testRoot\config"
$classpath = [Collections.Generic.List[string]]::new()
foreach ($metadataName in @('net.minecraftforge.json','org.lwjgl3.json','net.minecraft.json')) {
    $metadata = Get-Content -LiteralPath "$CleanroomRoot\0.6.11-alpha\$metadataName" -Raw | ConvertFrom-Json
    foreach ($library in $metadata.libraries) {
        if ($library.name -match ':natives-' -and $library.name -notmatch ':natives-windows$') { continue }
        $relative = $library.downloads.artifact.path
        if (-not $relative) {
            $parts = $library.name.Split(':')
            $relative = $parts[0].Replace('.', '/') + '/' + $parts[1] + '/' + $parts[2] + '/' + $parts[1] + '-' + $parts[2] + '.jar'
        }
        $file = Join-Path "$CleanroomRoot\libraries" $relative
        if (Test-Path -LiteralPath $file) { $classpath.Add($file) }
    }
}
$clientJar = "$project\.gradle-home\caches\retro_futura_gradle\mc-vanilla\1.12.2\client.jar"
if (-not (Test-Path -LiteralPath $clientJar)) { throw "Missing Minecraft client jar: $clientJar" }
$classpath.Add($clientJar)
$arguments = @('--enable-native-access=ALL-UNNAMED','-Xmx3G','-Dfile.encoding=UTF-8',
    '-Dembosslimit.clientTests=true','-Dfml.queryResult=confirm',
    '-cp',('"' + (($classpath | Select-Object -Unique) -join ';').Replace('\','/') + '"'),
    'top.outlands.foundation.boot.Foundation','--tweakClass','net.minecraftforge.fml.common.launcher.FMLTweaker',
    '--username','EmbossLimitTest','--version','1.12.2','--gameDir',('"'+$testRoot.Replace('\','/')+'"'),
    '--assetsDir',('"'+$AssetsPath.Replace('\','/')+'"'),'--assetIndex','1.12','--uuid','00000000000000000000000000000001',
    '--accessToken','0','--userType','legacy','--width','960','--height','540')
[IO.File]::WriteAllLines("$testRoot\java.args", [string[]]$arguments, [Text.UTF8Encoding]::new($false))
Push-Location $testRoot
try {
    & "$JavaHome\bin\java.exe" '@java.args' 2>&1 | Tee-Object -FilePath 'console.log'
    if ($LASTEXITCODE -ne 0) { throw "Client exited with code $LASTEXITCODE" }
    if (-not (Select-String -LiteralPath 'console.log' -Pattern 'EMBOSSLIMIT_CLIENT_TESTS_PASSED' -Quiet)) {
        throw 'Client checks did not finish successfully. Inspect run/cleanroom-client/console.log.'
    }
} finally { Pop-Location }
