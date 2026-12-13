#!/usr/bin/env bash
# Installs or updates the Vietnamese speech service on the VPS (Ubuntu/Debian). See README.md.
set -euo pipefail
[ "$(id -u)" = 0 ] || { echo "Run with sudo"; exit 1; }

HERE=$(cd "$(dirname "$0")" && pwd)
APP=/opt/hola-speech
PORT=5005
VOICE_URL=https://huggingface.co/rhasspy/piper-voices/resolve/main/vi/vi_VN/vais1000/medium/vi_VN-vais1000-medium.onnx

apt-get update -q
apt-get install -y -q python3-venv curl
id hola-speech >/dev/null 2>&1 || useradd --system --no-create-home --shell /usr/sbin/nologin hola-speech
install -d -m 755 "$APP"
install -m 644 "$HERE/speech_server.py" "$APP/speech_server.py"

[ -x "$APP/venv/bin/python" ] || python3 -m venv "$APP/venv"
"$APP/venv/bin/pip" install --quiet --no-cache-dir piper-tts==1.9.1 lameenc==1.9.0

fetch() { # url file sha256
  if [ ! -f "$2" ] || ! echo "$3  $2" | sha256sum --check --status; then
    curl -fsSL "$1" -o "$2.part"
    echo "$3  $2.part" | sha256sum --check --quiet
    mv "$2.part" "$2"
  fi
}
fetch "$VOICE_URL" "$APP/voice.onnx" 0567643f67b8329a46b3f0b549befc58e1e7e21ef558677768068d23a41d8471
fetch "$VOICE_URL.json" "$APP/voice.onnx.json" 19240ab1eb13e5eb9c7dd00f9d1de5db08ff88d591c5008cbd24f1a25f51e13a
chmod 644 "$APP/voice.onnx" "$APP/voice.onnx.json"

cat > /etc/systemd/system/hola-speech.service <<UNIT
[Unit]
Description=HolaVietnamese speech service (Piper)
After=network.target

[Service]
User=hola-speech
ExecStart=$APP/venv/bin/python $APP/speech_server.py $APP/voice.onnx $PORT
Environment=PYTHONUTF8=1
Restart=on-failure
RestartSec=5
Nice=5
MemoryMax=700M
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=strict
ProtectHome=true

[Install]
WantedBy=multi-user.target
UNIT

systemctl daemon-reload
systemctl enable --quiet hola-speech
systemctl restart hola-speech
for _ in $(seq 30); do
  if curl -fs "http://127.0.0.1:$PORT/health"; then echo "Speech service is running"; exit 0; fi
  sleep 1
done
journalctl -u hola-speech -n 30 --no-pager
exit 1
