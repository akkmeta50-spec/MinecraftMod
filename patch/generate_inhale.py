import math
import random
import struct
import wave
from pathlib import Path

sample_rate = 22050
duration = 0.58
rng = random.Random(14721)
low = 0.0
low2 = 0.0
samples = []

for index in range(int(sample_rate * duration)):
    time = index / sample_rate
    progress = time / duration
    attack = min(1.0, time / 0.055)
    release = min(1.0, (duration - time) / 0.13)
    envelope = max(0.0, min(attack, release)) ** 1.35
    envelope *= 0.82 + 0.18 * math.sin(math.pi * progress)

    noise = rng.uniform(-1.0, 1.0)
    low += 0.14 * (noise - low)
    low2 += 0.42 * (noise - low2)
    band = (low2 - low) * 0.85 + low * 0.16
    airy = math.sin(2.0 * math.pi * (620 + 90 * math.sin(progress * math.pi)) * time) * 0.025
    transient = math.exp(-time * 27.0) * math.sin(2.0 * math.pi * 1150 * time) * 0.08
    sample = max(-0.95, min(0.95, (band * 0.34 + airy + transient) * envelope))
    samples.append(int(sample * 32767))

output = Path("src/main/resources/assets/vapormotion/sounds/vapor_inhale.wav")
output.parent.mkdir(parents=True, exist_ok=True)
with wave.open(str(output), "wb") as sound:
    sound.setnchannels(1)
    sound.setsampwidth(2)
    sound.setframerate(sample_rate)
    sound.writeframes(b"".join(struct.pack("<h", sample) for sample in samples))
