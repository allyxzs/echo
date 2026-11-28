#!/usr/bin/env python3
"""
Procedural WAV sound effects for ECHO 2.0 using only the Python standard library.
Output: assets/audio/*.wav (mono 16-bit, 22050 Hz unless noted).
"""
import math, os, wave, struct

SR = 22050
OUT = "assets/audio"
os.makedirs(OUT, exist_ok=True)

def write_wav(name, samples):
    path = os.path.join(OUT, name)
    with wave.open(path, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", max(-32767, min(32767, int(s)))) for s in samples))

def tone(freq, dur, vol=0.3, wave_type="sine", decay=1.0):
    n = int(SR * dur)
    out = []
    for i in range(n):
        t = i / SR
        x = (2 * math.pi * freq * t)
        if wave_type == "sine": v = math.sin(x)
        elif wave_type == "square": v = 1.0 if math.sin(x) >= 0 else -1.0
        elif wave_type == "saw": v = 2 * (t * freq - math.floor(t * freq + 0.5))
        else: v = 0.0
        env = math.exp(-t * decay)
        out.append(v * vol * env)
    return out

def noise(dur, vol=0.2, decay=3.0):
    n = int(SR * dur); out = []
    for i in range(n):
        r = random01() * 2 - 1
        out.append(r * vol * math.exp(-i / SR * decay))
    return out

def random01():
    import random as _r
    return _r.random()

# Emit sounds
write_wav("echo_finger_snap.wav", noise(0.08, 0.4, 60.0))
write_wav("echo_footstep_concrete.wav", noise(0.12, 0.25, 40.0))
write_wav("echo_footstep_metal.wav", tone(220, 0.1, 0.2, "square", 50.0))
write_wav("echo_footstep_water.wav", tone(80, 0.15, 0.15, "sine", 30.0))
write_wav("echo_whistle.wav", tone(880, 0.4, 0.25, "sine", 8.0))
write_wav("echo_pulse_electronic.wav", tone(150, 0.6, 0.3, "square", 10.0))
write_wav("echo_scream.wav", noise(1.0, 0.5, 5.0))
write_wav("echo_thrown.wav", tone(400, 0.25, 0.2, "square", 60.0))
write_wav("echo_amplified.wav", tone(90, 1.2, 0.35, "saw", 4.0))

# UI / ambience
write_wav("ui_hover.wav", tone(700, 0.06, 0.15, "sine", 30.0))
write_wav("ui_click.wav", tone(1100, 0.05, 0.2, "square", 80.0))
write_wav("ambient_drone.wav", tone(55, 2.0, 0.05, "sine", 1.0))

# Danger / heartbeat
write_wav("danger_heartbeat.wav", tone(60, 0.5, 0.35, "square", 40.0))
write_wav("danger_alarm.wav", tone(900, 0.3, 0.3, "square", 10.0))

print("Audio generated under", OUT)