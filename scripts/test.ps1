$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
& "$Root/scripts/compile.ps1"
Set-Location $Root
& java -cp "$Root/build/main;$Root/build/test" dev.modular.showcase.testsupport.TestLauncher @args
