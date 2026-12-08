"""Confere o artefato Android e as opções expostas no catálogo gerado pelo Morphe."""
import json
import unittest
import zipfile
from pathlib import Path


class BundleTest(unittest.TestCase):
    def test_android_bundle(self):
        version = json.loads(Path("patches-list.json").read_text())["version"]
        path = Path("patches/build/libs") / f"patches-{version}.mpp"
        with zipfile.ZipFile(path) as archive:
            self.assertIsNone(archive.testzip())
            self.assertTrue(archive.read("classes.dex").startswith(b"dex\n"))
            self.assertIn("dev/alphapatches/business/BusinessPatchesKt.class", archive.namelist())
            self.assertFalse(any(n.endswith((".apk", ".jks", ".keystore")) for n in archive.namelist()))

    def test_catalog(self):
        patches = json.loads(Path("patches-list.json").read_text())["patches"]
        self.assertEqual({p["name"] for p in patches}, {"Custom app name", "Independent installation", "Custom app icon", "Fundo claro", "Fundo escuro e AMOLED", "Cor de destaque", "Custom theme presets"})
        for item in patches:
            metadata = json.dumps(item, ensure_ascii=False)
            self.assertIn("com.whatsapp.w4b", metadata)
            self.assertIn("2.26.49.1", metadata)


if __name__ == "__main__":
    unittest.main()
