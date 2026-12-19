#!/usr/bin/env bash

###############################################################################
# ft_hangouts - Instalador en Dispositivo Móvil Físico Android
#
# Objetivo:
#   Verificar la conexión por cable USB con un smartphone Android físico,
#   compilar el ejecutable APK del proyecto ft_hangouts, instalarlo
#   automáticamente en el teléfono, otorgar permisos e iniciar la app.
#
# Uso:
#   ./run_android.sh
#
# Requisitos:
#   - Smartphone Android físico conectado por USB.
#   - Opciones de desarrollador y Depuración por USB activadas en el móvil.
#   - SDK de Android y utilidades de plataforma (ADB) instalados.
#
# Autor: sternero - 42 Málaga - Diciembre 2026
#
###############################################################################

set -Eeuo pipefail

# ---------------------------------------------------------------------------
# 1. Configuración de Rutas y Proyecto
# ---------------------------------------------------------------------------

PACKAGE_NAME="com.ft_hangouts"
MAIN_ACTIVITY=".MainActivity"
APK_RELATIVE_PATH="app/build/outputs/apk/debug/app-debug.apk"

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# ---------------------------------------------------------------------------
# 2. Localizar el SDK de Android y ADB
# ---------------------------------------------------------------------------

echo
echo "======================================================"
echo " 📱 ft_hangouts — Instalador en Móvil Físico Android"
echo "======================================================"
echo
echo "[1/7] Localizando el SDK de Android y herramientas ADB..."

SDK_CANDIDATES=(
    "${ANDROID_HOME:-}"
    "${ANDROID_SDK_ROOT:-}"
    "$HOME/goinfre/flutter_dev/Android/Sdk"
    "$HOME/flutter_dev/Android/Sdk"
    "/goinfre/sternero/flutter_dev/Android/Sdk"
)

ANDROID_SDK=""

for candidate in "${SDK_CANDIDATES[@]}"; do
    if [[ -n "$candidate" && -x "$candidate/platform-tools/adb" ]]; then
        ANDROID_SDK="$candidate"
        break
    fi
done

if [[ -z "$ANDROID_SDK" ]]; then
    echo "[ERROR] No se ha encontrado el SDK de Android o el ejecutable ADB."
    echo "Comprueba la instalación del SDK de Android en tu sistema."
    exit 1
fi

export ANDROID_HOME="$ANDROID_SDK"
export ANDROID_SDK_ROOT="$ANDROID_SDK"

ADB="$ANDROID_SDK/platform-tools/adb"

echo "[OK] SDK de Android localizado:"
echo "     $ANDROID_SDK"

# ---------------------------------------------------------------------------
# 3. Solicitud de Confirmación e Instrucciones de Conexión
# ---------------------------------------------------------------------------

echo
echo "[2/7] Verificando la preparación del smartphone..."
echo
echo "  📌 Antes de continuar, asegúrate de haber realizado en tu móvil:"
echo "     1. Entrar en Ajustes > Acerca del teléfono > pulsar 7 veces en 'Número de compilación'."
echo "     2. Entrar en Opciones de desarrollador > Activar 'Depuración por USB'."
echo "     3. Conectar el móvil al ordenador mediante cable USB."
echo "     4. Aceptar en la pantalla del móvil el diálogo: '¿Permitir depuración por USB?'."
echo

read -r -p "¿Está tu teléfono móvil conectado por USB con la depuración activada? [S/n]: " USER_CONFIRM
USER_CONFIRM="${USER_CONFIRM:-S}"

if [[ ! "$USER_CONFIRM" =~ ^[SsYy]$ ]]; then
    echo
    echo "[CANCELADO] Por favor, conecta tu móvil y activa la depuración por USB antes de ejecutar el instalador."
    exit 0
fi

# ---------------------------------------------------------------------------
# 4. Detectar Dispositivo Físico Conectado vía ADB
# ---------------------------------------------------------------------------

echo
echo "[3/7] Escaneando dispositivos físicos conectados vía ADB..."

"$ADB" start-server

PHYSICAL_DEVICE=""

while IFS=$'\t' read -r serial state; do
    if [[ -n "$serial" && "$state" == "device" && "$serial" != emulator-* ]]; then
        PHYSICAL_DEVICE="$serial"
        break
    fi
done < <("$ADB" devices | awk 'NR > 1 {print $1 "\t" $2}')

if [[ -z "$PHYSICAL_DEVICE" ]]; then
    echo
    echo "[ERROR] No se ha detectado ningún teléfono móvil físico conectado en modo 'device'."
    echo
    echo "  🔎 Guía de Diagnóstico Rápido:"
    echo "     - Comprueba que el cable USB transmite datos (no solo carga)."
    echo "     - Desbloquea la pantalla de tu móvil y acepta el mensaje '¿Permitir depuración por USB?'."
    echo "     - Cambia el modo USB del móvil de 'Solo carga' a 'Transferencia de archivos (MTP)'."
    echo "     - Ejecuta '$ADB devices' manualmente en la terminal para comprobar el estado."
    echo
    exit 1
