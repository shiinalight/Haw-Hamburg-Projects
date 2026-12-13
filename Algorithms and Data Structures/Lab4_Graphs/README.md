# Lab 4 – Representing and Drawing Graphs

A weighted, undirected graph stored as **adjacency lists**, drawn in a Java Swing window, with an invented path-walking algorithm whose result is highlighted in red.

**Group 1:** Nooshin Pourkamali, Faizul Ahmed Robin

![The graph with the path 0 → 1 → 2 → 3 → 4 highlighted](graph_path.png)

| Folder | What it is |
|---|---|
| [`src/`](src/pourkamali/) | The version handed in |
| [`improved/`](improved/src/pourkamali/) | A revised version for studying: the same graph and algorithm, with the UML inheritance added and the drawing read entirely from the `Graph` |

## What the lab asked for

| Task | Requirement |
|---|---|
| 1 | Take the given `Canvas` (window, `main`) and `Application` (entry point) classes into your own package, and draw the graph using getters of `Graph` |
| 2a | A `Graph` class that holds its edges as adjacency lists (Group 1) or an adjacency matrix (Group 2) |
| 2b | Implement the UML diagram: `Graph`, `Node`, `VisualNode`, `VisualEdge`, `AdjacencyLists`, `AdjacencyList` |
| 2d | `somePath(int u, int length)`: invent an algorithm that walks a path of the given length from vertex `u`, store it in an `AdjacencyList`, and show it in colour |

## Adjacency lists vs. adjacency matrix

Group 1 used adjacency lists, Group 2 an adjacency matrix. They store the same graph in two different ways:

| | Adjacency lists | Adjacency matrix |
|---|---|---|
| Structure | One list per vertex with the ids of its neighbours | An n × n table; entry `[u][v]` is the edge weight, or 0 if there is no edge |
| Memory | Grows with the number of edges | Always n² entries, even for few edges |
| "Is there an edge u–v?" | Search u's list | One lookup |
| "All neighbours of v?" | Read v's list directly | Scan a whole row |
| Good for | Sparse graphs and graph walks, like `somePath` | Dense graphs and frequent edge checks |

The graph in this lab, as lists:

```text
0: [1, 4, 5]
1: [0, 2, 5]
2: [1, 3, 5]
3: [2, 4, 5]
4: [0, 3, 5]
5: [1, 2, 3, 4, 0]
```

The graph is undirected, so every edge `u–v` appears twice: `v` in u's list and `u` in v's list. That is why `numOfEdges()` counts all list entries and divides by 2 (20 entries → 10 edges). Weights are kept in a separate 2D array, `weights[u][v]`.

## The design

| Class | Job |
|---|---|
| `Node` | A vertex: just its `id` |
| `AdjacencyList` | The neighbour ids of one vertex, in a `LinkedList<Integer>`. Also used to store a path |
| `AdjacencyLists` | One `AdjacencyList` per vertex, in an `ArrayList` |
| `Graph` | Vertices, adjacency lists and weights, plus `somePath` |
| `VisualNode` | Draws a vertex as a circle with its id |
| `VisualEdge` | Draws an edge as a line between two `VisualNode`s |
| `Application` | Builds the graph, computes the path and draws everything |
| `Canvas` | The Swing window. The **Show Path** button moves the start vertex to the next one |

## `somePath(u, length)`: the path algorithm

The task left the algorithm open; each group had to invent its own. Ours is a **greedy walk that avoids revisiting vertices**:

```text
path = [u],  mark u as visited
repeat length times:
    next = the first neighbour of the current vertex that is not visited yet
    if every neighbour was visited: next = the first neighbour (walk on anyway)
    if the vertex has no neighbours at all: stop
    add next to path, mark it visited, continue from next
```

It returns an `AdjacencyList` whose entries are the vertices in walking order. With length 4 it visits 5 different vertices from every start vertex:

| Start | Path |
|---|---|
| 0 | 0 → 1 → 2 → 3 → 4 |
| 1 | 1 → 0 → 4 → 3 → 2 |
| 2 | 2 → 1 → 0 → 4 → 3 |
| 3 | 3 → 2 → 1 → 0 → 4 |
| 4 | 4 → 0 → 1 → 2 → 3 |
| 5 | 5 → 1 → 0 → 4 → 3 |

The `visited` array is what makes it a real path. A simpler rule like "always go to the neighbour with the smallest id" gets stuck going back and forth: from 0 it goes to 1, from 1 back to 0, and so on.

This idea is a first step towards **depth-first search**, which also always moves on to an unvisited neighbour, but backtracks when it gets stuck instead of revisiting.

![The path from vertex 1](graph_path_from_1.png)

## What changed in the improved version

| | Handed-in version | Improved version |
|---|---|---|
| `VisualNode` and `Node` | Two separate classes; `VisualNode` repeats the `id` | `VisualNode extends Node`, as in the UML diagram: a visual node *is* a node with a position |
| Where the drawing gets its data | `Application` keeps its own lists of visual nodes and edges, and the edge list is written out twice (once to build the graph, once for the weight labels) | Everything is read back from the `Graph` through its getters: vertices with `getNode`, edges with `getNeighboursFor`, labels with `getWeight`. The graph data exists in one place only |
| Drawing each edge once | Edge list loop | Loop over all adjacency lists and draw `u–v` only when `u < v`, since every undirected edge appears in two lists |
| `screenSize` (in the UML diagram) | Missing | `Canvas` passes the screen size to `Application`, which places the vertices around the screen centre |

The graph, the weights and `somePath` are exactly the same in both versions.

## Run

```bash
javac -d out src/pourkamali/*.java            # or improved/src/pourkamali/*.java
java -cp out pourkamali.Canvas
```

Click **Show Path** to walk the path from the next start vertex.
