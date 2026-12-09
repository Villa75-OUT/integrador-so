#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
./scripts/compilar.sh
mkdir -p logs
java -cp build/central ServidorCentral 5050 50 20 > logs/central-salida.txt 2>&1 &
CENTRAL_PID=$!
cleanup() {
  kill -TERM "$CENTRAL_PID" 2>/dev/null || true
  wait "$CENTRAL_PID" 2>/dev/null || true
}
trap cleanup EXIT
sleep 1
printf 'E001;motocicleta;1\nE002;automovil;2\n' | java -cp build/estacionamiento ClienteSucursal 127.0.0.1 5050 ESTACIONAMIENTO
printf 'F001;paracetamol;2\nF002;ibuprofeno;1\n' | java -cp build/farmacia ClienteSucursal 127.0.0.1 5050 FARMACIA
printf 'R001;router;1\nR002;switch;2\n' | java -cp build/tienda-redes ClienteSucursal 127.0.0.1 5050 TIENDA_EQUIPOS_REDES
sleep 2
echo "Salida del servidor:"
cat logs/central-salida.txt
echo "Registro consolidado:"
cat datos/central.log
echo "Recibos generados:"
find recibos -type f -name '*.txt' -print | sort
