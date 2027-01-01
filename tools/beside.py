"""Starts and ends Autopsy for the driver, as the windows of Atrium do:  tools/beside.py SETTINGS-FOLDER AUTOPSY"""
import os,subprocess,sys,time
base,exe=sys.argv[1:3]
one=None
ask,end=base+'/autopsy.ask',base+'/autopsy.end'
log=sys.stderr
while os.path.exists(base):
    if os.path.exists(ask):
        v=open(ask).read().split('\n'); os.remove(ask)
        if one: one.stdin.close(); one.wait(); one=None
        log.write(f'{time.time():.2f} {v[0]}\n'); log.flush()
        if v[0]=='start':
            one=subprocess.Popen([exe,'.','--with-parent'],cwd=v[1],stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,env=dict(os.environ,AUTOPSY_TOKEN=v[2],AUTOPSY_BRAVE_KEY=v[3],AUTOPSY_MARGINALIA_KEY=v[4]))
    if one and one.poll() is not None:
        open(end+'.t','wb').write(f'{one.returncode}\n'.encode()+one.stdout.read()); os.rename(end+'.t',end); log.write(f'{time.time():.2f} ended {one.returncode}\n'); log.flush(); one=None
    time.sleep(0.01)
if one: one.kill()
