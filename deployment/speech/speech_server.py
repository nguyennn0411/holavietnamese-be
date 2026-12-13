"""Local Vietnamese speech service used by the backend (SpeechService.java).

  python speech_server.py <voice.onnx> [port]

POST /speak {"text": "..."} returns audio/mpeg; GET /health returns 200 when the voice is loaded.
It listens on 127.0.0.1 only: the backend authenticates learners and limits their requests.
Voice: vi_VN-vais1000-medium (CC BY 4.0). The reading rules match scripts/speech/render_speech.py in
the frontend repository, so AI replies sound like the recorded lesson clips.
"""
import json
import re
import sys
import threading
import unicodedata
from collections import OrderedDict
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

import lameenc
import numpy as np
from piper_tts import PiperVoice, SynthesisConfig

MAX_TEXT = 1500
MAX_WAITING = 4
CACHED_REPLIES = 200
CARRIERS = ('Từ này là, ', 'Đọc là, ', 'Một từ khác; ', 'Đọc to lên nhé: ')
TONES = {'\u0301': 'sac', '\u0300': 'huyen', '\u0309': 'hoi', '\u0303': 'nga', '\u0323': 'nang'}


def readable(text):
    """Drop markup and emoji that would be read aloud or break a sentence."""
    text = unicodedata.normalize('NFC', str(text))
    text = re.sub(r'[*#`_~<>|]+', ' ', text)
    text = ''.join(c for c in text if c == '\n' or unicodedata.category(c) not in ('So', 'Cs', 'Cc', 'Cf', 'Co', 'Cn'))
    text = re.sub(r'([^.!?:;,\s])[ \t]*\n+', r'\1. ', text)
    return re.sub(r'\s+', ' ', text).strip()


def pitch(x, rate):
    size, hop, peak, out = int(rate * .04), int(rate * .02), abs(x).max(), []
    for i in range(0, len(x) - 2 * size, hop):
        a = x[i:i + size]
        if np.sqrt((a * a).mean()) < peak * .05:
            continue
        lags = range(rate // 400, rate // 80)
        q = [(a @ x[i + k:i + k + size]) / np.sqrt((a @ a) * (x[i + k:i + k + size] @ x[i + k:i + k + size]) + 1) for k in lags]
        best = max(q)
        k = next(j for j, z in enumerate(q) if z >= best - .03 and (j + 1 >= len(q) or z >= q[j + 1]))
        if best > .75:
            out.append(rate / lags[k])
    return out


def tone_ok(word, f):
    if len(f) < 4:
        return False
    start, end, low, high = f[0], f[-1], min(f), max(f)
    tone = next((TONES[c] for c in unicodedata.normalize('NFD', word) if c in TONES), 'ngang')
    if tone == 'sac':
        return end > low * (1.03 if re.search(r'(p|t|c|ch)$', word) else 1.12)
    if tone == 'nga':
        return end > low * 1.12
    if tone in ('huyen', 'hoi'):
        return min(f[f.index(high):]) < high * .88
    if tone == 'nang':
        return end < high * .9
    return high / low < 1.2


class Speaker:
    def __init__(self, voice_path):
        self.voice = PiperVoice.load(voice_path)
        self.rate = self.voice.config.sample_rate
        self.lock = threading.Lock()
        self.cache = OrderedDict()

    def mp3(self, text):
        with self.lock:
            if text in self.cache:
                self.cache.move_to_end(text)
                return self.cache[text]
            data = self.encode(self.render(text))
            self.cache[text] = data
            if len(self.cache) > CACHED_REPLIES:
                self.cache.popitem(last=False)
            return data

    def synth(self, text, pace):
        config = SynthesisConfig(length_scale=pace, noise_scale=.5, noise_w_scale=.333)
        chunks = [c.audio_int16_array.astype(float) for c in self.voice.synthesize(text, syn_config=config)]
        return np.concatenate(chunks)

    def render(self, text):
        words = re.findall(r'[^\W\d_]+', text.lower())
        clean = re.sub(r'[\s.,!;:]+$', '', text)
        end = '' if clean.endswith('?') else '.'
        if 0 < len(words) <= 2 and not re.search(r'\d', text):
            # The voice loses the tone of isolated words: read them in a sentence and cut them out.
            spare = None
            for attempt in range(12):
                y = self.after_pause(self.synth(CARRIERS[attempt % len(CARRIERS)] + clean.lower() + end, 1.5 if len(words) == 1 else 1.7))
                if y is None or not .13 * len(words) < len(y) / self.rate < .55 + .45 * len(words):
                    continue
                if len(words) == 2 or tone_ok(words[0], pitch(y, self.rate)):
                    return y
                spare = y if spare is None else spare
            if spare is not None:
                return spare
        return self.synth(clean + end, 1.5)

    def after_pause(self, x):
        hop = int(self.rate * .01)
        level = np.array([np.sqrt((x[i:i + hop] ** 2).mean()) for i in range(0, len(x) - hop, hop)])
        loud = np.flatnonzero(level > level.max() * .03)
        gaps = [(b - a, b) for a, b in zip(loud, loud[1:]) if b - a >= 10]
        if not gaps:
            return None
        y = x[max(0, (max(gaps)[1] - 3) * hop):(loud[-1] + 6) * hop].copy()
        fade = int(self.rate * .015)
        y[:fade] *= np.linspace(0, 1, fade)
        y[-fade:] *= np.linspace(1, 0, fade)
        return y

    def encode(self, x):
        x = x / max(abs(x).max(), 1) * 26000
        x = np.concatenate([np.zeros(int(self.rate * .08)), x, np.zeros(int(self.rate * .12))]).astype(np.int16)
        encoder = lameenc.Encoder()
        encoder.set_bit_rate(40)
        encoder.set_in_sample_rate(self.rate)
        encoder.set_channels(1)
        encoder.set_quality(5)
        encoder.silence()
        return bytes(encoder.encode(x.tobytes()) + encoder.flush())


def handler(speaker):
    waiting = threading.BoundedSemaphore(MAX_WAITING)

    class Handler(BaseHTTPRequestHandler):
        timeout = 15

        def reply(self, status, body=b'', kind='text/plain'):
            self.send_response(status)
            self.send_header('Content-Type', kind)
            self.send_header('Content-Length', str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def do_GET(self):
            self.reply(200 if self.path == '/health' else 404)

        def do_POST(self):
            if self.path != '/speak':
                return self.reply(404)
            try:
                length = int(self.headers.get('Content-Length', 0))
                if not 0 < length <= MAX_TEXT * 8:
                    return self.reply(400)
                text = readable(json.loads(self.rfile.read(length))['text'])
            except (ValueError, KeyError, TypeError):
                return self.reply(400)
            if not re.search(r'\w', text) or len(text) > MAX_TEXT:
                return self.reply(400)
            if not waiting.acquire(blocking=False):
                return self.reply(503)
            try:
                data = speaker.mp3(text)
            finally:
                waiting.release()
            self.reply(200, data, 'audio/mpeg')

        def log_message(self, *args):
            """Learner conversations are not written to the log."""

    return Handler


if __name__ == '__main__':
    port = int(sys.argv[2]) if len(sys.argv) > 2 else 5005
    server = ThreadingHTTPServer(('127.0.0.1', port), handler(Speaker(sys.argv[1])))
    print('Speech service ready on port', server.server_address[1], flush=True)
    server.serve_forever()
