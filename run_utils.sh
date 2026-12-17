#!/usr/bin/env bash
#
# ft_hangouts - Consola de desarrollo, pruebas y evaluación
# sternero - 42 Málaga - Diciembre 2026
#
# Seguridad:
# - Nunca ejecuta gradle clean.
# - Nunca desinstala la aplicación ni borra sus datos.
# - No borra snapshots ni datos del emulador.
# - SQLite: consultas exclusivamente de lectura.
# - La sincronización con sgoinfre es manual, previa simulación
#   y confirmación. Nunca utiliza rsync --delete.
# - No realiza commits ni pushes.
#
set -uo pipefail

PACKAGE_NAME="com.ft_hangouts"
MAIN_ACTIVITY=".MainActivity"
AVD_NAME="ft_hangouts_api36"
APK_RELATIVE_PATH="app/build/outputs/apk/debug/app-debug.apk"
BOOT_TIMEOUT=180
PHOTO_REMOTE_DIR="/sdcard/Pictures/ft_hangouts_test"
EMULATOR_LOG="/tmp/ft_hangouts_emulator.log"

SOURCE_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$SOURCE_DIR"
DEST_DIR="$HOME/sgoinfre/42_outer_core/mobile/ft_hangouts"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/goinfre/gradle-ft-hangouts}"
export GRADLE_USER_HOME

PDF_FILES=(
    "en_eval.pdf"
    "en_subject.pdf"
    "es_eval.pdf"
)

PDF_HASHES=(
    "ebc05f4a14f0ead3ecad9eab47febc08628097dfb4fb93a91366090ef5154820"
    "5b5d6c34223b3d5c461b59d903fa7c965e2c0cbae773dedf7051a39f4677bd24"
    "a2dda2bf5bf9be3fe4d845b0b067d87fa3086064cf48f2c70ec5c57d17e05455"
)

EXCLUDES=(
    ".gradle/"
    ".kotlin/"
    ".idea/"
    "build/"
    "app/build/"
    "local.properties"
    "en_eval.pdf"
    "en_subject.pdf"
    "es_eval.pdf"
    "*.before-*"
    "*.before_*"
)

line() {
    printf '%s\n' "------------------------------------------------------------"
}

header() {
    clear 2>/dev/null || true
    line
    echo "  ft_hangouts · Consola de desarrollo y evaluación"
    echo "  sternero · 42 Málaga · Diciembre 2026"
    line
    echo "  Proyecto: $PROJECT_DIR"
    echo "  Gradle:   $GRADLE_USER_HOME"
    line
}

pause() {
    echo
    read -r -p "Pulsa INTRO para volver al menú..." _
}

confirm_action() {
    local answer
    echo
    read -r -p "¿Continuar? [C]ontinuar / [V]olver / [S]alir: " answer
    case "${answer,,}" in
        c|continuar|s|si|sí|y|yes) return 0 ;;
        s|salir|q|quit) exit 0 ;;
        *) return 1 ;;
    esac
}

instructions() {
    local title="$1"
    shift
    header
    echo
    echo "  $title"
    echo
    printf '  %s\n' "$@"
    line
    confirm_action
}

find_sdk() {
    local candidate
    local candidates=(
        "${ANDROID_HOME:-}"
        "${ANDROID_SDK_ROOT:-}"
        "$HOME/goinfre/flutter_dev/Android/Sdk"
        "$HOME/flutter_dev/Android/Sdk"
        "/goinfre/sternero/flutter_dev/Android/Sdk"
    )

    for candidate in "${candidates[@]}"; do
        if [[ -n "$candidate" && -x "$candidate/platform-tools/adb" ]]; then
            ANDROID_SDK="$candidate"
            ADB="$candidate/platform-tools/adb"
            EMULATOR="$candidate/emulator/emulator"
            export ANDROID_HOME="$candidate" ANDROID_SDK_ROOT="$candidate"
            return 0
        fi
    done

    echo "[ERROR] No se encuentra Android SDK/ADB."
    return 1
}

find_avd_home() {
    local candidate
    local candidates=(
        "${ANDROID_AVD_HOME:-}"
        "$HOME/goinfre/flutter_dev/ft_hangouts/avd"
        "$HOME/flutter_dev/ft_hangouts/avd"
        "/goinfre/sternero/flutter_dev/ft_hangouts/avd"
    )

    for candidate in "${candidates[@]}"; do
        if [[ -n "$candidate" &&
              -f "$candidate/$AVD_NAME.ini" &&
              -d "$candidate/$AVD_NAME.avd" ]]; then
            ANDROID_AVD_HOME="$candidate"
            export ANDROID_AVD_HOME
            return 0
        fi
    done

    echo "[ERROR] No se encuentra el AVD $AVD_NAME."
    return 1
}

