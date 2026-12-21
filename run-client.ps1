Set-Location $PSScriptRoot
Remove-Item ".\swissbel-client\bin\*" -Recurse -Force -ErrorAction SilentlyContinue

$clientFiles = Get-ChildItem -Recurse -Filter *.java ".\swissbel-client\src" |
    Where-Object { $_.FullName -notmatch '\\org\\java_websocket\\' } |
    ForEach-Object { $_.FullName }

javac -encoding UTF-8 -cp "swissbel-client/lib/*" -d swissbel-client/bin $clientFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

java -cp "swissbel-client/bin;swissbel-client/lib/*" SwissBelApp
