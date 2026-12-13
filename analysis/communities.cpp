// Directed Infomap analysis for the historical igraph 0.6.4 API.
#include <igraph.h>
#include <algorithm>
#include <fstream>
#include <iostream>
#include <map>
#include <set>
#include <sstream>
#include <vector>

using Edge = std::pair<int, int>;

int main(int argc, char **argv) {
    if (argc != 2) {
        std::cerr << "Usage: communities EDGE_FILE\n";
        return 1;
    }
    std::ifstream input(argv[1]);
    std::map<long long, int> index;
    std::vector<long long> labels;
    std::set<Edge> links;
    auto vertex = [&](long long label) {
        if (!index.count(label)) {
            index[label] = labels.size();
            labels.push_back(label);
        }
        return index.at(label);
    };
    std::string line;
    while (std::getline(input, line)) {
        std::istringstream row(line);
        long long source, target;
        char separator, extra;
        if (!(row >> source >> separator >> target) || separator != ';' ||
            row >> extra || source == target || source < 0 || target < 0) {
            std::cerr << "Expected two distinct nonnegative integers per line\n";
            return 1;
        }
        int from = vertex(source);
        links.emplace(from, vertex(target));
    }
    if (!input.eof() || links.empty()) {
        std::cerr << "Empty or unreadable edge file\n";
        return 1;
    }

    igraph_rng_seed(igraph_rng_default(), 2015);
    igraph_vector_t edges, membership;
    igraph_vector_init(&edges, 0);
    for (auto link : links) {
        igraph_vector_push_back(&edges, link.first);
        igraph_vector_push_back(&edges, link.second);
    }
    igraph_t graph;
    igraph_create(&graph, &edges, labels.size(), IGRAPH_DIRECTED);
    igraph_vector_init(&membership, 0);
    igraph_real_t code_length;
    igraph_community_infomap(&graph, nullptr, nullptr, 3, &membership, &code_length);
    auto group = [&](int node) { return int(VECTOR(membership)[node]); };

    std::ofstream network("network.dot"), groups("communities.dot"), table("membership.tsv");
    table << "vertex\tlabel\tcommunity\n";
    network << "digraph Network {\n";
    groups << "digraph Communities {\n";
    std::map<int, int> sizes;
    std::map<Edge, int> flows;
    int largest = 0, strongest = 0;
    for (size_t node = 0; node < labels.size(); ++node) {
        table << node << '\t' << labels[node] << '\t' << group(node) << '\n';
        largest = std::max(largest, ++sizes[group(node)]);
    }
    // Count each directed bridge once and exclude within-community links.
    for (auto link : links) {
        network << labels[link.first] << " -> " << labels[link.second] << ";\n";
        int from = group(link.first), to = group(link.second);
        if (from != to)
            strongest = std::max(strongest, ++flows[{from, to}]);
    }
    for (auto item : sizes)
        groups << "Community" << item.first << " [fontsize="
               << std::max(1.0, 32.0 * item.second / largest) << "];\n";
    for (auto item : flows)
        groups << "Community" << item.first.first << " -> Community" << item.first.second
               << " [penwidth=" << 20.0 * item.second / strongest << "];\n";
    network << "}\n";
    groups << "}\n";
    network.close();
    groups.close();
    table.close();
    igraph_vector_destroy(&membership);
    igraph_vector_destroy(&edges);
    igraph_destroy(&graph);
    if (!network || !groups || !table) return 1;
    std::cout << labels.size() << " vertices, " << links.size() << " links, "
              << sizes.size() << " communities\n";
}
