#!/usr/bin/env bash

###############################################################################
# ft_hangouts - Lanzador del emulador de Android
#
# Objetivo:
#   Localizar e iniciar el dispositivo virtual Android (AVD) del proyecto,
#   esperar a que Android termine de arrancar y comprobar la conexión con ADB.
#
# Uso:
#   ./run_emulator.sh
#
# Requisitos:
#   - SDK de Android instalado.
#   - Componente Android Emulator instalado.
#   - AVD: ft_hangouts_api36
#
# Importante:
#   - No borra los datos del emulador.
#   - No elimina las instantáneas.
#   - No reinicia Android Studio.
#   - Reutiliza un emulador que ya esté en marcha, siempre que sea posible.
#
# Autor: sternero - 42 Málaga - Diciembre 2026
#
###############################################################################

set -Eeuo pipefail

# ---------------------------------------------------------------------------
# 1. Configuración
# ---------------------------------------------------------------------------

AVD_NAME="ft_hangouts_api36"

# Archivo de registro con la salida del arranque del emulador.
LOG_FILE="/tmp/ft_hangouts_emulator.log"

# Tiempo máximo para que Android termine de arrancar (segundos).
BOOT_TIMEOUT=180

# ---------------------------------------------------------------------------
# 2. Localizar el SDK de Android
# ---------------------------------------------------------------------------

echo
echo "======================================================"
echo " ft_hangouts - Lanzador del emulador de Android"
echo "======================================================"
echo
echo "[1/6] Localizando el SDK de Android..."

SDK_CANDIDATES=(
    "${ANDROID_HOME:-}"
    "${ANDROID_SDK_ROOT:-}"
    "$HOME/goinfre/flutter_dev/Android/Sdk"
    "$HOME/flutter_dev/Android/Sdk"
    "/goinfre/sternero/flutter_dev/Android/Sdk"
)

ANDROID_SDK=""

for candidate in "${SDK_CANDIDATES[@]}"; do
    if [[ -n "$candidate" && -x "$candidate/emulator/emulator" \
        && -x "$candidate/platform-tools/adb" ]]; then
        ANDROID_SDK="$candidate"
        break
    fi
done

if [[ -z "$ANDROID_SDK" ]]; then
    echo "[ERROR] No se ha encontrado el SDK de Android o alguno de sus componentes necesarios."
    echo "Comprueba la instalación del SDK y su ubicación."
    exit 1
fi

export ANDROID_HOME="$ANDROID_SDK"
export ANDROID_SDK_ROOT="$ANDROID_SDK"

EMULATOR="$ANDROID_SDK/emulator/emulator"
ADB="$ANDROID_SDK/platform-tools/adb"

echo "[OK] Se ha encontrado el SDK de Android:"
echo "     $ANDROID_SDK"

# ---------------------------------------------------------------------------
# 3. Localizar el AVD del proyecto
# ---------------------------------------------------------------------------

echo
echo "[2/6] Localizando el dispositivo virtual Android..."

AVD_CANDIDATES=(
    "${ANDROID_AVD_HOME:-}"
    "$HOME/goinfre/flutter_dev/ft_hangouts/avd"
    "$HOME/flutter_dev/ft_hangouts/avd"
    "/goinfre/sternero/flutter_dev/ft_hangouts/avd"
)

AVD_DIRECTORY=""

for candidate in "${AVD_CANDIDATES[@]}"; do
    if [[ -n "$candidate" && \
        -f "$candidate/$AVD_NAME.ini" && \
        -d "$candidate/$AVD_NAME.avd" ]]; then
        AVD_DIRECTORY="$candidate"
        break
    fi
done

if [[ -z "$AVD_DIRECTORY" ]]; then
    echo "[ERROR] No se ha encontrado el AVD '$AVD_NAME'."
    echo "Comprueba el directorio y la configuración del AVD."
    exit 1
fi

export ANDROID_AVD_HOME="$AVD_DIRECTORY"