get_emulator_serial() {
    local serial state
    EMULATOR_SERIAL=""
    while IFS=$'\t' read -r serial state; do
        if [[ "$serial" == emulator-* && "$state" == device ]]; then
            EMULATOR_SERIAL="$serial"
            return 0
        fi
    done < <("$ADB" devices | awk 'NR>1 {print $1 "\t" $2}')
    return 1
}

get_physical_serial() {
    local serial state
    PHYSICAL_SERIAL=""
    while IFS=$'\t' read -r serial state; do
        if [[ -n "$serial" && "$state" == device &&
              "$serial" != emulator-* ]]; then
            PHYSICAL_SERIAL="$serial"
            return 0
        fi
    done < <("$ADB" devices | awk 'NR>1 {print $1 "\t" $2}')
    return 1
}

wait_for_boot() {
    local serial="$1"
    local attempt completed=""

    "$ADB" -s "$serial" wait-for-device || return 1

    for ((attempt=1; attempt<=BOOT_TIMEOUT/2; attempt++)); do
        completed=$("$ADB" -s "$serial" shell getprop \
            sys.boot_completed 2>/dev/null | tr -d '\r') || true
        [[ "$completed" == "1" ]] && return 0
        sleep 2
    done

    echo "[ERROR] Android no terminó de arrancar."
    echo "Registro: $EMULATOR_LOG"
    return 1
}

ensure_emulator() {
    find_sdk || return 1
    find_avd_home || return 1
    "$ADB" start-server || return 1

    if get_emulator_serial; then
        echo "[INFO] Reutilizando $EMULATOR_SERIAL."
    else
        [[ -x "$EMULATOR" ]] || {
            echo "[ERROR] No se encuentra Android Emulator."
            return 1
        }

        echo "[INFO] Iniciando $AVD_NAME..."
        nohup "$EMULATOR" -avd "$AVD_NAME" \
            >"$EMULATOR_LOG" 2>&1 </dev/null &

        local attempt
        for ((attempt=1; attempt<=60; attempt++)); do
            get_emulator_serial && break
            sleep 2
        done

        [[ -n "$EMULATOR_SERIAL" ]] || {
            echo "[ERROR] ADB no detecta el emulador."
            return 1
        }
    fi

    echo "[INFO] Esperando a Android..."
    wait_for_boot "$EMULATOR_SERIAL" || return 1
    echo "[OK] Emulador listo: $EMULATOR_SERIAL"
}

build_apk() {
    cd "$PROJECT_DIR" || return 1

    [[ -x ./gradlew ]] || chmod +x ./gradlew

    echo "[INFO] Compilando assembleDebug, sin clean..."
    echo "[INFO] Caché: $GRADLE_USER_HOME"

    ./gradlew --no-daemon --max-workers=1 assembleDebug || return 1

    [[ -f "$PROJECT_DIR/$APK_RELATIVE_PATH" ]] || {
        echo "[ERROR] No se encuentra el APK."
        return 1
    }

    echo "[OK] APK generado:"
    ls -lh "$PROJECT_DIR/$APK_RELATIVE_PATH"
}

install_on_serial() {
    local serial="$1"
    local apk="$PROJECT_DIR/$APK_RELATIVE_PATH"

    [[ -f "$apk" ]] || {
        echo "[ERROR] No existe el APK. Compila primero."
        return 1
    }

    "$ADB" -s "$serial" install -r "$apk" || return 1
    echo "[OK] Instalación actualizada; datos conservados."
}

launch_on_serial() {
    "$ADB" -s "$1" shell am start \
        -n "$PACKAGE_NAME/$MAIN_ACTIVITY"
}

action_studio() {
    instructions "ABRIR ANDROID STUDIO" \
        "Abrirá el proyecto activo en Android Studio." \
        "No modifica archivos ni inicia una compilación." || return 0

    if command -v studio >/dev/null 2>&1; then
        studio "$PROJECT_DIR" &
    elif command -v android-studio >/dev/null 2>&1; then
        android-studio "$PROJECT_DIR" &
    elif [[ -f "$HOME/.local/share/applications/android-studio-42.desktop" ]]; then
        xdg-open "$HOME/.local/share/applications/android-studio-42.desktop"
    else
        echo "[ERROR] No encuentro un lanzador de Android Studio."
        return 1
    fi
}

action_environment() {
    instructions "COMPROBAR ENTORNO" \
        "Consultará Java, SDK, Gradle y ADB." \
        "No cambiará configuraciones ni instalará componentes." || return 0

    echo "========== JAVA =========="
    java -version 2>&1 || true

    echo
    echo "========== ANDROID SDK =========="
    find_sdk || return 1
    echo "$ANDROID_SDK"

    echo
    echo "========== GRADLE =========="
    cd "$PROJECT_DIR" || return 1
    ./gradlew --version || true

    echo
    echo "========== ADB =========="
    "$ADB" version
    "$ADB" devices -l
}

action_build() {
    instructions "COMPILAR PROYECTO" \
        "Generará el APK debug." \
        "No ejecuta clean ni elimina datos." || return 0
    build_apk
}

