"""Offline structural checks. PostgreSQL-specific checks live in demo.sql."""
from pathlib import Path
import re
import sqlite3
import unittest


ROOT = Path(__file__).resolve().parents[1] / "twitter-application"
DB = ROOT / "database"


class ModelTests(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.addCleanup(self.db.close)
        self.db.execute("PRAGMA foreign_keys = ON")
        source = (DB / "schema.sql").read_text()
        self.assertEqual(source.count("CREATE SEQUENCE"), 7)
        self.assertEqual(source.count("OWNED BY"), 7)
        self.assertEqual(source.count("DEFAULT nextval("), 7)
        self.assertEqual(source.count(" real"), 3)
        self.assertEqual(source.count("FOREIGN KEY"), 8)
        self.assertEqual(source.count("PRIMARY KEY"), 9)
        # SQLite substitutes local counters for PostgreSQL sequences.
        counters = {}
        def nextval(sequence):
            counters[sequence] = counters.get(sequence, 0) + 1
            return counters[sequence]
        self.db.create_function("nextval", 1, nextval)
        sql = re.sub(r"(?m)^(?:CREATE SCHEMA|CREATE SEQUENCE|ALTER SEQUENCE|COMMENT ON).*", "", source)
        sql = sql.replace("twitter.", "")
        sql = re.sub(r"DEFAULT (nextval\('\w+'\))", r"DEFAULT (\1)", sql)
        self.db.executescript(sql)
        self.db.executescript((DB / "sample.sql").read_text().replace("twitter.", ""))
        self.columns = {
            name: {row[1] for row in self.db.execute(f"PRAGMA table_info({name})")}
            for name, in self.db.execute("SELECT name FROM sqlite_master WHERE type='table'")
        }

    def test_model(self):
        self.assertEqual(len(self.columns), 9)
        self.assertEqual(sum(map(len, self.columns.values())), 80)
        self.assertEqual(self.db.execute("PRAGMA foreign_key_check").fetchall(), [])
        for table in self.columns:
            self.assertTrue(self.db.execute(f"SELECT 1 FROM {table}").fetchone())
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO tweetshashtags VALUES (10, 99)")
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO friends VALUES (2, 1, 99, 2)")
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO tweetshashtags VALUES (10, 1)")

    def test_collector_columns(self):
        statement = re.compile(r"(?:insert into|copy) (?:twitter\.)?(\w+)\s*\(([^)]+)\)", re.I)
        checked = set()
        for path in (ROOT / "java").rglob("*.java"):
            code = re.sub(r'"\s*\+\s*"', "", path.read_text())
            for table, fields in statement.findall(code.lower()):
                checked.add(table)
                columns = {name.strip() for name in fields.split(",")}
                self.assertFalse(columns - self.columns[table], (path, columns - self.columns[table]))
        self.assertEqual(checked, set(self.columns))

    def test_notebook_rankings(self):
        # Execute the two PostgreSQL window queries with SQLite date expressions.
        notebook = (DB / "queries.sql").read_text()
        queries = re.sub(r"(?m)^--.*", "", notebook).split(";")
        queries = [q.strip() for q in queries if q.strip()]
        self.assertEqual(len(queries), 59)
        self.assertTrue(all(q.startswith("SELECT ") for q in queries))
        reports = []
        for query in queries:
            if "row_number() OVER" not in query:
                continue
            query = query.replace("twitter.", "").replace("timestamp '", "'")
            query = query.replace("date_trunc('month', t.created_at)", "substr(t.created_at, 1, 7)")
            query = query.replace("t.created_at::date", "date(t.created_at)")
            for field, mask in [("dow", "%w"), ("hour", "%H")]:
                query = query.replace(f"extract({field} FROM t.created_at)",
                                      f"CAST(strftime('{mask}', t.created_at) AS integer)")
            reports.append(self.db.execute(query).fetchall())
        self.assertEqual(reports[0], [
            ("2013-12", "2013-12-14", 6, "lights", 1, 1),
            ("2013-12", "2013-12-14", 6, "music", 1, 2),
            ("2013-12", "2013-12-15", 0, "music", 1, 3),
        ])
        self.assertEqual(reports[1], [
            ("2013-12", "music", 2, 1), ("2013-12", "lights", 1, 2),
            ("2014-06", "example", 1, 1), ("2014-12", "lights", 1, 1),
        ])