echo "[OK] Se ha encontrado el AVD:"
echo "     $AVD_NAME"
echo "     $ANDROID_AVD_HOME"

# ---------------------------------------------------------------------------
# 4. Comprobar si ya hay un emulador en marcha
# ---------------------------------------------------------------------------

echo
echo "[3/6] Comprobando los dispositivos Android conectados..."

"$ADB" start-server

DEVICE_SERIAL=""

while IFS=$'\t' read -r serial state; do
    if [[ "$serial" == emulator-* ]]; then
        DEVICE_SERIAL="$serial"
        echo "[INFO] Se ha detectado un emulador en marcha: $serial ($state)"
        break
    fi
done < <("$ADB" devices | awk 'NR > 1 {print $1 "\t" $2}')

# ---------------------------------------------------------------------------
# 5. Iniciar el emulador solo si es necesario
# ---------------------------------------------------------------------------

if [[ -z "$DEVICE_SERIAL" ]]; then
    echo
    echo "[4/6] Iniciando el AVD: $AVD_NAME..."
    echo "[INFO] Registro de arranque: $LOG_FILE"

    nohup "$EMULATOR" -avd "$AVD_NAME" \
        > "$LOG_FILE" 2>&1 < /dev/null &

    echo "[INFO] Se ha iniciado el proceso del emulador."

    # Esperar a que ADB detecte el emulador.
    for ((attempt = 1; attempt <= 60; attempt++)); do
        DEVICE_SERIAL=$(
            "$ADB" devices |
            awk 'NR > 1 && $1 ~ /^emulator-/ {print $1; exit}'
        )

        if [[ -n "$DEVICE_SERIAL" ]]; then
            break
        fi

        sleep 2
    done

    if [[ -z "$DEVICE_SERIAL" ]]; then
        echo "[ERROR] ADB no ha detectado el emulador."
        echo "Consulta el registro de arranque:"
        echo "     $LOG_FILE"
        exit 1
    fi
else
    echo
    echo "[4/6] Reutilizando el emulador que ya está en marcha."
fi

# ---------------------------------------------------------------------------
# 6. Esperar a que Android termine de arrancar
# ---------------------------------------------------------------------------

echo
echo "[5/6] Esperando a que Android termine de arrancar..."
echo "[INFO] Dispositivo: $DEVICE_SERIAL"

if ! "$ADB" -s "$DEVICE_SERIAL" wait-for-device; then
    echo "[ERROR] ADB no ha podido conectarse al emulador."
    exit 1
fi

BOOT_COMPLETED=""

for ((attempt = 1; attempt <= BOOT_TIMEOUT / 2; attempt++)); do
    BOOT_COMPLETED=$(
        "$ADB" -s "$DEVICE_SERIAL" shell getprop sys.boot_completed \
            2>/dev/null | tr -d '\r'
    ) || true

    if [[ "$BOOT_COMPLETED" == "1" ]]; then
        break
    fi

    sleep 2
done

if [[ "$BOOT_COMPLETED" != "1" ]]; then
    echo "[ERROR] Android no ha terminado de arrancar en ${BOOT_TIMEOUT} segundos."
    echo "Consulta el registro del emulador:"
    echo "     $LOG_FILE"
    exit 1
fi

# ---------------------------------------------------------------------------
# 7. Comprobación final
# ---------------------------------------------------------------------------

echo
echo "[6/6] Comprobando el dispositivo Android..."

"$ADB" -s "$DEVICE_SERIAL" get-state

echo
echo "======================================================"
echo " ¡El emulador de Android está listo!"
echo "======================================================"
echo
echo "AVD:    $AVD_NAME"
echo "Device: $DEVICE_SERIAL"
echo
echo "Ya puedes abrir Android Studio y pulsar Run."
echo
echo "Para consultar los dispositivos conectados:"
echo "    $ADB devices -l"
echo
echo "Para consultar el registro de arranque del emulador:"
echo "    $LOG_FILE"
echo
