CXXFLAGS ?= -O2 -Wall -Wextra -std=c++11
.PHONY: test demo
build/communities: analysis/communities.cpp
	test -f "$(IGRAPH_DIR)/src/.libs/libigraph.a" || (echo "Set IGRAPH_DIR as described in README.md"; exit 1)
	mkdir -p build
	$(CXX) $(CXXFLAGS) -I"$(IGRAPH_DIR)/include" $< "$(IGRAPH_DIR)/src/.libs/libigraph.a" -o $@

test: build/communities
	python3 -m unittest discover -s tests -v

demo: build/communities
	cd build && ./communities ../examples/network.edges
	python3 analysis/metrics.py examples/network.edges 1 > build/metrics.tsv
	python3 analysis/sentiment.py examples/messages.tsv "bright festival"

.PHONY: java-test java-build
java-test:
	bash tools/java.sh test
java-build:
	bash tools/java.sh build

.PHONY: database-sql
database-sql:
	mkdir -p build
	cd twitter-application/database && { echo 'BEGIN;'; cat schema.sql; echo 'SET LOCAL search_path TO twitter;'; cat distance.sql functions.sql; echo 'COMMIT;'; } > ../../build/twitter.sql
