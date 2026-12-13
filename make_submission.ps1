param([Parameter(Mandatory=$true)][ValidatePattern('^[0-9]+$')][string]$Group)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$testOutput = & ./test.ps1 2>&1 | ForEach-Object { "$_" }
$testOutput | ForEach-Object { Write-Host $_ }
$testOutput | Set-Content -Path test-output.txt -Encoding utf8
$paths = @('src','test','build.sh','run.sh','test.sh','test_trees.sh','build.ps1','run.ps1','test.ps1','make_submission.ps1','make_submission.sh','README.md','demo.txt','demo_buildings.txt','demo_algorithms.txt','test-output.txt')
Compress-Archive -Path $paths -DestinationPath "Group$Group-Source.zip" -Force
Write-Host "Created Group$Group-Source.zip"
