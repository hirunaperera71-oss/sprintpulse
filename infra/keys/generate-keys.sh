#!/usr/bin/env bash
set -euo pipefail

OUTPUT_DIRECTORY="${1:-"$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"}"
mkdir -p "$OUTPUT_DIRECTORY"

if ! command -v openssl >/dev/null 2>&1; then
  echo "OpenSSL was not found. Install OpenSSL and ensure it is on PATH." >&2
  exit 1
fi

PRIVATE_KEY="$OUTPUT_DIRECTORY/jwt-private.pem"
PUBLIC_KEY="$OUTPUT_DIRECTORY/jwt-public.pem"

if [[ -e "$PRIVATE_KEY" || -e "$PUBLIC_KEY" ]]; then
  echo "A key file already exists. Back it up or remove it deliberately before generating a new development keypair." >&2
  exit 1
fi

openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out "$PRIVATE_KEY"
if ! openssl pkey -in "$PRIVATE_KEY" -pubout -out "$PUBLIC_KEY"; then
  rm -f "$PRIVATE_KEY"
  echo "OpenSSL public-key export failed." >&2
  exit 1
fi

chmod 600 "$PRIVATE_KEY"
echo "Development RSA-3072 keypair created:"
echo "  Private: $PRIVATE_KEY"
echo "  Public:  $PUBLIC_KEY"
echo "Keep the private key out of Git. These keys are for local development only."
