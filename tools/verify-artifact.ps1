param(
    [Parameter(Mandatory=$true)][string]$JavaHome,
    [string]$JarPath,
    [string]$ReportPath
)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
if (-not $JarPath) { $JarPath = Join-Path $project 'build\libs\TinkersExtraModifiers-0.2.0.jar' }
if (-not $ReportPath) { $ReportPath = Join-Path $project 'build\reports\javap' }
$JarPath = (Resolve-Path -LiteralPath $JarPath).ProviderPath
New-Item -ItemType Directory -Force -Path $ReportPath | Out-Null
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::OpenRead($JarPath)
try {
    $names = @($zip.Entries | ForEach-Object FullName)
    foreach ($item in @('embossment_expander_1','embossment_expander_2','pickaxe_tiller','ender_traveler','magnet','silk_fortune_harmony','reach_gear_1','reach_gear_2','excavation_gear_1','excavation_gear_2')) {
        foreach ($resource in @("assets/embosslimit/models/item/$item.json",
                "assets/embosslimit/textures/items/$item.png",
                "assets/embosslimit/recipes/$item.json")) {
            if ($resource -notin $names) { throw "Missing resource: $resource" }
        }
    }
    foreach ($resource in @(
            'assets/embosslimit/blockstates/modifier_removal_bench.json',
            'assets/embosslimit/models/block/modifier_removal_bench.json',
            'assets/embosslimit/models/item/modifier_removal_bench.json',
            'assets/embosslimit/recipes/modifier_removal_bench.json',
            'assets/embosslimit/textures/blocks/modifier_removal_bench_top.png',
            'assets/embosslimit/textures/blocks/modifier_removal_bench_side.png',
            'assets/embosslimit/textures/blocks/modifier_removal_bench_bottom.png',
            'assets/embosslimit/blockstates/seared_redstone_controller.json',
            'assets/embosslimit/models/block/seared_redstone_controller.json',
            'assets/embosslimit/models/block/seared_redstone_controller_powered.json',
            'assets/embosslimit/models/item/seared_redstone_controller.json',
            'assets/embosslimit/recipes/seared_redstone_controller.json',
            'assets/embosslimit/textures/blocks/seared_redstone_controller.png',
            'assets/embosslimit/textures/blocks/seared_redstone_controller_active.png',
            'assets/embosslimit/blockstates/seared_monitor_controller.json',
            'assets/embosslimit/models/block/seared_monitor_controller.json',
            'assets/embosslimit/models/block/seared_monitor_controller_active.json',
            'assets/embosslimit/models/item/seared_monitor_controller.json',
            'assets/embosslimit/recipes/seared_monitor_controller.json',
            'assets/embosslimit/textures/blocks/seared_monitor_front_off.png',
            'assets/embosslimit/textures/blocks/seared_monitor_front_on.png',
            'assets/embosslimit/textures/blocks/seared_monitor_side.png',
            'assets/embosslimit/textures/blocks/seared_monitor_top.png',
            'assets/embosslimit/textures/gui/seared_monitor_controller.png',
            'assets/embosslimit/blockstates/tool_cosmetic_bench.json',
            'assets/embosslimit/models/block/tool_cosmetic_bench.json',
            'assets/embosslimit/models/item/tool_cosmetic_bench.json',
            'assets/embosslimit/recipes/tool_cosmetic_bench.json',
            'assets/embosslimit/textures/blocks/tool_cosmetic_bench_top.png',
            'assets/embosslimit/textures/blocks/tool_cosmetic_bench_side.png',
            'assets/embosslimit/textures/blocks/tool_cosmetic_bench_bottom.png',
            'assets/embosslimit/textures/gui/tool_cosmetic_bench.png')) {
        if ($resource -notin $names) { throw "Missing resource: $resource" }
    }
    if ('assets/embosslimit/models/item/aetherullyn_ingot.json' -notin $names) { throw 'Missing resource: aetherullyn_ingot item model' }
    if ('assets/embosslimit/textures/items/aetherullyn_ingot.png' -notin $names) { throw 'Missing resource: aetherullyn_ingot texture' }
    if ('assets/embosslimit/recipes/aetherullyn_ingot_from_block.json' -notin $names) { throw 'Missing resource: aetherullyn_ingot_from_block.json' }
    if ('assets/embosslimit/recipes/aetherullyn_block.json' -notin $names) { throw 'Missing resource: aetherullyn_block.json' }
    if ('assets/embosslimit/blockstates/aetherullyn_block.json' -notin $names) { throw 'Missing resource: aetherullyn_block blockstate' }
    if ('assets/embosslimit/models/block/aetherullyn_block.json' -notin $names) { throw 'Missing resource: aetherullyn_block block model' }
    if ('assets/embosslimit/models/item/aetherullyn_block.json' -notin $names) { throw 'Missing resource: aetherullyn_block item model' }
    if ('assets/embosslimit/textures/blocks/aetherullyn_block.png' -notin $names) { throw 'Missing resource: aetherullyn_block texture' }
    foreach ($entry in $zip.Entries | Where-Object FullName -Like '*.class') {
        if (-not $entry.FullName.StartsWith('br/filipe/embosslimit/') -or $entry.FullName -match '/(?:RuntimeChecks|ClientChecks)(?:\$.*)?\.class$') {
            throw "Unexpected class in release: $($entry.FullName)"
        }
        $stream = $entry.Open()
        try {
            $header = [byte[]]::new(8)
            if ($stream.Read($header,0,8) -ne 8 -or ($header[6]*256+$header[7]) -ne 52) {
                throw "Invalid Java 8 class: $($entry.FullName)"
            }
        } finally { $stream.Dispose() }
        $class = $entry.FullName.Replace('/','.').Replace('.class','')
        $report = & "$JavaHome\bin\javap.exe" -classpath $JarPath -p -c -s -verbose $class
        if ($LASTEXITCODE -ne 0) { throw "javap failed: $class" }
        $report | Set-Content -LiteralPath (Join-Path $ReportPath (($class.Split('.')[-1])+'.txt')) -Encoding utf8NoBOM
        if ($report -match 'IForgeRegistry\.registerAll:') { throw 'Unexpected registerAll invocation' }
    }
} finally { $zip.Dispose() }
$hash = (Get-FileHash -LiteralPath $JarPath -Algorithm SHA256).Hash.ToLowerInvariant()
"$hash  $([IO.Path]::GetFileName($JarPath))" | Set-Content -LiteralPath "$JarPath.sha256" -Encoding ascii
Write-Output "Verified release classes, resources and Java 8 bytecode. SHA-256: $hash"
