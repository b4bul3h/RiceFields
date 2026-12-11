#!/bin/sh
set -eu
cd "$(dirname "$0")"
if ! home=$(/usr/libexec/java_home -F -v 17 2>/dev/null); then
    echo "Установите JDK 17 для macOS и повторите запуск." >&2
    exit 1
fi
java="$home/bin/java"
arch=$("$java" -XshowSettings:properties -version 2>&1 | awk '/^[[:space:]]*os.arch = / {print $3; exit}')
case "$arch" in
    aarch64|arm64) platform=mac-aarch64 ;;
    x86_64|amd64) platform=mac ;;
    *) echo "Неизвестная архитектура JVM: $arch" >&2; exit 1 ;;
esac
jar=Rice.jar
if [ "${1:-}" = "--built" ]; then
    jar=build/game/Rice.jar
    shift
fi
if [ ! -f "$jar" ] || [ ! -d "lib/$platform" ]; then
    echo "Не найдены $jar или lib/$platform. Проверьте папку проекта." >&2
    exit 1
fi
exec "$java" --module-path "lib/$platform" --add-modules javafx.controls -jar "$jar" "$@"