action_verify_apk() {
    instructions "VERIFICAR APK" \
        "Comprobará existencia, fecha, tamaño y SHA-256." \
        "No modifica el archivo." || return 0

    local apk="$PROJECT_DIR/$APK_RELATIVE_PATH"
    if [[ -f "$apk" ]]; then
        ls -lh --time-style=long-iso "$apk"
        sha256sum "$apk"
    else
        echo "[ERROR] APK todavía no generado."
        return 1
    fi
}

action_launch() {
    instructions "ABRIR APLICACIÓN EN EMULADOR" \
        "Iniciará la actividad principal." \
        "Necesita un emulador ya iniciado." || return 0

    find_sdk && get_emulator_serial || {
        echo "[ERROR] No hay emulador conectado."
        return 1
    }
    launch_on_serial "$EMULATOR_SERIAL"
}

action_install_existing() {
    instructions "REINSTALAR APK EXISTENTE" \
        "Instalará el APK actual con adb install -r." \
        "Conserva los datos de la aplicación." || return 0

    ensure_emulator || return 1
    install_on_serial "$EMULATOR_SERIAL" &&
        launch_on_serial "$EMULATOR_SERIAL"
}

action_build_install_emulator() {
    instructions "COMPILAR, INSTALAR Y ABRIR" \
        "Preparará el emulador si es necesario." \
        "Compilará e instalará la versión debug." \
        "La instalación actualizada conserva los datos." || return 0

    ensure_emulator || return 1
    build_apk &&
        install_on_serial "$EMULATOR_SERIAL" &&
        launch_on_serial "$EMULATOR_SERIAL"
}

action_start_emulator() {
    instructions "INICIAR EMULADOR" \
        "Reutilizará el AVD si ya está abierto." \
        "No borra datos ni snapshots." || return 0
    ensure_emulator
}

action_stop_emulator() {
    instructions "CERRAR EMULADOR" \
        "Apagará Android mediante el comando de emulador." \
        "No borra datos ni snapshots." || return 0

    find_sdk || return 1
    "$ADB" start-server || return 1
    get_emulator_serial || {
        echo "[INFO] No hay emulador en ejecución."
        return 0
    }

    "$ADB" -s "$EMULATOR_SERIAL" emu kill
}

action_sms() {
    local number message

    instructions "SIMULAR RECEPCIÓN DE SMS" \
        "Envía un SMS simulado al emulador." \
        "No envía mensajes a números reales." || return 0

    ensure_emulator || return 1

    read -r -p "Número remitente: " number
    read -r -p "Texto del SMS: " message

    [[ -n "$number" && -n "$message" ]] || {
        echo "[ERROR] Número y mensaje son obligatorios."
        return 1
    }

    "$ADB" -s "$EMULATOR_SERIAL" emu sms send "$number" "$message"
}

action_physical_install() {
    instructions "INSTALAR EN MÓVIL FÍSICO" \
        "Necesita depuración USB autorizada." \
        "Compilará e instalará con adb install -r." \
        "No concede permisos silenciosamente." || return 0

    find_sdk || return 1
    "$ADB" start-server || return 1

    get_physical_serial || {
        echo "[ERROR] No se detecta un móvil autorizado."
        return 1
    }

    echo "[INFO] Dispositivo: $PHYSICAL_SERIAL"
    "$ADB" -s "$PHYSICAL_SERIAL" shell getprop ro.product.model
    build_apk &&
        install_on_serial "$PHYSICAL_SERIAL" &&
        launch_on_serial "$PHYSICAL_SERIAL"
}

# Recursos gráficos protegidos: nunca se transfieren al emulador.
is_protected_image() {
    local filename="${1##*/}"
    filename="${filename,,}"

    case "$filename" in
        llamada.png|editar.png|borrar.png|salida.png|\
        ajustes.png|volver.png|iconos_varios.png|\
        icono_42_ft.jpg|app-icon-for-android.jpg|\
        icono.gif|icono.jpg)
            return 0
            ;;
        *)
            return 1
            ;;
    esac
}

# Devuelve imágenes compatibles de imgs/, excluyendo recursos protegidos.
find_transferable_images() {
    local file

    while IFS= read -r -d '' file; do
        is_protected_image "$file" && continue
        printf '%s\0' "$file"
    done < <(
        find "$PROJECT_DIR/imgs" -maxdepth 1 -type f \
            \( -iname '*.png' -o -iname '*.jpg' \
            -o -iname '*.jpeg' -o -iname '*.webp' \) \
            -print0 | sort -z
    )
}

