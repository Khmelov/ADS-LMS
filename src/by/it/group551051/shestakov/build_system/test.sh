#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if [[ ! -d out ]]; then
    echo "Error: directory not found. Build via build.sh first" >&2
    exit 1
fi

LOG="$(mktemp)"
trap 'rm -f "$LOG"' EXIT

set +e
java -cp "init.jar:out:src" org.junit.runner.JUnitCore \
    by.it.a_khmelev.lesson01.Lesson01Test \
    by.it.a_khmelev.lesson02.Lesson02Test \
    by.it.a_khmelev.lesson03.Lesson03Test \
    by.it.a_khmelev.lesson04.Lesson04Test \
    by.it.a_khmelev.lesson05.Lesson05Test \
    by.it.a_khmelev.lesson06.Lesson06Test \
    by.it.a_khmelev.lesson07.Lesson07Test \
    by.it.a_khmelev.lesson08.Lesson08Test \
    by.it.a_khmelev.lesson09.testPart2Lesson09Test \
    by.it.a_khmelev.lesson10.Test_Part2_Lesson10Test \
    by.it.a_khmelev.lesson11.Test_Part2_Lesson11Test \
    by.it.a_khmelev.lesson12.Test_Part2_Lesson12Test \
    by.it.a_khmelev.lesson13.Test_Part2_Lesson13 \
    by.it.a_khmelev.lesson14.Test_Part2_Lesson14 \
    by.it.a_khmelev.lesson15.Test_Part2_Lesson15Test > "$LOG" 2>&1
STATUS=$?
set -e

if [[ $STATUS -eq 0 ]]; then
    cat "$LOG"
    grep -E '^OK \(' "$LOG" || echo "OK"
else
    if grep -qE '^[0-9]+\)' "$LOG"; then
        sed -n '/^[0-9]\+)/,$p' "$LOG"
    else
        cat "$LOG"
    fi
    exit $STATUS
fi
