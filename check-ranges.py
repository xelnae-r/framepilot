"""Prüft, dass alle Versionen, die sich eine Jar teilen, exakt denselben Mod-Code ergeben."""
import glob, hashlib, sys, zipfile

groups = {}
for line in open('versions.txt', encoding='utf-8'):
    if line.strip() and not line.startswith('#'):
        mc, _, _, jar_range = (part.strip() for part in line.split('|'))
        jar = [j for j in glob.glob(f'versions/{mc}/build/libs/*.jar') if 'sources' not in j]
        assert len(jar) == 1, (mc, jar)
        archive = zipfile.ZipFile(jar[0])
        code = {n: hashlib.sha256(archive.read(n)).hexdigest() for n in archive.namelist() if n.endswith(('.class', '.json'))}
        groups.setdefault(jar_range, []).append((mc, code))
ok = True
for jar_range, members in groups.items():
    base = members[-1][1]
    for mc, code in members:
        different = [n for n in base.keys() | code.keys() if base.get(n) != code.get(n)]
        ok &= not different
        print(f'{jar_range:16} {mc:8}', 'gleich' if not different else f'ANDERS: {different}')
sys.exit(not ok)
