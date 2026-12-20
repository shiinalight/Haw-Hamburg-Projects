# Algorithms and Data Structures (IE3-AD)

Java labs for *Algorithms and Data Structures* with Prof. Dr. B. Gottfried, HAW Hamburg, Information Engineering, summer semester 2026.

Every data structure here is written from scratch, without `java.util` collections, following the lecture's pseudocode and the course's code style rules (private by default, one class per file, a header with authors, date, purpose and public methods in every file).

## Labs

| Folder | What it is | Key ideas |
|---|---|---|
| [Worksheet 1 – Harry Plotter](Worksheet1_HarryPlotter/) | A Java Swing function plotter with zoom, pan, zeros and extrema, and a histogram from a data file | GUI structure, event handling, numerical evaluation |
| [Lab 1 – Elementary Data Structures](Lab1_Elementary_Data_Structures/) | Doubly linked list, dequeue and stack, with conversions between dequeue and stack | Linked nodes, head/tail edge cases, composition, LIFO vs. double-ended access |
| [Lab 2 – Dequeue Sort](Lab2_Dequeue_Sort/) | A self-invented sorting algorithm that may only use dequeues as temporary storage | Selection sort without random access, preserving data while scanning, O(n²) cost |
| [Lab 3 – Search Trees](Lab3_Search_Trees/) | A binary search tree filled from a dequeue of nodes, with an in-order iterator that proves the tree is sorted | BST insert/search/delete/successor, inheritance (`DataNode extends Node`), `Iterable`/`Iterator`, stack-based in-order traversal |
| [Lab 4 – Graphs](Lab4_Graphs/) | A weighted graph stored as adjacency lists, drawn in Swing, with a self-invented path walk highlighted in red; handed-in and improved versions | Adjacency lists vs. matrix, undirected edges stored twice, greedy walk with a visited set, inheritance (`VisualNode extends Node`) |

## More

| Folder | What it is |
|---|---|
| [Earlier_Labs_WS2025](Earlier_Labs_WS2025/) | My earlier versions from winter semester 2025/26: quicksort with pivot strategies, and two binary search tree labs with tree merging |
| [Lecture_Exercises](Lecture_Exercises/) | Small lecture programs: a list-based stack, a generic BST with JUnit tests, complete trees in arrays, insertion and selection sort |

## What the course covered

| Topic | Contents |
|---|---|
| Elementary data structures | Abstract data types; lists, rings, stacks, queues, dequeues and priority queues; effectivity vs. efficiency; design patterns |
| Sorting | Selection sort, insertion sort, quicksort (including median pivot choice) and when each one is the right choice |
| Graphs and trees | Properties of trees, binary trees, storing trees in arrays; pre-, in-, post- and level-order traversal, and traversals as iterators |
| Search trees | Binary search trees: search, ordered successor (`succ`), insert and delete; AVL trees and rotations |
| Search in graphs | Adjacency lists vs. adjacency matrices; depth-first and breadth-first search; topological sorting |
| Greedy optimisation | Dijkstra's shortest paths with a min-heap priority queue; minimal spanning trees with Kruskal's algorithm |

## Run a lab

Each lab is a plain Java project. From a lab folder:

```bash
javac -d out src/*/*.java
java -cp out <package>.<TestClass>
```

The exact command is in each lab's README.
