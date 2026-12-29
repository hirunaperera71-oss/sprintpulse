[CmdletBinding()]
param(
    [string]$OutputDirectory = (Join-Path $PSScriptRoot ".")
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command openssl -ErrorAction SilentlyContinue)) {
    throw "OpenSSL was not found. Install OpenSSL and ensure 'openssl' is on PATH."
}

New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
$privateKey = Join-Path $OutputDirectory "jwt-private.pem"
$publicKey = Join-Path $OutputDirectory "jwt-public.pem"

if ((Test-Path $privateKey) -or (Test-Path $publicKey)) {
    throw "A key file already exists. Back it up or remove it deliberately before generating a new development keypair."
}

& openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out $privateKey
if ($LASTEXITCODE -ne 0) { throw "OpenSSL private-key generation failed." }

& openssl pkey -in $privateKey -pubout -out $publicKey
if ($LASTEXITCODE -ne 0) {
    Remove-Item $privateKey -Force -ErrorAction SilentlyContinue
    throw "OpenSSL public-key export failed."
}

Write-Host "Development RSA-3072 keypair created:"
Write-Host "  Private: $privateKey"
Write-Host "  Public:  $publicKey"
Write-Host "Keep the private key out of Git. These keys are for local development only."
