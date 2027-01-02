# Turns the few Lucide icons the app uses (ISC licence) into path strings. Development time only.
import re,sys,os
D=sys.argv[1]
M={'power':'power','mic':'mic','branch':'git-branch','eye':'eye','heart':'heart','bulb':'lightbulb','squeeze':'fold-vertical','shield':'shield','ear':'ear','send':'arrow-up','stop':'square','slides':'presentation','present':'monitor-play','grid':'layout-grid','laser':'target','eraser':'eraser','dark':'monitor-off','leave':'log-out','key':'key-round','brain':'brain','tool':'wrench','server':'radio-tower','chat-new':'message-square-plus','pen':'pen-line','pencil':'square-pen','leaf-plus':'file-plus-corner','file-plus':'file-plus','bone':'bone','star':'star','lock':'lock','again':'refresh-cw','folder':'folder-open','out':'square-arrow-out-up-right','clip':'clipboard-copy','show':'locate-fixed','split-down':'rows-2','film':'file-text','image':'image','audio':'audio-lines','video':'clapperboard','file':'file','plus':'plus','split':'columns-2','rename':'pencil','move':'folder-input','copy':'copy','pulse':'activity','pulse-off':'heart-off','link':'link','bank':'history','reveal':'folder-search','trash':'trash-2','search':'search','x':'x','pin':'pin','text':'type','bullet':'list','task':'list-checks','number':'list-ordered','date':'calendar','clock':'clock','fold':'chevrons-down-up','alias':'at-sign','body':'book-heart','stem':'sprout','marker':'tag','reflex':'zap','finder':'crosshair','drop':'droplet','back':'arrow-left','fore':'arrow-right','map':'waypoints','links':'arrow-left-right','vial':'test-tube-diagonal','caps':'share-2','panel-left':'panel-left','panel-right':'panel-right','focus':'scan','read':'book-open','source':'code-xml','find':'text-search','save':'save','print':'printer','vitals':'settings','theme':'sun-moon','bold':'bold','italic':'italic','strike':'strikethrough','mark':'highlighter','code':'code','math':'sigma','wiki':'brackets','h1':'heading-1','h2':'heading-2','h3':'heading-3','quote':'text-quote','callout':'message-square-quote','table':'table','fence':'square-code','rule':'minus','footnote':'superscript','attach':'paperclip','sort':'arrow-down-narrow-wide','chev':'chevron-right','chev-left':'chevron-left','down':'chevron-down','up':'chevron-up','filter':'sliders-horizontal','fit':'maximize','minus':'minus','card':'sticky-note','group':'group','undo':'undo-2','redo':'redo-2','open':'external-link','return':'corner-down-left','flow':'corner-up-right','keys':'keyboard','more':'ellipsis','indent':'indent-increase','outdent':'indent-decrease','check':'check','hide':'eye-off','min':'minus','thumbs':'panel-left-dashed','width':'move-horizontal','whole':'rectangle-vertical','max':'square','restore':'copy','menu':'menu',
'c-note':'pencil-line','c-abstract':'clipboard-list','c-info':'info','c-todo':'circle-check','c-tip':'flame','c-success':'check','c-question':'circle-question-mark','c-warning':'triangle-alert','c-failure':'x','c-danger':'zap','c-bug':'bug','c-example':'list','c-quote':'quote'}
f=lambda v:('%.3f'%v).rstrip('0').rstrip('.')
def arc(cx,cy,rx,ry): return f'M{f(cx-rx)} {f(cy)}a{f(rx)} {f(ry)} 0 1 0 {f(2*rx)} 0a{f(rx)} {f(ry)} 0 1 0 {f(-2*rx)} 0z'
def first(d):
    # A path's opening 'm' is absolute; joined to the one before it, it would not be.
    m=re.match(r'm\s*(-?[\d.]*\.?\d+)[ ,]*(-?[\d.]*\.?\d+)\s*(.*)$',d,re.S)
    if not m: return d
    rest=m[3]
    return f'M{m[1]} {m[2]}'+('l' if rest and (rest[0].isdigit() or rest[0] in '-.') else '')+rest
