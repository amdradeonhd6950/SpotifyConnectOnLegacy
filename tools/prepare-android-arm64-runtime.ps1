param(
    [string] $PackageCache = (Join-Path $PSScriptRoot '../app/build/tmp/v20-android-runtime')
)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$project = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$lockPath = Join-Path $PSScriptRoot 'android-arm64-runtime-lock.json'
$lock = Get-Content -LiteralPath $lockPath -Raw | ConvertFrom-Json
$assetDirectory = Join-Path $project 'app/src/universal/assets/soloist-runtime/android/arm64'
$stage = Join-Path $PackageCache ('assemble-' + [guid]::NewGuid().ToString('N'))
$bundle = Join-Path $stage 'bundle'
[IO.Directory]::CreateDirectory($bundle) | Out-Null

function Invoke-ArchiveTool {
    param([string[]] $Flags)
    $output = @(& tar.exe @Flags)
    if ($LASTEXITCODE -ne 0) { throw "tar failed: $($Flags -join ' ')" }
    return $output
}

try {
    foreach ($package in $lock.packages) {
        $deb = Join-Path $PackageCache ($package.name + '.deb')
        if (!(Test-Path -LiteralPath $deb) -or (Get-FileHash -LiteralPath $deb).Hash -ine $package.sha256) {
            $client = New-Object Net.WebClient
            try { $client.DownloadFile($package.url, $deb) } finally { $client.Dispose() }
        }
        if ((Get-FileHash -LiteralPath $deb).Hash -ine $package.sha256) {
            throw "Unexpected SHA-256 for $($package.name)"
        }
        $directory = Join-Path $stage $package.name
        [IO.Directory]::CreateDirectory($directory) | Out-Null
        $payload = @(Invoke-ArchiveTool -Flags @('-tf', $deb) | Where-Object { $_ -like 'data.tar.*' })
        if ($payload.Length -ne 1) { throw "Package payload missing: $($package.name)" }
        Invoke-ArchiveTool -Flags @('-xf', $deb, '-C', $directory, '--', $payload[0]) | Out-Null
        $files = @($lock.files | Where-Object { $_.package -eq $package.name })
        $entries = @($files | ForEach-Object { $_.source } | Sort-Object -Unique)
        $archive = Join-Path $directory $payload[0]
        Invoke-ArchiveTool -Flags (@('-xf', $archive, '-C', $directory, '--') + $entries) | Out-Null
        foreach ($file in $files) {
            $source = Join-Path $directory $file.source
            $target = Join-Path $bundle $file.destination
            [IO.Directory]::CreateDirectory((Split-Path -Parent $target)) | Out-Null
            [IO.File]::Copy($source, $target)
        }
    }

    # The app launches the Linux client from its own Ubuntu runtime directory.
    # Keep the ELF layout and redirect only the packaged libc's resolver file.
    $libcPath = Join-Path $bundle 'glibc/lib/libc.so.6'
    $libc = [IO.File]::ReadAllBytes($libcPath)
    $text = [Text.Encoding]::ASCII.GetString($libc)
    $original = '/data/data/com.termux/files/usr/glibc/etc/resolv.conf' + [char]0
    $offset = $text.IndexOf($original, [StringComparison]::Ordinal)
    if ($offset -lt 0 -or $text.IndexOf($original, $offset + 1, [StringComparison]::Ordinal) -ge 0) {
        throw 'Unexpected resolver string in the pinned ARM64 libc.'
    }
    $relative = [Text.Encoding]::ASCII.GetBytes('etc/resolv.conf' + [char]0)
    [Array]::Copy($relative, 0, $libc, $offset, $relative.Length)
    [IO.File]::WriteAllBytes($libcPath, $libc)

    $licenses = Join-Path $bundle 'licenses'
    [IO.File]::Copy($lockPath, (Join-Path $licenses 'package-sources.json'))
    $sourceNotes = @(
        'PulseAudio 17.0-5 and supporting libraries: https://github.com/termux/termux-packages'
        'PulseAudio upstream source: https://github.com/pulseaudio/pulseaudio/tree/v17.0'
        'GNU libc 2.44 Android port: https://github.com/termux/glibc-packages/tree/main/gpkg/glibc'
        'GNU libc upstream source: https://ftp.gnu.org/gnu/libc/glibc-2.44.tar.xz'
        'Local change to libc.so.6: its resolver configuration path is relative to the app-managed runtime.'
        'Package versions, checksums, and extracted files are in package-sources.json.'
    )
    [IO.File]::WriteAllLines((Join-Path $licenses 'SOURCE.txt'), $sourceNotes)

    [IO.Directory]::CreateDirectory($assetDirectory) | Out-Null
    $temporary = Join-Path $stage 'direct-runtime-v1.tar.gz'
    Invoke-ArchiveTool -Flags @('-czf', $temporary, '-C', $bundle, '--', 'pulse', 'glibc', 'licenses') | Out-Null
    Invoke-ArchiveTool -Flags @('-tf', $temporary) | Out-Null
    $asset = Join-Path $assetDirectory 'direct-runtime-v1.tar'
    [IO.File]::Copy($temporary, $asset, $true)
    Get-Item -LiteralPath $asset | Select-Object FullName, Length
} finally {
    Remove-Item -LiteralPath $stage -Recurse -Force
}