fi

DEVICE_MODEL=$("$ADB" -s "$PHYSICAL_DEVICE" shell getprop ro.product.model 2>/dev/null | tr -d '\r' || echo "Android Device")
DEVICE_BRAND=$("$ADB" -s "$PHYSICAL_DEVICE" shell getprop ro.product.brand 2>/dev/null | tr -d '\r' || echo "Nativa")
DEVICE_ANDROID_VER=$("$ADB" -s "$PHYSICAL_DEVICE" shell getprop ro.build.version.release 2>/dev/null | tr -d '\r' || echo "Desconocida")

echo "[OK] ¡Dispositivo físico detectado exitosamente!"
echo "     Marca / Modelo: $DEVICE_BRAND $DEVICE_MODEL"
echo "     Versión Android: $DEVICE_ANDROID_VER"
echo "     ID de Dispositivo: $PHYSICAL_DEVICE"

# ---------------------------------------------------------------------------
# 5. Compilar el ejecutable APK con Gradle
# ---------------------------------------------------------------------------

echo
echo "[4/7] Compilando el ejecutable APK del proyecto (Modo Debug)..."

cd "$PROJECT_DIR"
chmod +x gradlew

./gradlew clean assembleDebug

APK_FULL_PATH="$PROJECT_DIR/$APK_RELATIVE_PATH"

if [[ ! -f "$APK_FULL_PATH" ]]; then
    echo "[ERROR] La compilación falló o no se generó el archivo APK en:"
    echo "     $APK_FULL_PATH"
    exit 1
fi

echo "[OK] Compilación completada exitosamente:"
echo "     $APK_FULL_PATH"

# ---------------------------------------------------------------------------
# 6. Instalación del APK en el Smartphone
# ---------------------------------------------------------------------------

echo
echo "[5/7] Instalando ft_hangouts en el smartphone $DEVICE_MODEL ($PHYSICAL_DEVICE)..."

"$ADB" -s "$PHYSICAL_DEVICE" install -r "$APK_FULL_PATH"

echo "[OK] La aplicación se ha instalado correctamente en el teléfono."

# ---------------------------------------------------------------------------
# 7. Concesión de Permisos en Tiempo de Ejecución
# ---------------------------------------------------------------------------

echo
echo "[6/7] Otorgando permisos de SMS, llamadas y vibración en el teléfono..."

"$ADB" -s "$PHYSICAL_DEVICE" shell pm grant "$PACKAGE_NAME" android.permission.RECEIVE_SMS 2>/dev/null || true
"$ADB" -s "$PHYSICAL_DEVICE" shell pm grant "$PACKAGE_NAME" android.permission.SEND_SMS 2>/dev/null || true
"$ADB" -s "$PHYSICAL_DEVICE" shell pm grant "$PACKAGE_NAME" android.permission.CALL_PHONE 2>/dev/null || true
"$ADB" -s "$PHYSICAL_DEVICE" shell pm grant "$PACKAGE_NAME" android.permission.VIBRATE 2>/dev/null || true

echo "[OK] Permisos otorgados correctamente."

# ---------------------------------------------------------------------------
# 8. Lanzar la Aplicación en el Teléfono Móvil
# ---------------------------------------------------------------------------

echo
echo "[7/7] Lanzando la aplicación ft_hangouts en tu smartphone..."

"$ADB" -s "$PHYSICAL_DEVICE" shell am start -n "$PACKAGE_NAME/$MAIN_ACTIVITY"

echo
echo "======================================================"
echo " 🎉 ¡ft_hangouts se ha desplegado con éxito en tu móvil!"
echo "======================================================"
echo
echo "Smartphone:  $DEVICE_BRAND $DEVICE_MODEL (Android $DEVICE_ANDROID_VER)"
echo "ID ADB:      $PHYSICAL_DEVICE"
echo "Paquete:     $PACKAGE_NAME"
echo
echo "💡 Consejos de uso:"
echo "   - Para consultar el registro de mensajes en vivo desde la terminal:"
echo "       $ADB -s $PHYSICAL_DEVICE logcat -s MainActivity ConversationActivity SmsReceiver"
echo
echo "   - Para inspeccionar la base de datos SQLite directamente:"
echo "       $ADB -s $PHYSICAL_DEVICE shell \"run-as $PACKAGE_NAME sqlite3 /data/data/$PACKAGE_NAME/databases/ft_hangouts.db\""
echo
