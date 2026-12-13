$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
& ./build.ps1
foreach ($suite in @('AllTests','TreeListTests','AlgorithmTests')) {
    & java -cp out "clede.test.$suite"
    if ($LASTEXITCODE -ne 0) { throw "$suite failed" }
}
