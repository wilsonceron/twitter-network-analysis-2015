# Twitter application

The Java sources retain independent projects, including repeated class names.
Compile each source root separately. This edition translates identifiers and
messages, replaces embedded settings and removes old debug comments, private
seeds, raw responses and configuration files. It preserves legacy control flow,
SQL statements and API field names. Do not run these collectors on live data.
They use historical HTTP endpoints, diagnostic logging and database writes.

| Project | Main source | Role |
| --- | --- | --- |
| Stream API | [Stream.java](java/stream/src/Stream.java) | Decode users, posts, places, mentions and hashtags |
| File stream | [TwitterConsumer.java](java/file-stream/src/TwitterConsumer.java) | Rotate captured stream files |
| New search | [App.java](java/new-search/src/App.java) | Create a search |
| News search | [App.java](java/news-search/src/App.java) | Alternate search database |
| Follower profiles | [User.java](java/follower-profiles/src/User.java) | Retrieve inbound profiles |
| Friend profiles | [User.java](java/friend-profiles/src/User.java) | Retrieve outbound profiles |
| Follower links | [App.java](java/follower-relationships/src/App.java) | Process incoming links |
| Friend links | [App.java](java/friend-relationships/src/App.java) | Process outgoing links |
| Follower list | [ThreadManager.java](java/follower-list/src/ThreadManager.java) | Batch follower links from a seed list |
| Friend list | [ThreadManager.java](java/friend-list/src/ThreadManager.java) | Batch friend links from a seed list |
| Network crawler | [App.java](java/network-crawler/src/App.java) | Traverse profiles and update distances |
| Distance | [App.java](java/distance/src/App.java) | Compute great-circle distance in meters |

## Compile all modules

From the repository root on Linux, set JAVA_LIBS to a directory with the
following local JARs. The build script searches its subdirectories.

* Apache HttpClient 4.2.2, HttpCore 4.2.2, Commons Logging 1.1.1 and Codec 1.6
* Signpost Core and CommonsHttp4 1.2.1.2
* JSON.simple 1.1.1 and PostgreSQL JDBC 9.1-903 (JDBC4)

```sh
JAVA_LIBS=/absolute/path/to/libraries make java-build
```

Compilation does not use credentials. Environment variable names in the
archival sources document the database and API inputs. The relationship
clients now accept one credential set. The two search projects use the same
JDBC_URL variable in separate processes. No live API support is implied.

## Database and maps

[Database setup and model audit](database/README.md) covers the full
nine-table PostgreSQL schema, research functions, optional collector changes
and a synthetic rollback demo.

[Geocoder](web/Geocoder.php) retains the map response parser with a strict
status check. The [offline viewer](web/index.php) uses synthetic coordinates
and an SVG grid in place of live geocoding and profile markers.
Run `php twitter-application/web/index.php > build/map.html` after creating
build/. Open the result locally.
