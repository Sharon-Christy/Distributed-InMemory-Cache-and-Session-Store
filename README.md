# Distributed In-Memory Cache & Session Store

<p align="center">
  <strong>A Java-based concurrent caching and session management system</strong>
  <br/>
  Designed to explore high-performance data structures, thread safety, persistence, and cache management.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-22-orange?logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Maven-Build%20Tool-C71A36?logo=apachemaven&logoColor=white" />
  <img src="https://img.shields.io/badge/SQLite-Database-003B57?logo=sqlite&logoColor=white" />
  <img src="https://img.shields.io/badge/Frontend-HTML%20%7C%20CSS%20%7C%20JS-E34F26?logo=html5&logoColor=white" />
  <img src="https://img.shields.io/badge/Status-Completed-success" />
</p>

---

## 1. Project Overview

Modern web applications need fast and reliable ways to store, retrieve, and manage data when multiple users access the system simultaneously.

This project implements a **Distributed In-Memory Cache and Session Store** using Java. It explores concurrent data structures, synchronization techniques, dynamic hash table resizing, database persistence, and session management.

The application includes an interactive web dashboard through which users can perform cache operations, manage sessions, and run tests.

**Note:** Distributed nodes and replication are demonstrated through an in-process simulation. A real multi-machine network deployment is not part of this project.

## 2. Key Features

| Feature | Description |
|---|---|
| Concurrent Caching | Fast key-value storage and retrieval |
| Lock-Free Hash Set | CAS-based operations using atomic references |
| Concurrent Chained Hash Set | Separate chaining with bucket-level locks |
| Resizable Concurrent Hash Set | Dynamic capacity expansion |
| Database Persistence | Permanent storage using SQLite |
| Snapshot Management | Create and restore database snapshots |
| Session Management | Create, validate, expire, and delete sessions |
| Distributed Simulation | Demonstrate nodes, replication, and simplified failure handling |
| Web Dashboard | Interactive interface for cache and session operations |
| Performance Testing | Compare concurrent data structure implementations |

## 3. System Architecture

The application follows a layered architecture:

```mermaid
flowchart TD
    A["Web Dashboard<br/>HTML, CSS, JavaScript"] --> B["Java HTTP Server"]
    B --> C["Unified Cache Manager"]
    C --> D["Concurrent Hash Set Index"]
    C --> E["Persistent Cache"]
    E --> F["ConcurrentHashMap"]
    E --> G["SQLite Database"]
    G --> H["Snapshot Manager"]
    B --> I["Session Manager"]
    I --> J["Session Validation and Expiry"]
    C --> K["Simulated Distributed Cache Nodes"]
```

### Main Components

- **Presentation Layer:** Provides the web dashboard.
- **HTTP Layer:** Handles browser requests through Java's HTTP server.
- **Cache Layer:** Coordinates cache operations and hash set indexing.
- **Concurrency Layer:** Implements concurrent hash set operations.
- **Persistence Layer:** Stores cache records in SQLite.
- **Session Layer:** Handles session creation, validation, expiry, and logout.
- **Distributed Simulation Layer:** Demonstrates simplified node and replication behaviour.

## 4. Concurrent Data Structures

One of the main objectives is to implement and understand different approaches to concurrent hash set operations.

| Implementation | Technique | Main Purpose |
|---|---|---|
| LockFreeHashSet | AtomicReferenceArray and CAS | CAS-based insertion and removal |
| ConcurrentChainedHashSet | Separate chaining and ReentrantLock | Fine-grained bucket synchronization |
| ResizableConcurrentHashSet | Bucket locks and ReentrantReadWriteLock | Concurrent operations with dynamic resizing |
| ConcurrentHashMap | Java concurrency utilities | Thread-safe key-value storage |

### Concepts Explored

- Compare-and-Swap (CAS)
- Non-blocking synchronization
- Fine-grained locking
- Separate chaining
- Amortized resizing
- Thread safety
- Concurrent access

## 5. Database Persistence

SQLite is used to provide permanent storage for cache records.

The persistence layer supports:

- Saving key-value records.
- Retrieving stored values.
- Deleting records.
- Creating database snapshots.
- Restoring saved snapshots.

