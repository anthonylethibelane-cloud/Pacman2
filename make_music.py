"""Original synthesized music, no external recordings or samples."""
import math,wave,struct,random
from pathlib import Path
SR=22050;random.seed(84)
def save(name,bpm,bars,melody,style):
 beat=60/bpm;n=int(bars*4*beat*SR);out=[0.0]*n
 def note(start,length,midi,amp):
  f=440*2**((midi-69)/12);a=int(start*SR)
  for j in range(int(length*SR)):
   k=a+j
   if k>=n:break
   t=j/SR;ph=2*math.pi*f*t;env=min(1,t/.008)*max(0,1-t/length)**.7
   out[k]+=(math.sin(ph)+.22*math.sin(3*ph)+.08*math.sin(5*ph))*amp*env
 for b in range(bars*4):
  note(b*beat,beat*.8,[45,41,48,43][b//4%4],.16)
  if style=='menu':
   for j in range(int(.18*SR)):
    k=int(b*beat*SR)+j;t=j/SR
    if k<n:out[k]+=.3*math.sin(2*math.pi*(65*t+3*(1-math.exp(-25*t))))*math.exp(-22*t)
   if b%2==1:
    for j in range(int(.12*SR)):
     k=int(b*beat*SR)+j
     if k<n:out[k]+=(random.random()*2-1)*.14*math.exp(-j/SR*32)
  for half in range(2):
   t=(b+half*.5)*beat;m=melody[(b*2+half)%len(melody)]
   if m:note(t,beat*.35,m,.10 if style=='menu' else .16)
   for j in range(int(.035*SR)):
    k=int(t*SR)+j
    if k<n:out[k]+=(random.random()*2-1)*.025*(1-j/(.035*SR))
 for i in range(min(220,n)):
  out[i]*=i/220;out[n-1-i]*=i/220
 with wave.open(str(Path('res/raw')/(name+'.wav')),'wb') as w:
  w.setnchannels(1);w.setsampwidth(2);w.setframerate(SR);w.writeframes(b''.join(struct.pack('<h',int(max(-.92,min(.92,v))*32767)) for v in out))
save('menu',110,8,[69,0,72,76,0,74,72,0,65,0,69,72,0,69,67,0,72,76,79,0,76,74,72,0,67,71,74,0,72,71,67,0],'menu')
save('play',140,8,[76,79,81,84,81,79,76,72,77,81,84,86,84,81,77,74,79,83,86,88,86,83,79,76,74,77,81,83,81,77,74,71],'play')
print('Original menu and gameplay music generated.')
