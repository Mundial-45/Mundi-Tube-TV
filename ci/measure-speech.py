"""Measure projections of a controlled PCM16 speech + test signal mixture.
Run with a mono WAV of speech and the JNI test build."""
import sys
import numpy as np
from scipy.io import wavfile
from scipy.signal import resample_poly

import subprocess
def focus(x, amount):
    pcm=np.clip(x,-32768,32767).astype("<i2").tobytes()
    cmd=["java","-Djava.library.path="+sys.argv[1],"-cp",sys.argv[1],"MeasureFocus",str(amount)]
    return np.frombuffer(subprocess.check_output(cmd,input=pcm),dtype="<i2").astype(float)
rate, samples = wavfile.read(sys.argv[2])
assert samples.ndim == 1
voice = resample_poly(samples.astype(float), 48000, rate)
voice = voice[:len(voice)//480*480]
assert len(voice) > 48000 and voice.std() > 0
voice *= 1800 / voice.std()
t = np.arange(len(voice)) / 48000
tones = sum(1300*np.sin(2*np.pi*f*t) for f in [196,246.94,293.66,392])
for background in (tones*(.6+.4*np.sin(13*t)),
                   1200*np.sin(2*np.pi*440*t+50*np.sin(2*np.pi*2*t))+900*np.sin(2*np.pi*265*t+40*np.sin(5.1*t)),
                   np.random.default_rng(42).normal(0,1250,len(t))):
    x = (voice + background).astype('f')
    output = focus(x,85)
    gains = np.linalg.lstsq(np.stack([voice,background],1),output,rcond=None)[0]
    print('Voice / background (dB)',20*np.log10(abs(gains)))
def rms(x):
    return np.sqrt(np.mean(x[:len(x)//960*960].reshape(-1,960)**2,axis=1))
for amount in (85,100):
    active=rms(voice)>120
    drops=20*np.log10((rms(focus(voice,amount))+.01)/(rms(voice)+.01))
    print(amount, "drops over 10 dB",sum(drops[active]<-10),"of",sum(active),"worst",drops[active].min())
