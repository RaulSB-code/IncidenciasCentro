Set-Location $PSScriptRoot
if (!(Test-Path jwt-local.properties)) {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $rng.Dispose()
    ('jwt.secret=' + [Convert]::ToBase64String($bytes)) | Set-Content jwt-local.properties -Encoding ascii
}
Write-Host 'Clave local preparada. No subir jwt-local.properties a Git.'
