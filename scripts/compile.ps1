$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Remove-Item -Recurse -Force "$Root/build" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force "$Root/build/main", "$Root/build/test" | Out-Null
$MainSources = Get-ChildItem -Recurse "$Root/src/main/java" -Filter *.java | ForEach-Object FullName
& javac --release 17 -Xlint:all -Werror -d "$Root/build/main" $MainSources
$TestSources = Get-ChildItem -Recurse "$Root/src/test/java" -Filter *.java | ForEach-Object FullName
& javac --release 17 -Xlint:all -Werror -cp "$Root/build/main" -d "$Root/build/test" $TestSources
