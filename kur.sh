#!/bin/bash
# Türkçe kısayol: ./kur.sh [ip:port] [--disable PAKET]  (ayrıntılar install.sh içinde)
exec "$(dirname "$0")/install.sh" "$@"
