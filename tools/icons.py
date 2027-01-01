# Turns the few Lucide icons the app uses (ISC licence) into path strings. Development time only.
import re,sys,os
D=sys.argv[1]
M={'power':'power','mic':'mic','branch':'git-branch','eye':'eye','heart':'heart','bulb':'lightbulb','squeeze':'fold-vertical','shield':'shield','ear':'ear','send':'arrow-up','stop':'square','slides':'presentation','present':'monitor-play','grid':'layout-grid','laser':'target','eraser':'eraser','dark':'monitor-off','leave':'log-out','key':'key-round','brain':'brain','tool':'wrench','server':'radio-tower','chat-new':'message-square-plus','pen':'pen-line','pencil':'square-pen','leaf-plus':'file-plus-corner','file-plus':'file-plus','bone':'bone','star':'star','lock':'lock','again':'refresh-cw','folder':'folder-open','out':'square-arrow-out-up-right','clip':'clipboard-copy','show':'locate-fixed','split-down':'rows-2','film':'file-text','image':'image','audio':'audio-lines','video':'clapperboard','file':'file','plus':'plus','split':'columns-2','rename':'pencil','move':'folder-input','copy':'copy','pulse':'activity','pulse-off':'heart-off','link':'link','bank':'history','reveal':'folder-search','trash':'trash-2','search':'search','x':'x','pin':'pin','text':'type','bullet':'list','task':'list-checks','number':'list-ordered','date':'calendar','clock':'clock','fold':'chevrons-down-up','alias':'at-sign','body':'book-heart','stem':'sprout','marker':'tag','reflex':'zap','finder':'crosshair','drop':'droplet','back':'arrow-left','fore':'arrow-right','map':'waypoints','links':'arrow-left-right','vial':'test-tube-diagonal','caps':'share-2','panel-left':'panel-left','panel-right':'panel-right','focus':'scan','read':'book-open','source':'code-xml','find':'text-search','save':'save','print':'printer','vitals':'heart-pulse','theme':'sun-moon','bold':'bold','italic':'italic','strike':'strikethrough','mark':'highlighter','code':'code','math':'sigma','wiki':'brackets','h1':'heading-1','h2':'heading-2','h3':'heading-3','quote':'text-quote','callout':'message-square-quote','table':'table','fence':'square-code','rule':'minus','footnote':'superscript','attach':'paperclip','sort':'arrow-down-narrow-wide','chev':'chevron-right','down':'chevron-down','up':'chevron-up','filter':'sliders-horizontal','fit':'maximize','minus':'minus','card':'sticky-note','group':'group','undo':'undo-2','redo':'redo-2','open':'external-link','return':'corner-down-left','flow':'corner-up-right','keys':'keyboard','more':'ellipsis','indent':'indent-increase','outdent':'indent-decrease','check':'check','hide':'eye-off','min':'minus','thumbs':'panel-left-dashed','width':'move-horizontal','whole':'rectangle-vertical','max':'square','restore':'copy','menu':'menu',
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
 # A red cell seen from above; a dish; a spine. A vessel is drawn as the folder it is, shut and open,
 # and the tree as folders on a branch.
 'cell':arc(12,12,8.5,8.5)+'M8.8 11.2c.6-1.700 1.800-2.500 3.400-2.500',
 'cell-plus':'M20.300 10.200A8.500 8.500 0 1 0 13.500 20.400M19 15v6M16 18h6M8.600 11.200c.6-1.700 1.800-2.500 3.400-2.500',
 'dish':arc(12,12,9,9)+arc(9.2,10,1.8,1.8)+arc(14.6,14.2,2.3,2.3)+'M14.500 8.200h.01',
 'vessel':'M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.900a2 2 0 0 1-1.690-.9L9.600 3.900A2 2 0 0 0 7.930 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2z',
 'vessel-open':'M6 14l1.500-2.900A2 2 0 0 1 9.240 10H20a2 2 0 0 1 1.940 2.500l-1.540 6a2 2 0 0 1-1.950 1.500H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h3.900a2 2 0 0 1 1.690.9l.810 1.200a2 2 0 0 0 1.670.9H18a2 2 0 0 1 2 2v2',
 'vessel-plus':'M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.900a2 2 0 0 1-1.690-.9L9.600 3.900A2 2 0 0 0 7.930 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2zM12 10v6M9 13h6',
 'tree':'M20 10a1 1 0 0 0 1-1V6a1 1 0 0 0-1-1h-2.500a1 1 0 0 1-.8-.4l-.9-1.200A1 1 0 0 0 15 3h-2a1 1 0 0 0-1 1v5a1 1 0 0 0 1 1zM20 21a1 1 0 0 0 1-1v-3a1 1 0 0 0-1-1h-2.900a1 1 0 0 1-.880-.550l-.420-.850a1 1 0 0 0-.920-.600H13a1 1 0 0 0-1 1v5a1 1 0 0 0 1 1zM3 5a2 2 0 0 0 2 2h3M3 3v13a2 2 0 0 0 2 2h3',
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
