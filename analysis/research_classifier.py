"""Python 3 port of the shared World Cup and election classification workflow."""
from collections import Counter, defaultdict
from pathlib import Path
import re
import unicodedata


def normalize(message):
    text = unicodedata.normalize("NFKD", message).encode("ascii", "ignore").decode()
    text = re.sub(r"\w+://\S+|@\w+|\bRT\b|[^0-9A-Za-z\s]", " ", text)
    return " ".join(text.lower().split())


def get_words(messages):
    words = []
    for tokens, label in messages:
        words.extend(tokens)
    return words


def extract_features(document, vocabulary):
    words = set(document)
    return {"contains(%s)" % word: word in words for word in vocabulary}


def train(rows):
    import nltk
    from nltk.corpus import stopwords

    training = [(normalize(text).split(), label) for label, text in rows]
    excluded = set(stopwords.words("portuguese")) | {"pra", "ta", "mim", "2014"}
    frequencies = nltk.FreqDist(get_words(training))
    vocabulary = [word for word in frequencies if word not in excluded]
    examples = [(extract_features(tokens, vocabulary), label)
                for tokens, label in training]
    classifier = nltk.NaiveBayesClassifier.train(examples)

    def classify(message):
        return classifier.classify(extract_features(normalize(message).split(), vocabulary))

    return classify


def daily_counts(rows, classify):
    counts = defaultdict(Counter)
    for day, message in rows:
        counts[day][classify(message)] += 1
    return dict(counts)


if __name__ == "__main__":
    with Path("examples/training.tsv").open(encoding="utf-8") as data:
        predict = train(line.rstrip().split("\t", 1) for line in data)
    with Path("examples/daily.tsv").open(encoding="utf-8") as data:
        for day, totals in daily_counts((line.rstrip().split("\t", 1) for line in data),
                                        predict).items():
            print(day, dict(totals))
