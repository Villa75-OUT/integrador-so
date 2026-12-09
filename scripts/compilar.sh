#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
rm -rf build
mkdir -p build/central build/estacionamiento build/farmacia build/tienda-redes
javac -encoding UTF-8 -d build/central src/PedidoCentral.java src/ConexionSucursal.java src/ServidorCentral.java
javac -encoding UTF-8 -d build/estacionamiento sucursales/estacionamiento/src/ClienteSucursal.java
javac -encoding UTF-8 -d build/farmacia sucursales/farmacia/src/ClienteSucursal.java
javac -encoding UTF-8 -d build/tienda-redes sucursales/tienda-redes/src/ClienteSucursal.java
echo "Compilación del Central y los tres adaptadores completada."
