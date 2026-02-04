#!/usr/bin/env bash
set -euo pipefail

APP_ID="com.example.pilltracker"
FILE_NAME="last_pill_time.txt"

if [[ $# -gt 0 ]]; then
  input="$*"
else
  printf 'Enter date/time (as accepted by date -d): '
  read -r input
fi

if [[ -z "${input}" ]]; then
  echo "No date/time provided" >&2
  exit 1
fi

millis=$(date -d "$input" +%s%3N)

echo "Setting $FILE_NAME to $millis ($input)"

adb shell "echo $millis | run-as $APP_ID tee files/$FILE_NAME >/dev/null"
