"""Writes lens/forms.blood from the definitions of PowerPoint's named shapes:
python3 tools/slide_shapes.py presetShapeDefinitions.xml
The file comes with ECMA-376 and is in Apache POI under
poi/src/main/resources/org/apache/poi/sl/draw/geom."""
import xml.etree.ElementTree as ET, sys, re
A='{http://schemas.openxmlformats.org/drawingml/2006/main}'
t=ET.parse(sys.argv[1]).getroot()
built={'l','t','r','b','w','h','hc','vc','ss','ls','wd2','wd3','wd4','wd5','wd6','wd8','wd10','wd12','wd32','hd2','hd3','hd4','hd5','hd6','hd8','ssd2','ssd4','ssd6','ssd8','ssd16','ssd32','cd2','cd4','cd8','3cd4','3cd8','5cd8','7cd8'}
ops={'val':'v','*/':'*','+-':'+','+/':'/','?:':'?','abs':'a','at2':'t','cat2':'k','cos':'c','max':'M','min':'m','mod':'d','pin':'p','sat2':'s','sin':'i','sqrt':'q','tan':'n'}
used=set()
def b36(n):
    s=''
    while True:
        s='0123456789abcdefghijklmnopqrstuvwxyz'[n%36]+s
        n//=36
        if n==0: return s
lines=[]
seen=set()
for sh in t:
    name=sh.tag
    if name in seen: continue
    seen.add(name)
    av=[];gd=[];ren={}
    e=sh.find(A+'avLst')
    if e is not None:
        for g in e: 
            f=g.get('fmla').split()
            assert f[0]=='val',f
            av.append(g.get('name')+' '+f[1])
    n=0
    adj={x.split()[0] for x in av}
    def R(x):
        if x in ren: return ren[x]
        if re.fullmatch(r'-?\d+',x) or x in adj or x in built: 
            if x in built: used.add(x)
            return x
        print('??',name,x); return x
    e=sh.find(A+'gdLst')
    if e is not None:
        for g in e:
            f=g.get('fmla').split()
            args=[R(x) for x in f[1:]]
            k='~'+b36(n); n+=1
            ren[g.get('name')]=k
            gd.append(ops[f[0]]+' '+' '.join(args))
    e=sh.find(A+'rect')
    rect=' '.join(R(e.get(k)) for k in 'ltrb') if e is not None else 'l t r b'
    if name=='pie': v=rect.split(); rect=' '.join([v[0],v[2],v[1],v[3]])  # two edges are swapped in the published file
    ps=[]
    for p in sh.find(A+'pathLst'):
        fill=p.get('fill','norm');st=p.get('stroke','true')
        o=[p.get('w','0'),p.get('h','0'),{'norm':'n','none':'-','lighten':'l','lightenLess':'L','darken':'d','darkenLess':'D'}[fill],'1' if st in('true','1') else '0']
        for c in p:
            k=c.tag.split('}')[1]
            if k=='close': o.append('z');continue
            if k=='arcTo': o+=['a']+[R(c.get(q)) for q in('wR','hR','stAng','swAng')];continue
            o.append({'moveTo':'m','lnTo':'l','cubicBezTo':'c','quadBezTo':'q'}[k])
            for pt in c: o+=[R(pt.get('x')),R(pt.get('y'))]
        ps.append(' '.join(o))
    lines.append('|'.join([name,','.join(av),','.join(gd),rect,';'.join(ps)]))
s='\n'.join(lines).replace('~','$')
s=s.replace('$','@')
print(len(lines),len(s),sorted(used),file=sys.stderr)
p='lens/forms.blood'
head=open(p).read().split('const PRESETS')[0]
open(p,'w').write(head+'const PRESETS: str = "\\n'+s.replace('\n','\\n')+'\\n"\n')
