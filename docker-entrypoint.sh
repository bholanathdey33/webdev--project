#!/bin/sh
set -eu

port="${PORT:-10000}"
case "$port" in
    ''|*[!0-9]*)
        echo "PORT must be a numeric TCP port." >&2
        exit 1
        ;;
esac

CATALINA_OPTS="${CATALINA_OPTS:-} -Dtomcat.http.port=${port}"
export CATALINA_OPTS

exec catalina.sh run
