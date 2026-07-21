$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
& "$Root/scripts/compile.ps1"
Set-Location $Root
if ($args.Count -eq 0) { $args = @("demo") }
& java -cp "$Root/build/main" dev.modular.showcase.bootstrap.Main @args
