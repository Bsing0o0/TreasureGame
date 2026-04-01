$ErrorActionPreference = "Stop"

# Run from project root (parent of .vscode)
Set-Location (Split-Path -Parent $PSScriptRoot)

if (Test-Path bin) {
    Remove-Item -Recurse -Force bin
}

New-Item -ItemType Directory -Path bin | Out-Null

$javacCmd = (Get-Command javac -ErrorAction SilentlyContinue).Source
if (-not $javacCmd) {
    $javacCmd = "C:\Program Files\Java\jdk-26\bin\javac.exe"
}

$javaCmd = (Get-Command java -ErrorAction SilentlyContinue).Source
if (-not $javaCmd) {
    $javaCmd = "C:\Program Files\Java\jdk-26\bin\java.exe"
}

& $javacCmd -d bin src\module-info.java src\main\*.java src\entities\*.java
Copy-Item -Recurse -Force res\* bin\
& $javaCmd -p bin -m Treasuregame/main.main
