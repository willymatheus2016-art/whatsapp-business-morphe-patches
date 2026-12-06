"""Teste estático do APK com os seis patches nas opções padrão. Requer androguard 4.x."""
import argparse
import hashlib
import zipfile
from pathlib import Path

from androguard.core.axml import ARSCParser, AXMLPrinter
from loguru import logger

ANDROID = "{http://schemas.android.com/apk/res/android}"
ORIGINAL = "com.whatsapp.w4b"
CLONE = "com.whatsapp.w4a"


def xml(archive, path):
    return AXMLPrinter(archive.read(path)).get_xml_obj()


def expect(condition, message):
    if not condition:
        raise ValueError(message)


def verify(base, patched):
    with zipfile.ZipFile(base) as original, zipfile.ZipFile(patched) as output:
        before = xml(original, "AndroidManifest.xml")
        after = xml(output, "AndroidManifest.xml")
        expect(before.get("package") == ORIGINAL and after.get("package") == CLONE, "Identidade Android")
        expect(after.get(ANDROID + "versionCode") == before.get(ANDROID + "versionCode") == "264900103", "versionCode")
        app = after.find("application")
        expect(app.get(ANDROID + "label") == "WhatsApp Business 2", "Nome de exibição")
        launchers = app.xpath("./*/intent-filter[category[@a:name='android.intent.category.LAUNCHER']"
                              " and action[@a:name='android.intent.action.MAIN']]/..",
                              namespaces={"a": ANDROID[1:-1]})
        expect(len(launchers) == 15, "Quantidade de entradas do launcher")
        for launcher in launchers:
            expect(launcher.get(ANDROID + "label") == "WhatsApp Business 2", "Nome do launcher")
            expect(launcher.get(ANDROID + "icon") == "@7F080317", "Ícone 01 do launcher")
        providers = app.findall("provider")
        expect(len(providers) == 11 and all(p.get(ANDROID + "authorities").startswith(CLONE + ".") for p in providers),
               "Authorities próprias")
        expect([dict(n.attrib) for n in before.findall("queries/provider")] ==
               [dict(n.attrib) for n in after.findall("queries/provider")], "Consultas externas")
        permissions = after.findall("permission")
        expect(len(permissions) == 6 and all(p.get(ANDROID + "name").startswith(CLONE + ".")
               and int(p.get(ANDROID + "protectionLevel"), 0) == 2 for p in permissions), "Permissões signature")
        for path in ["res/nct.xml", "res/nc-.xml"]:
            expect(xml(output, path).get(ANDROID + "accountType") == CLONE, "Tipo de conta em " + path)
        contacts = xml(output, "res/ncw.xml")
        expect(all(CLONE in kind.get(ANDROID + "mimeType", "") for kind in contacts), "MIME de contatos")
        dex = {n for n in original.namelist() if n.startswith("classes") and n.endswith(".dex")}
        expect(len(dex) == 16 and dex == {n for n in output.namelist() if n.endswith(".dex")}, "Conjunto DEX")
        for name in dex:
            expect(hashlib.sha256(original.read(name)).digest() == hashlib.sha256(output.read(name)).digest(), name)
        expect(any(n.startswith("lib/arm64-v8a/") for n in output.namelist()), "Split ARM64")
        table = ARSCParser(output.read("resources.arsc"))
        for key, expected in [(0x7F060999, ("#FFF5F7F6", "#FF000000")),
                              (0x7F0609C7, ("#FFF5F7F6", "#FF000000")),
                              (0x7F06098B, ("#FF006B60", "#FF6AE0C8"))]:
            colors = {config.get_qualifier(): entry.key.format_value() for config, entry in table.get_res_configs(key)}
            expect((colors.get(""), colors.get("night")) == expected, hex(key))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("base", type=Path)
    parser.add_argument("patched", type=Path)
    args = parser.parse_args()
    logger.remove()
    verify(args.base, args.patched)
    print("Manifesto, DEX, bibliotecas, cores e recursos verificados.")
