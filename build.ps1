$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Path out -Force | Out-Null
$sources = Get-ChildItem src,test -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
& javac -encoding UTF-8 -Xlint:all -d out $sources
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
Write-Host 'Build OK'
