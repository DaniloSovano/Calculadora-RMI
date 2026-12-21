$ErrorActionPreference = 'Stop'
$raiz = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$origens = @(Get-ChildItem (Join-Path $raiz 'src/main/java') -Recurse -Filter '*.java' | ForEach-Object FullName)
$testes = @(Get-ChildItem (Join-Path $raiz 'src/test/java') -Recurse -Filter '*.java' | ForEach-Object FullName)
$classes = Join-Path $raiz 'build/classes'
$classesTeste = Join-Path $raiz 'build/test-classes'
New-Item -ItemType Directory -Force $classes, $classesTeste | Out-Null
& javac -encoding UTF-8 -d $classes @origens
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& javac -encoding UTF-8 -cp $classes -d $classesTeste @testes
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host 'Compilação concluída.'
