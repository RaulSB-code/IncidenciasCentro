#!/bin/sh
set -eu
cd "$(dirname "$0")"
if [ ! -f jwt-local.properties ]; then
  umask 077
  clave=$(openssl rand -base64 32)
  printf 'jwt.secret=%s\n' "$clave" > jwt-local.properties
fi
printf 'Clave local preparada. No subir jwt-local.properties a Git.\n'
