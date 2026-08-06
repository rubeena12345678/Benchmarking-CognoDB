# CognoDB Benchmarking

## Overview

This project benchmarks the performance of multiple graph database management systems using a common Java-based benchmarking framework. Each database is evaluated using the same Facebook social network dataset and identical benchmark workloads to provide a fair comparison.

The evaluated databases are:

- Neo4j
- Memgraph
- Kùzu
- FalkorDB
- CognoDB

The benchmark measures database performance across data loading, graph traversal, lookup operations, aggregation queries, and mixed workloads.

---

## Objectives

- Compare the performance of popular graph databases.
- Execute identical workloads on every database.
- Measure execution time for common graph operations.
- Analyze strengths and weaknesses of each database.

---

## Technologies Used

- Java 21
- Maven
- Neo4j Java Driver
- Kùzu Java SDK
- FalkorDB Java Client
- Memgraph (Bolt Protocol)
- Apache Commons CSV
- Docker (FalkorDB)
- Git & GitHub

---

## Project Structure

```
graph-benchmark/
│
├── datasets/
│   └── facebook/
│       └── facebook_combined.txt
│
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── wexa/
│
├── pom.xml
├── .env
├── .gitignore
└── README.md
```

---

## Dataset

The benchmark uses the SNAP Facebook Combined dataset.

Dataset Statistics:

| Property | Value |
|----------|------:|
| Nodes | 4039 |
| Relationships | 88234 |

Source:

https://snap.stanford.edu/data/facebook_combined.txt.gz

---

## Benchmark Categories

The following workloads are executed on every database.

### 1. Dataset Import

Measures the total time required to create the graph and import the complete dataset.

---

### 2. Traversal Benchmark

Measures graph traversal performance.

Queries:

- One-hop traversal
- Two-hop traversal
- Three-hop traversal

---

### 3. Lookup Benchmark

Measures indexed lookup performance.

Queries:

- Point Lookup
- Indexed Lookup

---

### 4. Aggregation Benchmark

Measures analytical query performance using aggregation operations.

Example:

- Counting relationships
- Degree aggregation

---

### 5. Mixed Workload Benchmark

Measures performance under a combination of:

- Traversal
- Lookup
- Aggregation

executed concurrently.

---

## Running the Project

### Prerequisites

Install:

- Java 21
- Maven
- Docker (for FalkorDB)
- Neo4j
- Memgraph
- Kùzu

---

### Clone Repository

```bash
git clone https://github.com/rubeena12345678/CognoDB-Benchmarking.git
cd CognoDB-Benchmarking
```

---

### Configure Environment

Update the `.env` file.

Example:

```properties
ACTIVE_DATABASE=NEO4J

NEO4J_URI=bolt://localhost:7687
NEO4J_USERNAME=neo4j
NEO4J_PASSWORD=password
```

To benchmark another database, change only:

```properties
ACTIVE_DATABASE=MEMGRAPH
```

or

```properties
ACTIVE_DATABASE=KUZU
```

or

```properties
ACTIVE_DATABASE=FALKORDB
```

or

```properties
ACTIVE_DATABASE=COGNODB
```

---

### Compile

```bash
mvn clean compile
```

---

### Run

```bash
mvn exec:java
```

or execute the `Main` class directly from IntelliJ IDEA.

---

## Benchmark Results

| Database | Load Time (s) | 1-Hop (ms) | 2-Hop (ms) | 3-Hop (ms) | Point Lookup (ms) | Indexed Lookup (ms) | Aggregation (ms) | Mixed Workload (ms) |
|----------|--------------:|-----------:|-----------:|-----------:|------------------:|--------------------:|-----------------:|--------------------:|
| CognoDB | 190.01 | 493.60 | 440.03 | 511.46 | 385.02 | 422.53 | 720.36 | 1098.91 |
| Kùzu | 0.15 | 1.30 | 2.99 | 5.50 | 0.16 | 0.15 | 9.74 | 27.21 |
| FalkorDB | 151.39 | 0.55 | 0.53 | 0.60 | 0.46 | 0.62 | 18.15 | 6.99 |
| Neo4j | 20.82 | 97.51 | 95.35 | 95.46 | 95.76 | 95.13 | 109.14 | 217.91 |
| Memgraph | 202.21 | 343.03 | 293.33 | 253.60 | 243.60 | 278.05 | 310.14 | 552.74 |

---

## Observations

- Kùzu achieved the fastest dataset import.
- FalkorDB produced the best traversal performance.
- Kùzu achieved the best lookup performance.
- Kùzu achieved the best aggregation performance.
- FalkorDB produced the best mixed workload performance.
- Neo4j outperformed Memgraph in dataset import time.
- Memgraph outperformed CognoDB across all benchmark categories.

---

## Features

- Common benchmarking framework
- Identical workloads across databases
- Dataset validation
- Average, Minimum, Maximum, P50, P95 and P99 latency measurements
- Modular database implementations
- Environment-based database switching

---

## Future Improvements

- Larger benchmark datasets
- Additional graph databases
- Memory consumption analysis
- Throughput benchmarking
- Concurrent client benchmarking
- Visualization of benchmark results

---

## Author

Rubeena

---

## License

This project is intended for academic benchmarking and educational purposes.
