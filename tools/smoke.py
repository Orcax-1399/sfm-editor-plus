"""Launch a separate Linux client using Prism's local NeoForge installation."""
from prism import *
import subprocess, shutil, tempfile, sys

def run(game):
    mods = game/'mods'
    mods.mkdir(exist_ok=True)
    full = '--pack' in sys.argv
    if full:
        # Fresh target. Only the pack files needed at startup, no player/world data.
        folders = ('config','defaultconfigs','coremods','kubejs','resourcepacks')
        files = [f for directory in folders for f in (MODS.parent/directory).rglob('*') if f.is_file()]
        files += [f for f in MODS.glob('*.jar') if not f.name.startswith('sfm-editor-plus-')]
        names = b''.join(os.fsencode(f.relative_to(MODS.parent))+b'\0' for f in files if not f.is_symlink())
        for mode in ('-rltHn', '-rltH'):
            subprocess.run(['rsync',mode,'--from0','--files-from=-',str(MODS.parent)+'/',str(game)+'/'],
                           input=names,check=True)
    else:
        extras = [] if '--minimal' in sys.argv else [mod(pattern) for pattern in (
            'Mekanism-1.21.1-*.jar','jei-1.21.1-*.jar','jecharacters-*.jar','SFM-Factory-Studio-*.jar',
            'sfmgui-1.21.1-1.0.5.jar')]
        for jar in dependencies()+extras:
            shutil.copyfile(jar,mods/jar.name)
    shutil.copyfile(OUTPUT,mods/OUTPUT.name)
    classes = game/'test-classes'
    compile_java(ROOT/'src/smoke/java',classes,classpath([OUTPUT,compile_cp()]))
    subprocess.run([JDK/'jar','--create','--file',mods/'smoke.jar','-C',classes,'.','-C',ROOT/'src/smoke/resources','.'],check=True)
    with zipfile.ZipFile(NEODIR/f'neoforge-{NEO}-installer.jar') as installer:
        version = json.loads(installer.read('version.json'))
    jvm = [s.replace('${library_directory}',str(LIB)).replace('${classpath_separator}',os.pathsep)
           .replace('${version_name}','1.21.1') for s in version['arguments']['jvm']]
    modules = set(jvm[jvm.index('-p')+1].split(os.pathsep))
    # Prism normally exposes version.json to early transformers such as CustomSkinLoader.
    metadata = game/'mc-metadata.jar'
    with zipfile.ZipFile(LIB/'com/mojang/minecraft/1.21.1/minecraft-1.21.1-client.jar') as vanilla, zipfile.ZipFile(metadata,'w') as dest:
        dest.writestr('version.json',vanilla.read('version.json'))
    jvm = [s+',mc-metadata' if s.startswith('-DignoreList=') else s for s in jvm]
    cp = classpath([metadata]+[jar for jar in libraries() if str(jar) not in modules])
    args = [JDK/'java','-Xmx10G' if full else '-Xmx4G','-XX:ActiveProcessorCount=6',*jvm,'-cp',cp,
            version['mainClass'], *version['arguments']['game'], '--username','EditorTest',
            '--accessToken','0','--uuid','00000000-0000-0000-0000-000000000001',
            '--version','1.21.1','--gameDir',game,'--assetsDir',PRISM/'assets','--assetIndex','17',
            '--width','1120','--height','720']
    lang = 'en_us' if '--english' in sys.argv else 'zh_cn'
    (game/'options.txt').write_text(f'lang:{lang}\nguiScale:2\nskipMultiplayerWarning:true\nonboardAccessibility:false\n')
    env = os.environ.copy()
    env.pop('CLASSPATH',None)
    env.pop('WAYLAND_DISPLAY',None)
    env.update(LIBGL_ALWAYS_SOFTWARE='1',__GLX_VENDOR_LIBRARY_NAME='mesa',ALSOFT_DRIVERS='null')
    display = BUILD/'display/usr/bin/Xvfb'
    with subprocess.Popen([display if display.exists() else 'Xvfb','-displayfd','1','-screen','0','1280x800x24',
                           '-nolisten','tcp','-noreset'],stdout=subprocess.PIPE) as server:
        try:
            env['DISPLAY'] = ':'+str(int(server.stdout.readline()))
            with (game/'launch.log').open('w') as log:
                result = subprocess.run(args,cwd=game,env=env,stdout=log,stderr=subprocess.STDOUT,timeout=220 if full else 80)
            if result.returncode or not (game/'passed').is_file(): raise SystemExit('Smoke test failed')
        finally:
            server.terminate()

if __name__ == '__main__':
    game = Path(tempfile.mkdtemp(prefix='smoke-',dir=BUILD))
    print(game,flush=True)
    try:
        run(game)
    except subprocess.TimeoutExpired:
        raise SystemExit(f'Test timed out, see {game}/launch.log')
    finally:
        # All staged mods and configs belong to this run. Keep the log and screenshots only.
        for name in ('mods','config','defaultconfigs','kubejs','coremods','resourcepacks'):
            staged = game/name
            if staged.is_dir() and not staged.is_symlink():
                shutil.rmtree(staged)
    print('Client smoke test passed')
