"""Offline Bernoulli naive Bayes with binary word-presence features."""
from collections import Counter, defaultdict
from math import log
from pathlib import Path
import re
import sys


def tokens(message):
    return re.findall(r"[^\W\d_]+", message.casefold())


def train(lines):
    documents = Counter()
    presence = defaultdict(Counter)
    words = Counter()
    for line in lines:
        label, message = line.strip().split("\t", 1)
        terms = tokens(message)
        words.update(terms)
        documents[label] += 1
        presence[label].update(set(terms))
    if len(documents) < 2 or not words:
        raise ValueError("Training needs words and at least two classes")

    def predict(message):
        features = set(tokens(message))

        def score(label):
            count = documents[label]
            result = log(count / sum(documents.values()))
            for word in sorted(words):
                probability = (presence[label][word] + 1) / (count + 2)
                result += log(probability if word in features else 1 - probability)
            return result

        return max(sorted(documents), key=score)

    return predict, len(words) / sum(words.values())


if __name__ == "__main__":
    with Path(sys.argv[1]).open(encoding="utf-8") as training:
        classify, diversity = train(training)
    print(f"Lexical diversity: {diversity:.3f}")
    print(f"Predicted label: {classify(sys.argv[2])}")
