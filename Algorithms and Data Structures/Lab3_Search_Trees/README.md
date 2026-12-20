# Lab 3 – Search Trees and Iterators

A binary search tree (`SortedBinaryTree`) following the lecture's algorithms, fed from a dequeue that now holds tree nodes instead of plain numbers. Both structures get their own iterator, and the in-order iterator is used to prove that the tree really keeps its data sorted.

**Group 1:** Nooshin Pourkamali, Faizul Ahmed Robin

## What the lab asked for

| Task | Requirement |
|---|---|
| 1 | Adapt the `Dequeue` to store nodes, give it an `Iterator`, wrap every test item in a subclass of `Node`, insert all of them into an empty tree, and verify with an iterator that the tree is sorted |
| 2 | `SortedBinaryTree` with the methods from the slides, built on a `Node` class with `key`, `parent`, `left` and `right` |

## Design

```text
Node ◄── DataNode                (key + parent/left/right; DataNode adds a name)

Dequeue ── DequeueElement        (doubly linked chain of nodes)
   └── DequeueIterator           (front → back)

SortedBinaryTree                 (BST: search, insert, delete, succ, height, …)
   └── TreeIterator              (in-order, with an explicit stack)
```

| Class | Job |
|---|---|
| `Node` | One tree node: `key`, plus `parent`, `left` and `right` references |
| `DataNode` | Subclass of `Node` that wraps one test item with a name, e.g. `30 - thirty` |
| `Dequeue` | Double-ended queue of nodes. Implements `Iterable<Node>`, so it works in a for-each loop |
| `DequeueElement` | Package-private chain element; the dequeue never touches the node's tree fields |
| `DequeueIterator` | Walks the chain from the first to the last element |
| `SortedBinaryTree` | The search tree |
| `TreeIterator` | In-order traversal, returning the nodes in ascending key order |
| `Main` | The test program |

The dequeue and the tree share the same `Node` objects. A node can sit in the dequeue and in the tree at the same time, because the dequeue links its own `DequeueElement` wrappers, not the nodes.

## The search tree

Every operation relies on the **BST property**: all keys in a node's left subtree are smaller, all keys in its right subtree are larger.

| Method | How it works |
|---|---|
| `insert(node)` | Recursively go left or right until an empty spot is found, and set the new node's `parent` on the way |
| `search(key)` | Compare with the current key and go left or right; O(height) |
| `succ(node)` | The ordered successor: the smallest key in the right subtree |
| `delete(node)` | Three cases: no left child, no right child, or two children (replace the node by its successor). A `transplant` helper swaps one subtree for another and fixes the parent links |
| `height()` | Recursive: `max(height(left), height(right)) + 1`, with an empty tree counting as −1 |

### The tree built from the test data

Inserting `30, 5, 50, 15, 40, 10, 45, 25, 20, 35` in that order gives:

```text
            30
          /    \
         5      50
          \     /
          15   40
         /  \  / \
        10  25 35 45
            /
           20
```

The longest path is 30 → 5 → 15 → 25 → 20, so the height is **4**. The same ten keys in a different order could give a tree of height 3. The shape depends on the insertion order, which is why the lecture continues with self-balancing AVL trees.

### Proving the tree is sorted (Task 1e)

An in-order traversal (left subtree, node, right subtree) of a search tree visits the keys in ascending order. `TreeIterator` does this without recursion: it pushes the path to the leftmost node onto a stack, and after returning a node it pushes the left path of that node's right subtree.

`isSorted()` then only has to walk the iterator once and check that every key is at least as large as the one before:

```java
public boolean isSorted() {
    TreeIterator iterator = iterator();
    Node previous = null;
    while (iterator.hasNext()) {
        Node current = iterator.next();
        if (previous != null && previous.getKey() > current.getKey()) {
            return false;
        }
        previous = current;
    }
    return true;
}
```

## Test output

```text
Dequeue size: 10
First node: 30 - thirty
Last node: 35 - thirty-five

Tree in sorted order:
5 - five
10 - ten
15 - fifteen
20 - twenty
25 - twenty-five
30 - thirty
35 - thirty-five
40 - forty
45 - forty-five
50 - fifty

Tree root: 30 - thirty
Tree height: 4
Search 10: 10 - ten
Left of root: 5 - five
Right of root: 50 - fifty
Parent of search 10: 15 - fifteen
Tree sorted: true

Remove first from dequeue: 30 - thirty
Remove last from dequeue: 35 - thirty-five
Dequeue size after removing: 8
Search 10 after delete: null
Tree sorted after delete: true
Dequeue empty after clear: true
```

Deleting nodes with two children, including the root, also keeps the tree sorted: after deleting 30, its successor 35 becomes the new root.

## Individual version

[`individual_version/`](individual_version/) is my own version of the lab. Its dequeue and tree are **generic** (`Dequeue<E extends Comparable<E>>` built on its own `DLList<E>`), and the test program `TestLab3` checks the dequeue, every tree operation (search, min, max, `succ`, delete) and the dequeue → tree → iterator path.

## Run

```bash
javac -d out src/lab3/*.java
java -cp out lab3.Main

# individual version
javac -d out individual_version/src/lab3/*.java
java -cp out lab3.TestLab3
```
