"""Build a single data pack for Paper 26.3 and 26.4 (Python 3)."""
from pathlib import Path
import json
import zipfile
from itertools import product

radii = dict(iron=50, gold=85, emerald=120, diamond=185, netherite=250)
files = {}
def obj(path, value):
    files[path] = json.dumps(value, indent=2, ensure_ascii=False)
def function(name, *lines):
    files[f'data/brange/function/{name}.mcfunction'] = '\n'.join(lines)+'\n'

obj('pack.mcmeta', {'pack':{'min_format':[121,0],'max_format':[129,0],
    'description':'Beacon Pyramids · Paper 26.3 / 26.4 · 50 / 85 / 120 / 185 / 250'}})
obj('data/minecraft/tags/function/load.json', {'values':['brange:load']})
obj('data/brange/advancement/placed.json', {
    'criteria':{'placed':{'trigger':'minecraft:placed_block','conditions':{
        'location':{'type':'minecraft:match_block','blocks':'minecraft:beacon'}}}},
    'rewards':{'function':'brange:placed'}})
function('placed','advancement revoke @s only brange:placed',
         'execute at @s anchored eyes positioned ^ ^ ^ align xyz run function brange:near')

def scan(xs,ys):
    for x,y,z in product(xs,ys,xs):
        yield f'execute positioned ~{x} ~{y} ~{z} if block ~ ~ ~ minecraft:beacon run function brange:register'
function('near',*scan(range(-6,7),range(-6,7)))
function('walk',*scan(range(-2,3),range(-2,5)))
marker='@e[type=minecraft:marker,tag=brange.pyramid'
function('register',
    'execute unless block ~ ~ ~ minecraft:beacon run return 0',
    f'execute align xyz positioned ~0.5 ~0.5 ~0.5 unless entity {marker},distance=..0.1] run function brange:add')
function('add','summon minecraft:marker ~ ~ ~ {Tags:["brange.pyramid"]}',
         'function brange:check')
function('load','schedule function brange:poll 1t replace')
function('poll','schedule function brange:poll 40t replace',
         f'execute as {marker}] at @s run function brange:watch',
         'execute as @a at @s align xyz run function brange:walk')
function('watch','execute unless block ~ ~ ~ minecraft:beacon run return run kill @s',
         'function brange:check')
def write(r):
    nbt='{"Paper.Range":'+str(r)+'.0d}'
    return f'execute unless data block ~ ~ ~ {nbt} run data merge block ~ ~ ~ {nbt}'
function('reset',write(-1))
function('check',
    *(f'execute unless loaded ~{x} ~ ~{z} run return 0' for x,z in product((-4,4),repeat=2)),
    *(f'execute if block ~ ~-1 ~ minecraft:{m}_block run return run function brange:base/{m}' for m in radii),
    'function brange:reset')
for m,r in radii.items():
    checks=[]
    for i in range(1,5):
        for x,z in product(range(-i,i+1),repeat=2):
            checks.append(f'execute unless block ~{x} ~-{i} ~{z} minecraft:{m}_block run return run function brange:reset')
    assert len(set(checks))==164
    function('base/'+m,*checks,write(r))
function('uninstall','schedule clear brange:poll',
         f'execute as {marker}] at @s if block ~ ~ ~ minecraft:beacon run function brange:reset',
         f'kill {marker}]')
Path('dist').mkdir(exist_ok=True)
with zipfile.ZipFile('dist/BeaconPyramids-26.3-26.4.zip','w',zipfile.ZIP_DEFLATED) as z:
    for name,value in files.items():
        z.writestr(name,value)
