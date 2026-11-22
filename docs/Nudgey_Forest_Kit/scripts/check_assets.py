from pathlib import Path
from PIL import Image
import json
R=Path(__file__).resolve().parents[1];a=R/'androidApp/src/main/assets/forest';p=R/'art/png';m=json.loads((a/'manifest.json').read_text()); ids={x['id'] for x in m}; assert len(ids)==len(m)==52
bytes_decoded=0;file_bytes=0
for row in m:
    f=a/row['path']; im=Image.open(f); im.load(); assert list(im.size)==row['size']; assert (p/(row['id']+'.png')).exists(); bytes_decoded+=im.width*im.height*4;file_bytes+=f.stat().st_size
    if row['id'].startswith('trees/'):
        assert im.mode=='RGBA' and im.getchannel('A').getextrema()[0]==0 and im.getchannel('A').getbbox()
        assert abs(row['anchor'][0]-.5)<.001 and abs(row['anchor'][1]-.92)<.001
        assert im.size==((192,192) if row['id'].endswith('/lod') else (384,384))
        bb=im.getchannel('A').getbbox(); assert abs(bb[3]/im.height-.92)<.04, (row['id'],bb)
for sp in ['oak','pine','maple','cherry','willow']:
    assert all(f'trees/{sp}/{i}' in ids for i in range(6)); assert f'trees/{sp}/lod' in ids
assert {str(f.relative_to(a)).replace('\\','/') for f in a.rglob('*.webp')}=={r['path'] for r in m}
print(f'PASS: {len(m)} manifest rows and matching WebP files, PNG counterparts, tree alpha and anchors')
print(f'PASS: all 30 distinct stage paths and 5 LODs; {len(m)-35} environment assets')
print(f'Runtime WebP disk size: {file_bytes/1024/1024:.2f} MiB; estimated fully decoded ARGB bitmap memory: {bytes_decoded/1024/1024:.2f} MiB (does not include renderer/driver overhead).')
