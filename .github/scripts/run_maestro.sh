#!/usr/bin/env bash
set -euo pipefail

export PATH="$HOME/.maestro/bin:$PATH"
APP_ID="io.appfactory.spoolledger"

mkdir -p maestro-artifacts/buttons maestro-artifacts/i18n

if ! command -v maestro >/dev/null 2>&1; then
  echo "Installing Maestro CLI..."
  curl -Ls "https://get.maestro.mobile.dev" | bash
  export PATH="$HOME/.maestro/bin:$PATH"
fi

maestro --version

# Prevent background system ANR dialogs (e.g. Pixel Launcher) from stealing focus on CI emulators
adb shell settings put secure show_first_crash_dialog 0 || true
adb shell settings put global anr_show_background 0 || true
adb shell settings put secure anr_show_background 0 || true
adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS || true

APK=$(find app/build/outputs/apk/foss/debug -name "*.apk" | head -n 1)
if [ -z "$APK" ]; then
  echo "ERROR: Could not find fossDebug APK under app/build/outputs/apk/foss/debug"
  exit 1
fi
echo "Installing $APK..."
adb install -r "$APK"

adb shell am start -W -n "${APP_ID}/io.appfactory.spoolledger.MainActivity" || true
sleep 4
adb shell uiautomator dump /sdcard/uidump.xml >/dev/null 2>&1 || true
if adb shell cat /sdcard/uidump.xml 2>/dev/null | grep -qi "isn't responding"; then
  echo "Dismissing OS ANR dialog before Maestro..."
  COORDS=$(adb shell cat /sdcard/uidump.xml | python3 -c '
import re, sys
xml = sys.stdin.read()
m = re.search(r"text=\"Close app\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", xml)
if m:
    x1, y1, x2, y2 = map(int, m.groups())
    print(f"{(x1+x2)//2} {(y1+y2)//2}")
' || true)
  if [ -n "$COORDS" ]; then
    adb shell input tap $COORDS
    sleep 2
  fi
fi

# Clear logcat buffer before E2E run for strict 0-crash assertion
adb logcat -c

# Start background screen recording (max 180s) for PR visual review
adb shell screenrecord --time-limit 180 /sdcard/maestro-run.mp4 &
REC_PID=$!

MAESTRO_EXIT=0
if [ -d ".maestro" ] && [ -n "$(find .maestro -maxdepth 1 \( -name '*.yaml' -o -name '*.yml' \))" ]; then
  maestro test .maestro/ \
    --format junit \
    --output maestro-artifacts/maestro-report.xml \
    --debug-output maestro-artifacts/debug || MAESTRO_EXIT=$?
else
  echo "::error::No .maestro/*.yaml flows found!"
  MAESTRO_EXIT=1
fi

# Collect ALL captured button screenshots whether Maestro wrote to CWD, debug-output, or ~/.maestro/tests
while IFS= read -r -d '' png; do
  cp -f "$png" "maestro-artifacts/buttons/$(basename "$png")"
done < <(find . "$HOME/.maestro" -type f -name '[0-9][0-9]_*.png' ! -path '*maestro-artifacts/buttons*' -print0 2>/dev/null || true)

adb exec-out screencap -p > maestro-artifacts/final-screen.png || true
adb shell pkill -INT screenrecord || true
wait "$REC_PID" || true
sleep 2
adb pull /sdcard/maestro-run.mp4 maestro-artifacts/maestro-run.mp4 || true

# 13-Language Real Emulator Screenshot Sweep
echo "Starting 13-language real emulator screenshot sweep..."
adb shell pm clear "$APP_ID" || true

LOCALES=(en es pt-BR fr de it ja ko zh-CN hi id tr ar)
for LOCALE in "${LOCALES[@]}"; do
  echo "Capturing locale: $LOCALE"
  adb shell cmd locale set-app-locales "$APP_ID" --locales "$LOCALE"
  adb shell am force-stop "$APP_ID"
  adb shell am start -W -n "${APP_ID}/io.appfactory.spoolledger.MainActivity" >/dev/null
  sleep 4
  adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_01_home.png" || true

  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  COORDS=$(adb shell cat /sdcard/ui.xml 2>/dev/null | python3 -c "
import sys, re, xml.etree.ElementTree as ET
raw = sys.stdin.read()
try:
    root = ET.fromstring(raw)
    for n in root.iter('node'):
        if n.attrib.get('resource-id') == 'nav_settings':
            m = re.findall(r'\d+', n.attrib.get('bounds', ''))
            if len(m) == 4:
                print((int(m[0]) + int(m[2])) // 2, (int(m[1]) + int(m[3])) // 2)
                break
except Exception:
    pass
" || true)
  if [ -n "$COORDS" ]; then
    adb shell input tap $COORDS
    sleep 2
    adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_02_settings.png" || true
  else
    echo "WARNING: Could not locate nav_settings bounds for locale $LOCALE"
  fi
done

# Reset app locale back to system default
adb shell cmd locale set-app-locales "$APP_ID" --locales "" || true

# Generate contact sheets using Python Pillow while keeping all individual PNGs
if ! python3 -c "import PIL" >/dev/null 2>&1; then
  python3 -m pip install --quiet pillow || true
fi

python3 - <<'PY'
import glob
import math
import os
from PIL import Image, ImageDraw

def make_sheet(pattern, out_path, cols):
    files = sorted(glob.glob(pattern))
    if not files:
        print(f"No screenshots found for {pattern}")
        return
    tw, th, pad, label_h = 300, 650, 12, 26
    rows = math.ceil(len(files) / cols)
    canvas = Image.new("RGB", (cols * (tw + pad) + pad, rows * (th + label_h + pad) + pad), (20, 22, 25))
    draw = ImageDraw.Draw(canvas)
    for idx, fpath in enumerate(files):
        r, c = divmod(idx, cols)
        x = pad + c * (tw + pad)
        y = pad + r * (th + label_h + pad)
        try:
            with Image.open(fpath) as im:
                im = im.convert("RGB").resize((tw, th), Image.Resampling.LANCZOS)
                canvas.paste(im, (x, y + label_h))
        except Exception as exc:
            print(f"Failed reading {fpath}: {exc}")
        draw.text((x + 4, y + 5), os.path.basename(fpath)[:38], fill=(241, 243, 246))
    canvas.save(out_path)
    print(f"Generated {out_path} with {len(files)} tiles")

make_sheet("maestro-artifacts/buttons/*.png", "maestro-artifacts/buttons_contact_sheet.png", cols=6)
make_sheet("maestro-artifacts/i18n/*.png", "maestro-artifacts/i18n_contact_sheet.png", cols=4)
PY

BTN_COUNT=$(find maestro-artifacts/buttons -name '*.png' | wc -l)
I18N_COUNT=$(find maestro-artifacts/i18n -name '*.png' | wc -l)
echo "Button PNG count: $BTN_COUNT"
echo "i18n PNG count: $I18N_COUNT"
if [ "$BTN_COUNT" -eq 0 ]; then
  echo "::error::Expected Maestro button screenshots in maestro-artifacts/buttons/ but found 0!"
  find "$HOME/.maestro" maestro-artifacts -maxdepth 4 -type f 2>/dev/null | head -n 50 || true
  MAESTRO_EXIT=1
fi

# Capture full logcat and assert zero fatal crashes for our app package
adb logcat -d > maestro-artifacts/logcat.txt || true
CRASH_HITS=$(grep -E "FATAL EXCEPTION|Process: io.appfactory.spoolledger|ANR in io.appfactory.spoolledger" maestro-artifacts/logcat.txt || true)
if echo "$CRASH_HITS" | grep -q "io.appfactory.spoolledger"; then
  echo "::error::Logcat 0-crash assertion FAILED for io.appfactory.spoolledger!"
  grep -A 25 -E "FATAL EXCEPTION|ANR in io.appfactory.spoolledger" maestro-artifacts/logcat.txt | head -n 80
  exit 1
fi
echo "PASS: Logcat 0-crash assertion verified for io.appfactory.spoolledger."

exit "$MAESTRO_EXIT"
