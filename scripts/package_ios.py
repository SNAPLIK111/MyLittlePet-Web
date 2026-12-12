import pathlib, plistlib, subprocess, sys, tempfile, shutil, zipfile
products, output = map(pathlib.Path, sys.argv[1:])
apps = [p for p in products.glob('*.app') if (p/'Info.plist').is_file()]
if len(apps) != 1:
    raise SystemExit(f'Expected exactly one compiled iOS app, found {apps}')
app = apps[0]
info = plistlib.loads((app/'Info.plist').read_bytes())
exe = app / info['CFBundleExecutable']
assert info.get('CFBundlePackageType') == 'APPL', 'Not an application bundle'
assert exe.is_file() and exe.stat().st_size > 0, 'Missing executable'
assert 'arm64' in subprocess.check_output(['lipo','-archs',str(exe)], text=True).split(), 'Missing arm64 architecture'
assert (app/'public'/'index.html').is_file(), 'Missing game assets'
with tempfile.TemporaryDirectory() as tmp:
    root = pathlib.Path(tmp)
    (root/'Payload').mkdir()
    subprocess.run(['ditto',str(app),str(root/'Payload'/app.name)],check=True)
    subprocess.run(['ditto','-c','-k','--keepParent',str(root/'Payload'),str(output.resolve())],check=True)
with zipfile.ZipFile(output) as archive:
    assert archive.testzip() is None
    base = f'Payload/{app.name}/'
    assert archive.getinfo(base+'Info.plist').file_size > 0
    assert archive.getinfo(base+exe.name).file_size > 0
    assert archive.getinfo(base+'public/index.html').file_size > 0
print(f'Validated unsigned IPA: {output.stat().st_size} bytes')
