#!/bin/bash
set -e

REMOTE_HOST="srv01br"
REMOTE_DIR="/root/builds/ricard_telemetry_native"
LOCAL_DIR="/home/alaxricard/Documentos/APK/RicardTelemetry_Native"
VERSION="1.1.0"

echo "=================================================="
echo "🚀 Compilação Remota: Ricard Tetch - Telemetria (v$VERSION)"
echo "   Servidor: $REMOTE_HOST"
echo "=================================================="

ssh "$REMOTE_HOST" "mkdir -p $REMOTE_DIR"

echo "📦 Enviando código fonte para o servidor..."
rsync -avz --delete \
    --exclude='.gradle' \
    --exclude='local.properties' \
    --exclude='build' \
    --exclude='app/build' \
    --exclude='*.apk' \
    "$LOCAL_DIR/" "$REMOTE_HOST:$REMOTE_DIR/"

echo "⚡ Compilando APK Release no servidor..."
ssh "$REMOTE_HOST" "docker run --rm \
    -v $REMOTE_DIR:/app \
    -v /root/.gradle_cache:/root/.gradle \
    -w /app \
    ghcr.io/cirruslabs/android-sdk:34 \
    ./gradlew clean assembleRelease --no-daemon --parallel --max-workers=8"

echo "📥 Baixando APK compilado para a pasta local..."
scp "$REMOTE_HOST:$REMOTE_DIR/app/build/outputs/apk/release/app-release.apk" "$LOCAL_DIR/Ricard_Telemetry_v${VERSION}_Release.apk"
cp "$LOCAL_DIR/Ricard_Telemetry_v${VERSION}_Release.apk" "$LOCAL_DIR/Ricard_Telemetry_Release.apk"

echo "=================================================="
echo "✅ Concluído com sucesso!"
echo "   Arquivo: $LOCAL_DIR/Ricard_Telemetry_v${VERSION}_Release.apk"
echo "=================================================="
