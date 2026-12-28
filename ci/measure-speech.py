"""Measure projections of a controlled PCM16 speech + test signal mixture.
Run with a mono WAV of speech and a host build of the RNNoise library."""
import ctypes as C
import sys
import numpy as np
from scipy.io import wavfile
from scipy.signal import resample_poly

lib = C.CDLL(sys.argv[1])
lib.rnnoise_create.restype = C.c_void_p
lib.rnnoise_destroy.argtypes = [C.c_void_p]
frame = lib.rnnoise_process_frame
frame.argtypes = [C.c_void_p] * 3
frame.restype = C.c_float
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
    state = lib.rnnoise_create()
    y = np.zeros_like(x)
    for i in range(0,len(x),480):
        frame(state,y[i:].ctypes.data,x[i:].ctypes.data)
    lib.rnnoise_destroy(state)
    mix = .85*(1-.996**np.arange(1,len(x)+1))
    output = mix*np.r_[1.4*y[480:],x[-480:]] + (1-mix)*x
    gains = np.linalg.lstsq(np.stack([voice,background],1),output,rcond=None)[0]
    print('Voice / background (dB)',20*np.log10(abs(gains)))
