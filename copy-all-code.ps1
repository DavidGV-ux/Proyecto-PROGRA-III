# Copiar todos los archivos Java al portapapeles
Get-ChildItem -Path ".\src" -Recurse -Include *.java | 
    Get-Content | 
    Set-Clipboard

Write-Host "✅ Todo el código Java copiado al portapapeles"
