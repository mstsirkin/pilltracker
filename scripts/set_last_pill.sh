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

epoch_sec=$(date -d "$input" +%s)
host_now=$(date +%s)
device_now=$(adb shell date +%s | tr -d '\r')
offset=$((device_now - host_now))
device_epoch=$((epoch_sec + offset))

echo "Setting $FILE_NAME using device clock for \"$input\""

adb shell "echo $((device_epoch * 1000)) | run-as $APP_ID tee files/$FILE_NAME >/dev/null"
