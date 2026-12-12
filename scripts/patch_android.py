from pathlib import Path
p=next(Path('android/app/src/main/java').rglob('MainActivity.java'))
pkg=p.read_text().split('package ')[1].split(';')[0]
p.write_text(f'''package {pkg};
import com.getcapacitor.BridgeActivity;
public class MainActivity extends BridgeActivity {{
 @Override public void onCreate(android.os.Bundle state) {{
 registerPlugin(PetVoice.class);
 super.onCreate(state);
 }}
}}
''')
p.with_name('PetVoice.java').write_text('package '+pkg+';\n'+Path('scripts/PetVoice.java').read_text())
