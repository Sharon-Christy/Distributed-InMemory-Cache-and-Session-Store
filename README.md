\# Distributed In-Memory Cache and Session Store



A Java-based cache and session management system designed to provide fast data access, concurrent operations, database persistence, and an interactive web dashboard.



\## Project Overview



High-traffic applications need to store and retrieve data quickly, even when multiple users access the system at the same time.



This project demonstrates a concurrent in-memory cache and session store using different hash set implementations, thread-safe data structures, SQLite persistence, and session management.



The distributed nodes are simulated within a single Java application. This project does not require a real network cluster.



\## Features



\- \*\*Concurrent Data Storage:\*\* Store and retrieve key-value records.

\- \*\*Lock-Free Hash Set:\*\* Uses atomic operations and Compare-and-Swap (CAS).

\- \*\*Concurrent Chained Hash Set:\*\* Uses separate chaining and per-bucket locks.

\- \*\*Resizable Concurrent Hash Set:\*\* Supports dynamic resizing as the number of elements increases.

\- \*\*Database Persistence:\*\* Uses SQLite to store cache records permanently.

\- \*\*Snapshot Management:\*\* Supports creating and restoring database snapshots.

\- \*\*Session Management:\*\* Create, validate, expire, and delete user sessions.

\- \*\*Simulated Distributed Cache:\*\* Demonstrates nodes, replication, and simplified failure handling.

\- \*\*Web Dashboard:\*\* Provides an interface to manage cache records and sessions.

\- \*\*Testing:\*\* Includes concurrency, performance, and persistence demonstrations.



\## Technologies Used



\- Java

\- Maven

\- SQLite

\- JDBC

\- HTML

\- CSS

\- JavaScript

\- Git and GitHub



\## Data Structures and Concepts



| Component | Purpose |

|---|---|

| LockFreeHashSet | CAS-based concurrent set operations |

| ConcurrentChainedHashSet | Separate chaining with bucket-level locks |

| ResizableConcurrentHashSet | Concurrent set with dynamic resizing |

| ConcurrentHashMap | Thread-safe key-value storage |

| SessionManager | User session management |

| SQLite | Persistent database storage |



\## System Architecture



```text

&#x20;         Web Dashboard

&#x20;       (HTML, CSS, JS)

&#x20;               |

&#x20;               v

&#x20;         Java HTTP Server

&#x20;               |

&#x20;               v

&#x20;      Unified Cache Manager

&#x20;               |

&#x20;       +-------+-------+

&#x20;       |               |

&#x20;       v               v

&#x20;  Hash Set Index   Persistent Cache

&#x20;       |               |

&#x20;       |               v

&#x20;       |             SQLite

&#x20;       |

&#x20;       v

&#x20; Concurrent Operations



&#x20;      Session Manager

&#x20;             |

&#x20;             v

&#x20;      Session Validation

```



\## How to Run the Project



\### Prerequisites



\- Java JDK

\- Maven

\- Git



\### 1. Clone the repository



```bash

git clone https://github.com/Sharon-Christy/Distributed-InMemory-Cache-and-Session-Store.git

```



\### 2. Open the project folder



```bash

cd Distributed-InMemory-Cache-and-Session-Store

```



\### 3. Compile the project



```bash

mvn clean compile

```



\### 4. Start the dashboard server



```bash

mvn exec:java "-Dexec.mainClass=com.sharon.distributedcache.DashboardServer"

```



\### 5. Open the dashboard



Open your browser and visit:



http://localhost:8080



Keep the Java server running while using the dashboard.



\## Dashboard Operations



The web dashboard allows users to:



\- Store cache records.

\- Retrieve records using their keys.

\- Delete cache records.

\- Create and validate sessions.

\- Log out sessions.

\- Run concurrency tests.

\- Run performance benchmarks.

\- Test database persistence.



\## Project Structure



```text

DistributedCacheProject/

|

|-- pom.xml

|-- dashboard.html

|-- .gitignore

|-- README.md

|

|-- src/

&#x20;   |-- main/

&#x20;       |-- java/

&#x20;           |-- com/

&#x20;               |-- sharon/

&#x20;                   |-- distributedcache/

&#x20;                       |-- DashboardServer.java

&#x20;                       |-- UnifiedCacheManager.java

&#x20;                       |-- LockFreeHashSet.java

&#x20;                       |-- ConcurrentChainedHashSet.java

&#x20;                       |-- ResizableConcurrentHashSet.java

&#x20;                       |-- PersistentCache.java

&#x20;                       |-- CachePersistence.java

&#x20;                       |-- SessionManager.java

&#x20;                       |-- CacheSnapshotManager.java

&#x20;                       |-- DistributedCacheManager.java

&#x20;                       |-- ...other demo and test classes

```



\## Learning Outcomes



\- Understanding concurrent data structures.

\- Implementing CAS-based operations.

\- Understanding synchronization and thread safety.

\- Learning dynamic hash table resizing.

\- Integrating Java applications with SQLite.

\- Implementing session management.

\- Building a simple web dashboard.

\- Testing concurrent operations and performance.



\## Project Information



\*\*Project Title:\*\* Distributed In-Memory Cache and Session Store



\*\*Language:\*\* Java



\*\*Database:\*\* SQLite



\*\*Interface:\*\* HTML, CSS, JavaScript



\*\*Build Tool:\*\* Maven



\*\*Repository:\*\* \[GitHub](https://github.com/Sharon-Christy/Distributed-InMemory-Cache-and-Session-Store)



\---



This project was developed as an academic mini-project to explore concurrent data structures, algorithms, caching, and session management.