def conv(svg):
    o=[]
    for tag,at in re.findall(r'<(path|circle|ellipse|line|rect|polyline|polygon)\s([^>]*?)/>',svg,re.S):
        a=dict(re.findall(r'([\w-]+)="([^"]*)"',at)); g=lambda k,d=0.:float(a.get(k,d))
        if tag=='path': o.append(first(a['d']))
        elif tag=='circle': o.append(arc(g('cx'),g('cy'),g('r'),g('r')))
        elif tag=='ellipse': o.append(arc(g('cx'),g('cy'),g('rx'),g('ry')))
        elif tag=='line': o.append(f"M{f(g('x1'))} {f(g('y1'))}L{f(g('x2'))} {f(g('y2'))}")
        elif tag=='rect':
            x,y,w,h=g('x'),g('y'),g('width'),g('height'); r=g('rx',g('ry'))
            o.append(f'M{f(x+r)} {f(y)}h{f(w-2*r)}a{f(r)} {f(r)} 0 0 1 {f(r)} {f(r)}v{f(h-2*r)}a{f(r)} {f(r)} 0 0 1 {f(-r)} {f(r)}h{f(2*r-w)}a{f(r)} {f(r)} 0 0 1 {f(-r)} {f(-r)}v{f(2*r-h)}a{f(r)} {f(r)} 0 0 1 {f(r)} {f(-r)}z')
        else:
            p=re.split(r'[ ,]+',a['points'].strip()); o.append('M'+' '.join(p)+('z' if tag=='polygon' else ''))
    return ''.join(o)
