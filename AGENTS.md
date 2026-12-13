# Research repository guidelines

Keep identifiers, comments, filenames and documentation in English.
Preserve the separate Java source roots and historical database column names.
Use only invented, small fixtures. Never use a parent directory as a data source.
Read SECURITY.md before staging. Keep generated artifacts in build/.
Use make java-test for offline Java checks. With external dependencies,
run make java-build, make test and make demo as described in README.md.
Do not run collectors or contact external services as part of a test.
