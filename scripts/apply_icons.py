from pathlib import Path
from shutil import copyfile
res = Path("android/app/src/main/res")
for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
    dest = res / ("mipmap-" + density)
    dest.mkdir(parents=True, exist_ok=True)
    for name in ("ic_launcher", "ic_launcher_round", "ic_launcher_foreground"):
        copyfile(Path("assets/android") / density / (name + ".png"), dest / (name + ".png"))
for p in res.glob("mipmap-anydpi*/ic_launcher*.xml"):
    p.unlink()