The application uses Java JDBC to communicate with SQLite.

## 6. Session Management

The session management module uses Java's ConcurrentHashMap to manage user sessions.

It supports:

- Session creation.
- Session ID generation.
- Session validation.
- Session expiry using a configurable time-to-live (TTL).
- User logout and session deletion.

## 7. Technology Stack

| Technology | Usage |
|---|---|
| Java 22 | Backend development |
| Maven | Build and dependency management |
| SQLite | Database persistence |
| JDBC | Database connectivity |
| HTML | Dashboard structure |
| CSS | Dashboard styling |
| JavaScript | Dashboard interactions |
| Git | Version control |
| GitHub | Source code hosting |

## 8. Project Structure

```text
DistributedCacheProject/
│
├── pom.xml
├── README.md
├── .gitignore
├── dashboard.html
│
└── src/
    └── main/
        └── java/
            └── com/
                └── sharon/
                    └── distributedcache/
                        ├── DashboardServer.java
                        ├── UnifiedCacheManager.java
                        ├── LockFreeHashSet.java
                        ├── ConcurrentChainedHashSet.java
                        ├── ResizableConcurrentHashSet.java
                        ├── PersistentCache.java
                        ├── CachePersistence.java
                        ├── CacheDatabase.java
                        ├── CacheSnapshotManager.java
                        ├── Session.java
                        ├── SessionManager.java
                        ├── DistributedCacheManager.java
                        └── ... additional classes and demos
```

## 9. Getting Started

### Prerequisites

Make sure the following are installed:

- Java JDK 22 or a compatible JDK
- Apache Maven
- Git

### Step 1: Clone the Repository

```bash
git clone https://github.com/Sharon-Christy/Distributed-InMemory-Cache-and-Session-Store.git
```

### Step 2: Navigate to the Project

```bash
cd Distributed-InMemory-Cache-and-Session-Store
```

### Step 3: Compile the Project

```bash
mvn clean compile
```

### Step 4: Start the Dashboard Server

```bash
mvn exec:java "-Dexec.mainClass=com.sharon.distributedcache.DashboardServer"
```

### Step 5: Open the Dashboard

Open your browser and visit:

**http://localhost:8080**

Keep the Java server running while using the dashboard.

## 10. Dashboard Operations

The interactive dashboard provides the following operations:

- Store cache records.
- Retrieve records using keys.
- Delete cache records.
- Create user sessions.
- Validate sessions.
- Log out users.
- Run concurrency tests.
- Execute performance benchmarks.
- Test database persistence.

## 11. Testing and Evaluation

The project includes separate demonstration and test classes for:

- Concurrent hash set operations.
- Lock-free CAS-based operations.
- Dynamic hash set resizing.
- Concurrent insertion and retrieval.
- Cache persistence.
- Snapshot creation and restoration.
- Session validation and expiry.
- Performance comparison.

Performance results depend on the system, JVM, workload, and execution environment. The included benchmark is an educational comparison, not a production-grade benchmark.

## 12. Learning Outcomes

Through this project, the following concepts were explored:

1. Design and implementation of concurrent data structures.
2. Synchronization and thread safety in Java.
3. CAS-based operations and non-blocking techniques.
4. Amortized analysis of dynamic resizing.
5. Database integration using JDBC.
6. Cache persistence and snapshot management.
7. Session management and TTL.
8. Web application development and API integration.
9. Performance testing of concurrent implementations.

---

## 13. Future Enhancements

- Deploy cache nodes across multiple machines.
- Introduce network-based communication between nodes.
- Implement advanced cache eviction strategies.
- Improve concurrency benchmarking with dedicated benchmarking tools.
- Add authentication and role-based dashboard access.

---

## Project Information

| Detail | Information |
|---|---|
| Project | Distributed In-Memory Cache & Session Store |
| Category | Concurrent Data Structures and Algorithms |
| Backend | Java |
| Database | SQLite |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven |
| Version Control | Git and GitHub |

<p align="center">
  <strong>Built to explore concurrency, algorithms, caching, and Java application development.</strong>
</p>
