param([Parameter(Mandatory=$true)][string]$JavaHome)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$dist = Join-Path $project 'dist'
New-Item -ItemType Directory -Force -Path $dist | Out-Null
& (Join-Path $PSScriptRoot 'verify-artifact.ps1') -JavaHome $JavaHome
Copy-Item -LiteralPath "$project\build\libs\TinkersExtraModifiers-0.2.0.jar","$project\build\libs\TinkersExtraModifiers-0.2.0.jar.sha256" -Destination $dist
$zipFile = Join-Path $dist 'TinkersExtraModifiers-0.2.0-project.zip'
$paths = @('build.gradle','settings.gradle','gradle.properties','gradlew','gradlew.bat','.gitignore',
    'README.md','CHANGELOG.md','LICENSE','libs\README.md','gradle','src','tools','docs','curseforge')
Add-Type -AssemblyName System.IO.Compression.FileSystem
$output = [IO.File]::Open($zipFile, [IO.FileMode]::Create, [IO.FileAccess]::ReadWrite, [IO.FileShare]::None)
$zip = [IO.Compression.ZipArchive]::new($output, [IO.Compression.ZipArchiveMode]::Create)
try {
    foreach ($path in $paths) {
        foreach ($file in Get-ChildItem -LiteralPath (Join-Path $project $path) -File -Recurse) {
            $relative = $file.FullName.Substring($project.Length + 1).Replace('\','/')
            [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $file.FullName, $relative) | Out-Null
        }
    }
} finally { $zip.Dispose(); $output.Dispose() }
Get-FileHash -LiteralPath "$dist\TinkersExtraModifiers-0.2.0.jar",$zipFile -Algorithm SHA256 |
    ForEach-Object { $_.Hash.ToLowerInvariant() + '  ' + [IO.Path]::GetFileName($_.Path) } |
    Set-Content -LiteralPath "$dist\SHA256SUMS.txt" -Encoding ascii
Write-Output "Release and source project packaged in $dist"