own={
 # Made to be filled: a large and a small light, the one who asks, and a question on its way.
 'spark':'M10 2.500c1 5 2.500 6.500 7.500 7.500c-5 1-6.500 2.500-7.500 7.500c-1-5-2.500-6.500-7.500-7.500c5-1 6.500-2.500 7.500-7.500zM18.500 14c.5 2.600 1.400 3.500 4 4c-2.600.5-3.500 1.400-4 4c-.5-2.600-1.400-3.500-4-4c2.600-.5 3.500-1.400 4-4z',
 'person':'M12 12.200a4.600 4.600 0 1 0 0-9.200a4.600 4.600 0 0 0 0 9.200zM3.500 21c0-4 3.800-6.800 8.500-6.800s8.500 2.800 8.500 6.800z',
 'plane':'M3.400 3.300L21.500 11.300a.8.8 0 0 1 0 1.400L3.400 20.700a.8.8 0 0 1-1.100-1L5 13.200L13.500 12L5 10.800L2.300 4.300a.8.8 0 0 1 1.100-1z',
 # A red cell seen from above; a dish; a spine. A vessel is drawn as the folder it is, shut and open.
 'cell':arc(12,12,8.5,8.5)+'M8.8 11.2c.6-1.700 1.800-2.500 3.400-2.500',
 'cell-plus':'M20.300 10.200A8.500 8.500 0 1 0 13.500 20.400M19 15v6M16 18h6M8.600 11.200c.6-1.700 1.800-2.500 3.400-2.500',
 'dish':arc(12,12,9,9)+arc(9.2,10,1.8,1.8)+arc(14.6,14.2,2.3,2.3)+'M14.500 8.200h.01',
 'vessel':'M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.900a2 2 0 0 1-1.690-.9L9.600 3.900A2 2 0 0 0 7.930 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2z',
 'tree':'M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.900a2 2 0 0 1-1.690-.9L9.600 3.900A2 2 0 0 0 7.930 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2z',
 'vessel-open':'M6 14l1.500-2.900A2 2 0 0 1 9.240 10H20a2 2 0 0 1 1.940 2.500l-1.540 6a2 2 0 0 1-1.950 1.500H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h3.900a2 2 0 0 1 1.690.9l.810 1.200a2 2 0 0 0 1.670.9H18a2 2 0 0 1 2 2v2',
 'vessel-plus':'M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.900a2 2 0 0 1-1.690-.9L9.600 3.900A2 2 0 0 0 7.930 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2zM12 10v6M9 13h6',
 # The four files that wear an organ: a body to fill, and lines on it. See `organ` in body/app/ui.blood.
 'organ-heart':'M9.2 7.6C6.2 8 4.400 10.400 4.600 13.400C4.900 17.600 9 21 13.200 21.300C16.400 21.500 18.900 19.300 19.200 15.900C19.500 12.300 17.600 8.700 14.600 7.700C13 7.200 11 7.300 9.200 7.600Z',
 'organ-brain':'M9.800 3.800C7.400 3.400 5.600 4.600 5.200 6.400C3.200 7 2.100 8.900 2.600 10.900C1.700 12.500 2 14.700 3.700 15.700C4.200 17.500 6 18.400 7.900 17.900C9 18.900 10.700 19 12 18.200L13.300 21.200L16 20.700L15.500 17.900C17.600 18.300 19.600 17.300 20.200 15.400C21.900 14.300 22.400 12 21.500 10.400C21.700 8.100 20.300 6.300 18.300 5.900C17.400 4.200 15.400 3.300 13.500 3.900C12.300 3.200 10.900 3.200 9.800 3.800Z',
 'organ-lung':'M10.300 10.200C10.300 7.300 8.700 6.100 7.100 7.700C4.300 10.500 2.300 15 2.300 18.500C2.300 20.900 3.900 21.600 6 20.900C8 20.200 10.300 19.700 10.300 17.300ZM13.700 10.200C13.700 7.300 15.300 6.100 16.900 7.700C19.700 10.500 21.700 15 21.700 18.500C21.700 20.900 20.100 21.600 18 20.900C16 20.200 13.700 19.700 13.700 17.300Z',
 'organ-liver':'M2.300 10.300C2.700 6.700 6.300 5 10.700 5C15.300 5 19.600 5.400 21.200 6.800C22.600 8.100 21.400 10.400 19 11.700C16.600 13 15.500 13.400 13.900 15C11.800 17.100 9.300 19.600 6.300 19.300C2.900 18.900 1.900 14.300 2.300 10.300Z',
 # Autopsy's loupe with its blade for a handle.
 'autopsy':'M2.500 9a6.500 6.500 0 1 0 13 0a6.500 6.500 0 1 0 -13 0zM13.700 13.700l2 2M15.100 16.900l1.800-1.800c2.400.8 4.300 3.200 4.800 6.300-3.300.3-6.100-1.600-6.600-4.500z',
 # Half a face, half a machine.
 'cyborg':'M12 3a7 7 0 0 0-7 7v4a7 7 0 0 0 14 0v-4a7 7 0 0 0-7-7zM12 3v4l2.500 2M19 10.500h2M19 13.500h2M8.700 12h.01M9.500 17h5'+arc(15,12,1.9,1.9),
 'spine':'M9 3h6l1 3H8zM8 9h8l1 3H7zM8 15h8l1 3H7zM12 6v3M12 12v3M12 18v3',
}
out=[]
for k in sorted(set(M)|set(own)):
    d=own.get(k) or conv(open(f'{D}/{M[k]}.svg').read())
    assert d,k
    out.append(f'        "{k}" => "{d}",')
print('''/// Icons as strokes on a 24 by 24 grid. Most are from Lucide (ISC licence, see THIRD-PARTY.md);
/// cells, dishes and the spine are this app's own. Made by tools/icons.py.
namespace atrium.icon

pub fn path(name: str) -> str {
    let d: str = match name {'''+'\n'+'\n'.join(out)+'''
        _ => "",
    }
    d
}
''')
