import unittest
from analysis.research_classifier import daily_counts, extract_features, normalize, get_words


class ResearchTests(unittest.TestCase):
    def test_normalization(self):
        self.assertEqual(normalize("RT Música! https://example.invalid"), "musica")

    def test_presence(self):
        tokens = get_words([(["blue", "blue"], "positive")])
        self.assertEqual(extract_features(tokens, ["blue", "green"]),
                         {"contains(blue)": True, "contains(green)": False})

    def test_daily_counts(self):
        rows = [("day1", "a"), ("day1", "a"), ("day2", "b")]
        self.assertEqual(daily_counts(rows, str.upper), {"day1": {"A": 2}, "day2": {"B": 1}})
