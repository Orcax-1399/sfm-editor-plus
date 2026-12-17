"""Resolve only the requested Prism component versions. Never touch account data."""
from pathlib import Path
import json, os, zipfile, tomllib

ROOT = Path(__file__).resolve().parents[1]
PRISM = Path(os.environ.get('PRISM_ROOT', Path.home()/'.local/share/PrismLauncher'))
MODS = Path(os.environ.get('SFM_MODS', PRISM/'instances/PlaytoDeath-ExtremeCareers-v1.0.7/minecraft/mods'))
LIB = PRISM/'libraries'
JDK = Path(os.environ.get('JAVA_HOME', PRISM/'java/java-runtime-delta'))/'bin'
NEO = '21.1.267'
NEODIR = LIB/'net/neoforged/neoforge'/NEO
BUILD = ROOT/'build'
RESOURCES = ROOT/'src/main/resources'
VERSION = tomllib.loads((RESOURCES/'META-INF/neoforge.mods.toml').read_text())['mods'][0]['version']
OUTPUT = BUILD/f'libs/sfm-editor-plus-1.21.1-{VERSION}.jar'

def mod(pattern):
    matches = list(MODS.glob(pattern))
    if len(matches) != 1:
        raise SystemExit(f'Expected one {pattern} in {MODS}, found {len(matches)}')
    return matches[0]

def dependencies():
    return [mod('Super Factory Manager (SFM)-MC1.21.1-4.34.0.jar')]

def libraries():
    seen = set()
    for uid, version in [('net.neoforged', NEO), ('net.minecraft','1.21.1'), ('org.lwjgl3','3.3.3')]:
        component = json.loads((PRISM/f'meta/{uid}/{version}.json').read_text())
        for entry in component['libraries']:
            group, name, ver, *classifier = entry['name'].split(':')
            if name in ('java-objc-bridge','ForgeWrapper'): continue
            if 'natives-' in name and not name.endswith('natives-linux'): continue
            key = (group, name, *classifier)
            if key in seen: continue
            seen.add(key)
            jar = LIB/group.replace('.', '/')/name/ver/('-'.join([name,ver,*classifier])+'.jar')
            if not jar.exists(): raise FileNotFoundError(jar)
            yield jar

def classpath(paths):
    return os.pathsep.join(map(str, paths))

def compile_java(source, target, cp):
    import subprocess
    target.mkdir(parents=True, exist_ok=True)
    subprocess.run([JDK/'javac', '--release', '21', '-encoding', 'UTF-8', '-proc:none',
                    '-classpath', cp, '-d', target, *sorted(source.rglob('*.java'))], check=True)

def compile_cp():
    return classpath([NEODIR/f'neoforge-{NEO}-{kind}.jar' for kind in ('client','universal')]
                   + [LIB/'net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar'] + dependencies() + [mod('Mekanism-1.21.1-*.jar')] + list(libraries()))

def build():
    import subprocess, tempfile, shutil
    cp = compile_cp()
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=BUILD) as temp:
        classes, tests = Path(temp)/'classes', Path(temp)/'tests'
        resources = RESOURCES
        with zipfile.ZipFile(mod('jecharacters-*.jar')) as archive:
            pinin = Path(temp)/'pinin.jar'
            pinin.write_bytes(archive.read('META-INF/jarjar/PinIn-1.6.0.jar'))
        cp = classpath([pinin,cp])
        compile_java(ROOT/'src/main/java', classes, cp)
        shutil.copyfile(ROOT/'LICENSE', classes/'LICENSE')
        langs = [json.loads((resources/f'assets/sfmplus/lang/{lang}.json').read_text())
                 for lang in ('en_us','zh_cn')]
        if langs[0].keys() != langs[1].keys() or any(
                value.count('%s') != langs[1][key].count('%s') for key,value in langs[0].items()):
            raise SystemExit('Translation keys or placeholders differ')
        mixins = json.loads((resources/'sfmplus.mixins.json').read_text())
        for mixin in mixins['client']:
            assert (classes/mixins['package'].replace('.', '/')/(mixin+'.class')).is_file()
        cp = classpath([classes,cp])
        compile_java(ROOT/'src/test/java', tests, cp)
        subprocess.run([JDK/'java','-ea','-cp',classpath([tests,cp]),'dev.orcas.sfmplus.Checks'],
                       check=True, cwd=temp)
        out = Path(temp)/'candidate.jar'
        subprocess.run([JDK/'jar','--create','--date=2026-12-17T00:00:00Z','--file',out,'-C',classes,'.','-C',resources,'.'],check=True)
        out.replace(OUTPUT)
    print(OUTPUT)

if __name__ == '__main__':
    build()
