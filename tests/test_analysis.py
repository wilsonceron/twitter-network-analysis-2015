import csv
from pathlib import Path
import subprocess
import tempfile
import unittest

from analysis.metrics import measure
from analysis.sentiment import train


class AnalysisTests(unittest.TestCase):
    def test_directed_distances(self):
        metrics = measure(["1;2", "1;2", "3;2"], 1)
        self.assertEqual(metrics, {1: (0, 1, 0), 2: (2, 0, 1), 3: (0, 1, None)})

    def test_sentiment(self):
        with open("examples/messages.tsv", encoding="utf-8") as data:
            predict, diversity = train(data)
        self.assertEqual(predict("Joyful music!"), "positive")
        self.assertEqual(predict("terrible festival"), "negative")
        self.assertEqual(diversity, 9 / 18)

    def test_infomap(self):
        binary = Path("build/communities").resolve()
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            subprocess.run([binary, Path("examples/network.edges").resolve()],
                           cwd=root, check=True)
            with (root / "membership.tsv").open() as data:
                groups = {int(row["label"]): row["community"]
                          for row in csv.DictReader(data, delimiter="\t")}
            self.assertEqual(set(groups), set(range(1, 11)))
            self.assertEqual(len(set(groups.values())), 2)
            self.assertNotEqual(groups[5], groups[6])
            bridge = f"Community{groups[5]} -> Community{groups[6]} [penwidth=20]"
            self.assertIn(bridge, (root / "communities.dot").read_text())
            invalid = root / "invalid.edges"
            invalid.write_text("1;2\ninvalid\n")
            self.assertNotEqual(subprocess.run([binary, invalid], cwd=root,
                                               capture_output=True).returncode, 0)
