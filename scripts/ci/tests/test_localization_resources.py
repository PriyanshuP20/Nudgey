import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
STRINGS = sorted(
    (ROOT / "core/localization/src/commonMain/composeResources").glob("values*/strings.xml")
)


class LocalizationResourceTest(unittest.TestCase):
    def test_compose_resources_do_not_use_backslash_escaped_apostrophes(self):
        # Compose resources renders \' literally in this project; use U+2019.
        for path in STRINGS:
            with self.subTest(path=path.name):
                self.assertNotIn("\\'", path.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main()
