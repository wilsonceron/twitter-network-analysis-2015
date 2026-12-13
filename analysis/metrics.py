"""Measure a simple directed network and distances from a seed vertex."""
from collections import Counter, defaultdict, deque
from pathlib import Path
import sys


def measure(lines, seed):
    outgoing = defaultdict(set)
    incoming = Counter()
    vertices = set()
    for line in lines:
        source, target = map(int, line.split(";"))
        if min(source, target) < 0 or source == target:
            raise ValueError("Invalid directed edge")
        vertices.update((source, target))
        if target not in outgoing[source]:
            outgoing[source].add(target)
            incoming[target] += 1
    if seed not in vertices:
        raise ValueError("Seed vertex missing from network")
    distances = {seed: 0}
    queue = deque([seed])
    while queue:
        source = queue.popleft()
        for target in outgoing[source]:
            if target not in distances:
                distances[target] = distances[source] + 1
                queue.append(target)
    return {v: (incoming[v], len(outgoing[v]), distances.get(v))
            for v in sorted(vertices)}


if __name__ == "__main__":
    with Path(sys.argv[1]).open(encoding="utf-8") as edges:
        metrics = measure(edges, int(sys.argv[2]))
    print("vertex", "in_degree", "out_degree", "distance", sep="\t")
    for vertex, values in metrics.items():
        print(vertex, *values, sep="\t")
