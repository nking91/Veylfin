"""Check the project before compiling and distributing it."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

app = Path("app/src/main")
gradle = Path("app/build.gradle").read_text()
build = Path("build-local.sh").read_text()
for field in ("versionCode", "versionName"):
    value = re.search(rf"{field} '?([\w.-]+)", gradle)[1]
    if f'{field}="{value}"' not in build:
        raise SystemExit(f"Build metadata mismatch for {field}")
source = (app / "java/local/privacy/control/MainActivity.java").read_text()
if "Veylfin · " + value not in source:
    raise SystemExit("Check Settings version")
def strings(folder):
    return {entry.get("name") for entry in ET.parse(app / "res" / folder / "strings.xml").getroot()}
for language in ["values-en", "values-ru"]:
    missing = strings("values") ^ strings(language)
    if missing:
        raise SystemExit(f"Resource mismatch in {language}: {sorted(missing)}")
manifest = ET.parse(app / "AndroidManifest.xml").getroot()
attr = "{http://schemas.android.com/apk/res/android}"
if any(p.get(attr+"name") == "android.permission.INTERNET" for p in manifest.findall("uses-permission")):
    raise SystemExit("Review INTERNET permission and privacy disclosures")
if manifest.find("application").get(attr+"allowBackup") != "false":
    raise SystemExit("Review backup handling")
print("Version, language resources and manifest checks passed")

import json
from urllib.parse import unquote
config = json.loads(Path("Veylfin-Obtainium.json").read_text())[0]
links = {e.attrib["name"]: e.text for e in ET.parse(app/"res/values/links.xml").getroot()}
uri = links["obtainium_config"]
if not uri.startswith("obtainium://app/") or json.loads(unquote(uri.split("app/",1)[1])) != config:
    raise SystemExit("Obtainium link and configuration differ")
if config["url"] != links["repository_url"] or not json.loads(config["additionalSettings"])["includePrereleases"]:
    raise SystemExit("Check Obtainium repository and prerelease settings")
if 'applicationId "' + config["id"] + '"' not in gradle.replace(chr(39),chr(34)):
    raise SystemExit("Check Obtainium package ID")
for name in ["README.md","README.ru.md","RELEASE.md"]:
    if links["obtainium_link"] not in Path(name).read_text():
        raise SystemExit(f"Obtainium redirect mismatch in {name}")
