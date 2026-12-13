"""Corpus statistics from the historical frequency analysis scripts."""
from collections import Counter
from pathlib import Path
from research_classifier import normalize

if __name__ == "__main__":
    lines = Path("examples/training.tsv").read_text(encoding="utf-8").splitlines()
    words = [word for row in lines for word in normalize(row.split("\t", 1)[1]).split()]
    counts = Counter(words)
    print("Messages", len(lines))
    print("Words", len(words))
    print("Distinct words", len(counts))
    print("Lexical diversity", len(counts) / len(words))
    print("Mean words per message", len(words) / len(lines))
    print("Most frequent words", counts.most_common(15))
