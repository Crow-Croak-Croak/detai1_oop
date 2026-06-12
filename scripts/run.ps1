$ErrorActionPreference = "Stop"

if (Test-Path -LiteralPath "out") {
    Remove-Item -LiteralPath "out" -Recurse -Force
}

New-Item -ItemType Directory -Path "out" | Out-Null

$sources = Get-ChildItem -Recurse -Path "src/main/java" -Filter "*.java" | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d out $sources
java -cp out app.Main
