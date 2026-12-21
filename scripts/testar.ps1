$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'compilar.ps1')
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
$raiz = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$cp = (Join-Path $raiz 'build/classes') + [IO.Path]::PathSeparator + (Join-Path $raiz 'build/test-classes')
& java -cp $cp br.edu.calculadorarmi.TesteCalculadora
exit $LASTEXITCODE
