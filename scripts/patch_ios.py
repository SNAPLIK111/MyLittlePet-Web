from pathlib import Path
import re
p = Path("ios/App/Podfile")
s = p.read_text()
s, count = re.subn(r"(?m)^\s*use_frameworks!.*$", "use_frameworks! :linkage => :static", s)
if not count:
    raise SystemExit("Expected use_frameworks! in Podfile")
s = re.sub(r"platform :ios, ['\"][^'\"]+['\"]", "platform :ios, '15.0'", s)
p.write_text(s)