action_push_image() {
    local -a images=()
    local i choice selected remote file

    instructions "COPIAR IMAGEN AL EMULADOR" \
        "Mostrará imágenes PNG, JPG, JPEG y WEBP de imgs/." \
        "Copiará la seleccionada a Pictures/ft_hangouts_test." \
        "Después podrás elegirla desde el selector de fotografías." || return 0

    ensure_emulator || return 1

    [[ -d "$PROJECT_DIR/imgs" ]] || {
        echo "[ERROR] No existe imgs/."
        return 1
    }

    while IFS= read -r -d '' file; do
        images+=("$file")
    done < <(find_transferable_images)

    ((${#images[@]} > 0)) || {
        echo "[INFO] No hay imágenes compatibles."
        return 1
    }

    for i in "${!images[@]}"; do
        printf ' %2d) %s\n' "$((i+1))" \
            "$(basename "${images[$i]}")"
    done

    read -r -p "Imagen (0 para volver): " choice
    [[ "$choice" =~ ^[0-9]+$ ]] || return 1
    ((choice == 0)) && return 0
    ((choice >= 1 && choice <= ${#images[@]})) || return 1

    selected="${images[$((choice-1))]}"
    remote="$PHOTO_REMOTE_DIR/$(basename "$selected")"

    "$ADB" -s "$EMULATOR_SERIAL" shell mkdir -p \
        "$PHOTO_REMOTE_DIR" || return 1
    "$ADB" -s "$EMULATOR_SERIAL" push "$selected" "$remote" || return 1

    "$ADB" -s "$EMULATOR_SERIAL" shell am broadcast \
        -a android.intent.action.MEDIA_SCANNER_SCAN_FILE \
        -d "file://$remote" >/dev/null || {
            echo "[AVISO] No se pudo actualizar el índice multimedia."
        }

    echo "[OK] Imagen copiada: $remote"
    echo "Abre Hangouts > editar contacto > elegir fotografía."
}

action_restore_all_images() {
    local -a images=()
    local file remote count=0

    instructions "RECUPERAR TODAS LAS IMÁGENES DE imgs/" \
        "Transferirá las imágenes PNG, JPG, JPEG y WEBP permitidas." \
        "Excluirá los iconos y recursos gráficos protegidos." \
        "No borrará archivos del emulador ni modificará la aplicación." || return 0

    ensure_emulator || return 1

    [[ -d "$PROJECT_DIR/imgs" ]] || {
        echo "[ERROR] No existe imgs/."
        return 1
    }

    while IFS= read -r -d '' file; do
        images+=("$file")
    done < <(find_transferable_images)

    ((${#images[@]} > 0)) || {
        echo "[INFO] No hay imágenes transferibles."
        return 1
    }

    echo "Imágenes que se transferirán: ${#images[@]}"
    printf '  - %s\n' "${images[@]##*/}"

    echo
    echo "Recursos protegidos: no se transferirán."
    echo "Destino: $PHOTO_REMOTE_DIR"

    confirm_action || return 0

    "$ADB" -s "$EMULATOR_SERIAL" shell mkdir -p \
        "$PHOTO_REMOTE_DIR" || return 1

    for file in "${images[@]}"; do
        remote="$PHOTO_REMOTE_DIR/$(basename "$file")"

        echo
        echo "[INFO] Copiando $(basename "$file")..."

        "$ADB" -s "$EMULATOR_SERIAL" push "$file" "$remote" || {
            echo "[ERROR] Transferencia interrumpida."
            echo "[INFO] Imágenes copiadas correctamente: $count"
            return 1
        }

        "$ADB" -s "$EMULATOR_SERIAL" shell am broadcast \
            -a android.intent.action.MEDIA_SCANNER_SCAN_FILE \
            -d "file://$remote" >/dev/null || {
                echo "[AVISO] No se pudo actualizar el índice de esta imagen."
            }

        ((count += 1))
    done

    echo
    echo "[OK] Imágenes transferidas: $count"
    echo "Abre el selector y busca Pictures/ft_hangouts_test."
    echo "Las fotografías asociadas a los contactos no se han modificado."
}

action_logcat() {
    instructions "LOGCAT DE FT_HANGOUTS" \
        "Mostrará los registros de los componentes principales." \
        "Pulsa Ctrl+C para volver al menú." || return 0

    find_sdk && get_emulator_serial || return 1
    "$ADB" -s "$EMULATOR_SERIAL" logcat -v time -s \
        MainActivity ConversationActivity SmsReceiver \
        SmsSentReceiver HangoutsApplication
}

action_home_test() {
    instructions "PRUEBA DE SEGUNDO PLANO" \
        "Enviará HOME, esperará cinco segundos y volverá a abrir la app." \
        "Sirve para comprobar el aviso de última apertura." || return 0

    find_sdk && get_emulator_serial || return 1
    "$ADB" -s "$EMULATOR_SERIAL" shell input keyevent KEYCODE_HOME || return 1
    sleep 5
    launch_on_serial "$EMULATOR_SERIAL"
}

action_db_check() {
    instructions "DIAGNÓSTICO SQLITE" \
        "Consultará versión, integridad, claves externas y recuentos." \
        "Todas las consultas son de solo lectura." || return 0

    find_sdk && get_emulator_serial || return 1
    "$ADB" -s "$EMULATOR_SERIAL" shell run-as "$PACKAGE_NAME" \
        sqlite3 databases/ft_hangouts.db \
        "PRAGMA user_version;
         PRAGMA integrity_check;
         PRAGMA foreign_key_check;
         SELECT COUNT(*) AS contacts FROM contacts;
         SELECT COUNT(*) AS messages FROM messages;"
}

action_devices() {
    instructions "DISPOSITIVOS ADB" \
        "Mostrará los emuladores y móviles conectados." \
        "No cambia su estado." || return 0

    find_sdk || return 1
    "$ADB" start-server && "$ADB" devices -l
}

check_pdfs() {
    local i file actual
    local base_dir="${1:-$DEST_DIR}"

    echo "PDF: comprobación en el repositorio de entrega"
    echo "Directorio: $base_dir"

    if [[ ! -d "$base_dir" ]]; then
        echo "[ERROR] No existe el directorio de entrega: $base_dir"
        return 1
    fi

    for i in "${!PDF_FILES[@]}"; do
        file="$base_dir/${PDF_FILES[$i]}"

        if [[ ! -f "$file" ]]; then
            echo "[ERROR] Falta en el destino: ${PDF_FILES[$i]}"
            return 1
        fi

        actual=$(sha256sum "$file" | awk '{print $1}')

        if [[ "$actual" != "${PDF_HASHES[$i]}" ]]; then
            echo "[ERROR] Hash incorrecto en destino: ${PDF_FILES[$i]}"
            return 1
        fi

        echo "[OK] ${PDF_FILES[$i]} · hash original conservado"
    done

    return 0
}
check_languages() {
    local -a dirs=(
        "values" "values-es" "values-fr" "values-de" "values-it"
        "values-pt" "values-ar" "values-ja" "values-ko" "values-uk"
    )
    local dir failed=0

    for dir in "${dirs[@]}"; do
        if [[ -f "$PROJECT_DIR/app/src/main/res/$dir/strings.xml" ]]; then
            echo "[OK] $dir"
        else
            echo "[ERROR] Falta $dir/strings.xml"
            failed=1
        fi
    done
    return "$failed"
}

action_pre_eval() {
    instructions "COMPROBACIÓN PREVIA A EVALUACIÓN" \
        "Revisará compilación, APK, idiomas, archivos y manifiesto." \
        "Verificará los hashes de los PDF originales." \
        "Si hay emulador, consultará la integridad SQLite." \
        "No sincroniza ni modifica el destino." || return 0

    local errors=0

    echo "========== COMPILACIÓN =========="
    build_apk || errors=$((errors+1))

    echo
    echo "========== APK =========="
    [[ -f "$PROJECT_DIR/$APK_RELATIVE_PATH" ]] &&
        ls -lh "$PROJECT_DIR/$APK_RELATIVE_PATH" ||
        errors=$((errors+1))

    echo
    echo "========== IDIOMAS =========="
    check_languages || errors=$((errors+1))

    echo
    echo "========== ARCHIVOS ESENCIALES =========="
    for file in \
        "gradlew" \
        "settings.gradle.kts" \
        "build.gradle.kts" \
        "app/build.gradle.kts" \
        "app/src/main/AndroidManifest.xml"; do
        if [[ -f "$PROJECT_DIR/$file" ]]; then
            echo "[OK] $file"
        else
            echo "[ERROR] Falta $file"
            errors=$((errors+1))
        fi
    done

    echo
    echo "========== MANIFIESTO =========="
    local manifest="$PROJECT_DIR/app/src/main/AndroidManifest.xml"
    for permission in RECEIVE_SMS SEND_SMS VIBRATE; do
        if grep -q "android.permission.$permission" "$manifest"; then
            echo "[OK] Permiso $permission"
        else
            echo "[ERROR] Falta permiso $permission"
            errors=$((errors+1))
        fi
    done

    grep -nE 'MainActivity|ConversationActivity|SmsReceiver|SmsSentReceiver' \
        "$manifest" || true

    echo
    echo "========== PDF ORIGINALES =========="
    check_pdfs || errors=$((errors+1))

    echo
    echo "========== SQLITE =========="
    if find_sdk && get_emulator_serial; then
        "$ADB" -s "$EMULATOR_SERIAL" shell run-as "$PACKAGE_NAME" \
            sqlite3 databases/ft_hangouts.db \
            "PRAGMA integrity_check; PRAGMA foreign_key_check;" ||
            echo "[AVISO] No se pudo consultar SQLite."
    else
        echo "[AVISO] Sin emulador: comprobación SQLite omitida."
    fi

    echo
    if ((errors == 0)); then
        echo "[OK] Comprobaciones ejecutadas sin errores."
        echo "Recuerda que esto no sustituye la auditoría funcional."
    else
        echo "[ERROR] Se han detectado $errors problemas."
    fi
}

action_diagnostics() {
    instructions "DIAGNÓSTICO TÉCNICO COMPLETO" \
        "Recopilará información del entorno, APK, ADB y proyecto." \
        "El informe se guardará en /tmp." \
        "No incluirá datos personales de contactos ni mensajes." || return 0

    local report="/tmp/ft_hangouts_diagnostic_$(date +%Y%m%d_%H%M%S).txt"

    {
        echo "FT_HANGOUTS · DIAGNÓSTICO"
        date
        echo
        echo "PROJECT=$PROJECT_DIR"
        echo "GRADLE_USER_HOME=$GRADLE_USER_HOME"
        echo
        echo "========== JAVA =========="
        java -version 2>&1 || true
        echo
        echo "========== GRADLE =========="
        cd "$PROJECT_DIR" && ./gradlew --version 2>&1 || true
        echo
        echo "========== ADB =========="
        if find_sdk; then
            "$ADB" devices -l
            echo
            echo "========== APK =========="
            if [[ -f "$PROJECT_DIR/$APK_RELATIVE_PATH" ]]; then
                ls -lh "$PROJECT_DIR/$APK_RELATIVE_PATH"
                sha256sum "$PROJECT_DIR/$APK_RELATIVE_PATH"
            else
                echo "APK no generado"
            fi
        fi
        echo
        echo "========== GIT SUBMÓDULO =========="
        git -C "$DEST_DIR" status --short 2>&1 || true
    } > "$report"

    echo "[OK] Informe: $report"
    cat "$report"
}

validate_destination() {
    local mobile_dir="$HOME/sgoinfre/42_outer_core/mobile"
    local mobile_root dest_root super_root submodule_entry
    local url_entry path

    [[ -d "$mobile_dir" ]] || {
        echo "[ERROR] No existe el repositorio mobile: $mobile_dir"
        return 1
    }

    [[ -d "$DEST_DIR" ]] || {
        echo "[ERROR] No existe el destino: $DEST_DIR"
        return 1
    }

    mobile_root=$(git -C "$mobile_dir" rev-parse --show-toplevel 2>/dev/null) || {
        echo "[ERROR] mobile no es un repositorio Git."
        return 1
    }

    [[ "$(realpath "$mobile_root")" == "$(realpath "$mobile_dir")" ]] || {
        echo "[ERROR] La raíz Git de mobile no coincide."
        return 1
    }

    dest_root=$(git -C "$DEST_DIR" rev-parse --show-toplevel 2>/dev/null) || {
        echo "[ERROR] El destino no pertenece a un repositorio Git."
        return 1
    }

    [[ "$(realpath "$dest_root")" == "$(realpath "$DEST_DIR")" ]] || {
        echo "[ERROR] El destino no es la raíz del submódulo esperado."
        return 1
    }

    super_root=$(git -C "$DEST_DIR" rev-parse --show-superproject-working-tree 2>/dev/null) || {
        echo "[ERROR] No se reconoce el superproyecto del submódulo."
        return 1
    }

    [[ -n "$super_root" && "$(realpath "$super_root")" == "$(realpath "$mobile_dir")" ]] || {
        echo "[ERROR] El destino no está vinculado al repositorio mobile esperado."
        return 1
    }

    submodule_entry=$(git -C "$mobile_dir" ls-files --stage -- ft_hangouts) || return 1

    echo "$submodule_entry" | awk '
        $1 == "160000" && $4 == "ft_hangouts" { found=1 }
        END { exit !found }
    ' || {
        echo "[ERROR] ft_hangouts no está registrado como submódulo."
        return 1
    }

    [[ -f "$mobile_dir/.gitmodules" ]] || {
        echo "[ERROR] Falta mobile/.gitmodules."
        return 1
    }

    git -C "$mobile_dir" config -f .gitmodules --get-regexp '^submodule\..*\.path$' |
        grep -Eq '[[:space:]]ft_hangouts$' || {
            echo "[ERROR] .gitmodules no registra la ruta ft_hangouts."
            return 1
        }

    url_entry=$(git -C "$mobile_dir" config -f .gitmodules --get-regexp '^submodule\..*\.url$' || true)

    echo "$url_entry" | grep -Fq 'git@github.com:STC71/42_ft_hangouts.git' || {
        echo "[ERROR] La URL del submódulo no coincide con la esperada."
        echo "$url_entry"
        return 1
    }

    # Los cambios locales solo se permiten si el origen contiene
    # exactamente el mismo archivo. Los archivos exclusivos del
    # destino se conservan y no se consideran sobrescrituras.
    while IFS= read -r path; do
        [[ -n "$path" ]] || continue

        if [[ ! -f "$PROJECT_DIR/$path" ]] ||
           ! cmp -s "$PROJECT_DIR/$path" "$DEST_DIR/$path"; then
            echo "[ERROR] Cambio local distinto del origen: $path"
            echo "No se sincronizará para evitar sobrescribirlo."
            return 1
        fi
    done < <(
        {
            git -C "$DEST_DIR" diff --name-only
            git -C "$DEST_DIR" diff --cached --name-only
            git -C "$DEST_DIR" ls-files --others --exclude-standard
        } | sort -u
    )

    echo "[OK] Repositorio mobile validado."
    echo "[OK] Submódulo ft_hangouts validado."
    echo "[OK] Los cambios locales existentes coinciden con el origen."
    return 0
}

action_sync() {
    instructions "SINCRONIZAR CON SGOINFRE" \
        "Origen: $PROJECT_DIR" \
        "Destino: $DEST_DIR" \
        "Se comprobará la identidad del submódulo." \
        "Se mostrarán recuentos de archivos nuevos y modificados." \
        "Los archivos exclusivos del destino se conservarán." \
        "Los cambios locales diferentes del origen bloquearán la copia." \
        "No se borrará ningún archivo ni se harán commits o pushes." || return 0

    command -v rsync >/dev/null 2>&1 || {
        echo "[ERROR] Necesitas rsync."
        return 1
    }

    command -v git >/dev/null 2>&1 || return 1
    command -v realpath >/dev/null 2>&1 || return 1

    validate_destination || return 1

    check_pdfs || {
        echo "[ERROR] No se sincroniza: los PDF originales no coinciden."
        return 1
    }

    local -a exclude_args=()
    local pattern
    for pattern in "${EXCLUDES[@]}"; do
        exclude_args+=(--exclude="$pattern")
    done

    local preview_file source_list dest_list after_file
    preview_file=$(mktemp) || return 1
    source_list=$(mktemp) || {
        rm -f "$preview_file"
        return 1
    }
    dest_list=$(mktemp) || {
        rm -f "$preview_file" "$source_list"
        return 1
    }
    after_file=$(mktemp) || {
        rm -f "$preview_file" "$source_list" "$dest_list"
        return 1
    }

    echo
    echo "========== SIMULACIÓN DE SINCRONIZACIÓN =========="

    if ! rsync -rltcni --out-format='%i|%n' \
        "${exclude_args[@]}" \
        "$PROJECT_DIR/" "$DEST_DIR/" > "$preview_file"; then
        echo "[ERROR] Falló la simulación."
        rm -f "$preview_file" "$source_list" "$dest_list" "$after_file"
        return 1
    fi

    if [[ -s "$preview_file" ]]; then
        sed 's/|/  /' "$preview_file"
    else
        echo "No hay archivos que copiar."
    fi

    local new_count modified_count
    read -r new_count modified_count < <(
        awk -F'|' '
            $1 ~ /^>f/ {
                if (substr($1, 3) ~ /^\++$/) new++
                else modified++
            }
            END { print new+0, modified+0 }
        ' "$preview_file"
    )

    echo
    echo "========== RESUMEN DE CAMBIOS =========="
    echo "Archivos nuevos:       $new_count"
    echo "Archivos modificados:  $modified_count"

    echo
    echo "========== ARCHIVOS EXCLUSIVOS DEL DESTINO =========="

    find "$PROJECT_DIR" -type f \
        ! -path '*/.gradle/*' ! -path '*/.kotlin/*' \
        ! -path '*/.idea/*' ! -path '*/build/*' \
        ! -name local.properties ! -name '*.before-*' ! -name '*.before_*' ! -name .git \
        ! -name en_eval.pdf ! -name en_subject.pdf \
        ! -name es_eval.pdf \
        -printf '%P
' | sort > "$source_list"

    find "$DEST_DIR" -type f \
        ! -path '*/.gradle/*' ! -path '*/.kotlin/*' \
        ! -path '*/.idea/*' ! -path '*/build/*' \
        ! -name local.properties ! -name '*.before-*' ! -name '*.before_*' ! -name .git \
        ! -name en_eval.pdf ! -name en_subject.pdf \
        ! -name es_eval.pdf \
        -printf '%P
' | sort > "$dest_list"

    local exclusive_count
    exclusive_count=$(comm -13 "$source_list" "$dest_list" | tee /dev/tty | wc -l)

    if [[ "$exclusive_count" -eq 0 ]]; then
        echo "No hay archivos exclusivos del destino."
    fi

    echo
    echo "Archivos exclusivos que se conservarán: $exclusive_count"

    echo
    echo "========== EXCLUSIONES =========="
    printf '  %s
' "${EXCLUDES[@]}"

    echo
    echo "No se utiliza rsync --delete."
    echo "No se sobrescribirán cambios locales diferentes del origen."
    echo "Los tres PDF permanecerán en el destino sin copiarse."

    rm -f "$source_list" "$dest_list"

    confirm_action || {
        rm -f "$preview_file" "$after_file"
        echo "[INFO] Sincronización cancelada."
        return 0
    }

    # Revalidar inmediatamente antes de copiar.
    validate_destination || {
        rm -f "$preview_file" "$after_file"
        return 1
    }

    check_pdfs || {
        rm -f "$preview_file" "$after_file"
        return 1
    }

    echo
    echo "========== COPIA =========="

    if ! rsync -rltcvi \
        "${exclude_args[@]}" \
        "$PROJECT_DIR/" "$DEST_DIR/"; then
        rm -f "$preview_file" "$after_file"
        echo "[ERROR] La copia no terminó correctamente."
        return 1
    fi

    echo
    echo "========== VERIFICACIÓN =========="

    check_pdfs || {
        rm -f "$preview_file" "$after_file"
        return 1
    }

    if ! rsync -rltcni --out-format='%i|%n' \
        "${exclude_args[@]}" \
        "$PROJECT_DIR/" "$DEST_DIR/" > "$after_file"; then
        rm -f "$preview_file" "$after_file"
        return 1
    fi

    if awk -F'|' '$1 ~ /^>f/ { found=1 } END { exit !found }' "$after_file"; then
        echo "[ERROR] Todavía hay archivos pendientes de sincronizar:"
        sed 's/|/  /' "$after_file"
        rm -f "$preview_file" "$after_file"
        return 1
    fi

    rm -f "$preview_file" "$after_file"

    echo
    echo "[OK] Sincronización verificada."
    echo "No se han borrado archivos ni realizado commits/pushes."
    echo
    echo "========== ESTADO GIT DEL SUBMÓDULO =========="
    git -C "$DEST_DIR" status --short

    return 0
}

action_help() {
    header
    cat <<'HELP'
AYUDA PARA DESARROLLO Y EVALUACIÓN

DESARROLLO
  Abre Android Studio y trabaja en goinfre.
  Compila con assembleDebug; no es necesario hacer clean.

EMULADOR
  Inicia el AVD antes de abrir o reinstalar.
  Para actualizar usa adb install -r.
  Simula SMS con un remitente conocido y otro desconocido.

FOTOGRAFÍAS
  Copia una imagen o recupera todas las imágenes permitidas de imgs/.
  Los iconos y recursos gráficos protegidos nunca se transfieren.
  Las imágenes se guardan en Pictures/ft_hangouts_test.
  Comprueba persistencia después de cerrar y abrir la app.

PRUEBAS
  Revisa logcat, SQLite y regreso desde segundo plano.
  Comprueba idiomas, permisos, CRUD y conversaciones.

PUBLICACIÓN
  Ejecuta primero la comprobación previa a evaluación.
  Revisa la simulación antes de sincronizar con sgoinfre.
  No se borran archivos ni se hacen commits o pushes.

IMPORTANTE
  El proyecto activo está en goinfre.
  sgoinfre es la copia de entrega.
  No trabajes directamente en la copia de entrega.
HELP
}

main_menu() {
    while true; do
        header
        cat <<'MENU'
  A) DESARROLLO
   1) Abrir proyecto en Android Studio
   2) Comprobar entorno
   3) Compilar proyecto (APK debug)
   4) Verificar APK

  B) EMULADOR
   5) Abrir aplicación
   6) Reinstalar APK existente
   7) Compilar + instalar + abrir
   8) Iniciar / preparar emulador
   9) Cerrar emulador
  10) Simular recepción de SMS

  C) DISPOSITIVO FÍSICO
  11) Compilar + instalar + abrir en móvil

  D) PRUEBAS
  12) Copiar imagen desde imgs/
  13) Ver logcat
  14) Probar HOME / regreso
  15) Diagnóstico SQLite
  16) Listar dispositivos ADB
  21) Recuperar todas las imágenes permitidas de imgs/

  E) PUBLICACIÓN
  17) Comprobación previa a evaluación
  18) Sincronizar con sgoinfre

  F) DIAGNÓSTICO Y AYUDA
  19) Diagnóstico técnico y exportar informe
  20) Ayuda para evaluación

   0) Salir
MENU
        echo
        read -r -p "Selecciona una opción: " option
        echo

        case "$option" in
            1) action_studio ;;
            2) action_environment ;;
            3) action_build ;;
            4) action_verify_apk ;;
            5) action_launch ;;
            6) action_install_existing ;;
            7) action_build_install_emulator ;;
            8) action_start_emulator ;;
            9) action_stop_emulator ;;
            10) action_sms ;;
            11) action_physical_install ;;
            12) action_push_image ;;
            13) action_logcat ;;
            14) action_home_test ;;
            15) action_db_check ;;
            16) action_devices ;;
            17) action_pre_eval ;;
            18) action_sync ;;
            19) action_diagnostics ;;
            20) action_help ;;
            21) action_restore_all_images ;;
            0) echo "Hasta pronto."; exit 0 ;;
            *) echo "[ERROR] Opción no válida." ;;
        esac

        echo
        pause
    done
}

if [[ ! -f "$PROJECT_DIR/gradlew" || ! -d "$PROJECT_DIR/app" ]]; then
    echo "[ERROR] El script no está en la raíz del proyecto."
    exit 1
fi

main_menu

