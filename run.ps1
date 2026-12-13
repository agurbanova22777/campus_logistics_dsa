$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
& ./build.ps1
& java -cp out clede.Main @args
if ($LASTEXITCODE -ne 0) { throw 'Application failed' }
