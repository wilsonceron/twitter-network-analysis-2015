# Privacy and publication

Start from a clean checkout. Enable local checks with
`git config core.hooksPath .githooks`. The hook examines the Git index,
rejects unlisted paths, links, binary NUL bytes and files over 100,000 bytes,
and flags some credential patterns, account handles and long numeric IDs.
It cannot recognize arbitrary real messages or every secret.

* Keep raw posts, account IDs, locations, profile data, API responses,
  screenshots, database exports, notebooks with outputs and logs outside Git.
* Invent new examples from scratch. Never sample, hash or paraphrase real posts.
* Keep credentials out of code, configuration, command examples and issues.
* Review every staged change with `git diff --cached`. Update the exact paths in .gitignore
  only after reviewing a new file. Check commit author metadata before pushing.
* If a credential leaks, revoke it first. Stop distribution, notify the
  maintainer privately and review all affected history before republishing.

Use the historical library only for trusted synthetic inputs. Do not expose
the demonstration as a service or feed it untrusted files.
