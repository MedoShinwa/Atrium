"""Cuts the open-licensed source fonts down to the weights and scripts Atrium carries."""
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer
from fontTools import subset
import os
S='src/'
LAT='U+0020-007E,U+00A0-024F,U+0250-02AF,U+02B0-02FF,U+0300-036F,U+1E00-1EFF,U+2000-206F,U+2070-209F,U+20A0-20BF,U+2100-214F,U+2190-21FF,U+2200-22FF,U+2500-257F,U+25A0-25FF,U+2713,U+2717,U+FB00-FB06'
CYR='U+0370-03FF,U+0400-052F'
ARA='U+0600-06FF,U+0750-077F,U+08A0-08FF,U+0590-05FF,U+200C-200F'
def cut(src,out,axes,uni,feats):
    f=TTFont(S+src)
    if axes: f=instancer.instantiateVariableFont(f,axes)
    f.save('/tmp/i.ttf')
    o=subset.Options(); o.layout_features=feats; o.hinting=False; o.desubroutinize=True; o.name_IDs=[1,2]; o.notdef_outline=True; o.drop_tables+=['DSIG','STAT','meta','gasp']
    o.layout_scripts=['*']
    f=subset.load_font('/tmp/i.ttf',o); s=subset.Subsetter(o); s.populate(unicodes=subset.parse_unicodes(uni)); s.subset(f); subset.save_font(f,out,o)
    print(out,os.path.getsize(out),len(f.getGlyphOrder()))
F=['kern','liga','init','medi','fina','rlig','ccmp','mark','mkmk','calt','locl']
for w,n in ((400,'r'),(600,'b'),(800,'x')): cut('Rubik[wght].ttf',f'soft-{n}.ttf',{'wght':w},LAT+','+CYR+','+ARA,F)
cut('Rubik-Italic[wght].ttf','soft-i.ttf',{'wght':400},LAT+','+CYR,F)
cut('Rubik-Italic[wght].ttf','soft-z.ttf',{'wght':600},LAT+','+CYR,F)
for w,n in ((400,'r'),(700,'b')):
    cut('Literata[opsz,wght].ttf',f'book-{n}.ttf',{'wght':w,'opsz':14},LAT+','+CYR,F)
    cut('Literata-Italic[opsz,wght].ttf',f'book-{"i" if n=="r" else "z"}.ttf',{'wght':w,'opsz':14},LAT+','+CYR,F)
    cut('JetBrainsMono[wght].ttf',f'mono-{n}.ttf',{'wght':w},LAT+','+CYR,['mark','mkmk','ccmp'])
cut('STIXTwoMath.ttf','math.ttf',None,'U+0020-007E,U+00A0-00FF,U+0131,U+0237,U+0300-036F,U+0370-03FF,U+2000-206F,U+20D0-20F0,U+2100-214F,U+2190-22FF,U+2300-23FF,U+2500-25FF,U+2600-266F,U+27C0-27FF,U+2900-2AFF,U+1D400-1D7FF',[])
