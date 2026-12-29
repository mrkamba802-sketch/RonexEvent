#!/usr/bin/env sh
set -eu
BASE_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
EVENT_DIR="$BASE_DIR/src/main/java/ru/server/gianthouse/event"
cat "$EVENT_DIR"/EventManager.java.part0* > "$EVENT_DIR/EventManager.java"
cd "$BASE_DIR"
mvn clean package
printf '\nBuilt: target/RonexEvent-1.1.0.jar\n'
