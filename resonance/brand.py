"""Apply the phone brand to localized copy, preserving resource IDs and partner names."""
import re
from pathlib import Path
from xml.etree import ElementTree

BRAND = "Resonance Prism"
PARTNERS = {"tester_code_message", "lastfm_waiting_for_approval",
            "listen_together_official_server_dialog_message"}
OLD = re.compile("bitchord|بیت‌کورد", re.I)
STRING = re.compile(r'(<string\s+name="([^"]+)"[^>]*>)(.*?)(</string>)', re.S)


def brand(match):
    opening, key, value, closing = match.groups()
    if key in PARTNERS or key.startswith(("connect_", "wear_os_")):
        return match.group()
    if key == "app_name":
        value = BRAND
    elif key == "onboarding_title":
        value = re.sub("Resonance(?! Prism)", BRAND, value)
    # Leave URLs, tags and attributes untouched.
    value = "".join(part if i % 2 else OLD.sub(BRAND, part)
                    for i, part in enumerate(re.split(r'(<[^>]*>|https?://[^\s<]+)', value)))
    if key in ("onboarding_title", "app_name") and BRAND not in value:
        raise ValueError(value)
    return opening + value + closing


for directory in ("app/src/main/res", "sharedUi/src/commonMain/composeResources"):
    files = list(Path(directory).glob("values*/strings.xml"))
    if not files:
        raise FileNotFoundError(directory)
    for path in files:
        original = path.read_text()
        result = STRING.sub(brand, original)
        ElementTree.fromstring(result)
        if original != result:
            path.write_text(result)
