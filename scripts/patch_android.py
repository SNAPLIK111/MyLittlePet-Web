from pathlib import Path
p=next(Path('android/app/src/main/java').rglob('MainActivity.java'))
s=p.read_text();s=s.replace('extends BridgeActivity {}','extends BridgeActivity {\n @Override public void onCreate(android.os.Bundle state) {\n super.onCreate(state);\n if (android.os.Build.VERSION.SDK_INT >= 23 && checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 42);\n }\n}')
p.write_text(s)
