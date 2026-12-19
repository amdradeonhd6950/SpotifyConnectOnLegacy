param([string]$Zig = 'zig')

$ErrorActionPreference = 'Stop'
$source = Join-Path $PSScriptRoot 'pulseaudio-mutex-compat.c'
$root = Split-Path -Parent $PSScriptRoot
$outputDirectory = Join-Path $root 'runtime/base-assets/arm32-runtime'
[void][IO.Directory]::CreateDirectory($outputDirectory)
$output = Join-Path $outputDirectory 'libpulse_mutex_compat.so'

$compiler = (Get-Command $Zig -CommandType Application).Source
$headers = Join-Path (Split-Path -Parent $compiler) 'lib/libc/include'

& $compiler cc -target arm-linux-musleabihf -mcpu=cortex_a8 -mfpu=vfpv3-d16 -Os -Wall -Wextra -Werror `
    -isystem (Join-Path $headers 'arm-linux-musl') `
    -isystem (Join-Path $headers 'generic-musl') `
    -isystem (Join-Path $headers 'any-linux-any') `
    -fPIC -shared -nostdlib '-Wl,--hash-style=sysv' '-Wl,--strip-all' `
    -o $output $source
if ($LASTEXITCODE -ne 0) { throw 'Failed to build the ARM32 PulseAudio mutex compatibility library.' }
