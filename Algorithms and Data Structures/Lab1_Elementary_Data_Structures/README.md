# Lab 1 – Elementary Data Structures

A doubly linked list, a dequeue built on top of it, a stack, and methods that turn a dequeue into a stack and back. All written from scratch in Java, without `java.util` collections.

**Group 1:** Faizul Ahmed Robin, Nooshin Pourkamali

## What the lab asked for

| Task | Requirement |
|---|---|
| 1 | A test data set with at least 10 integers and a test class whose `main` runs every test |
| 2 | Class `DLList`, the base for the dequeue, with a test method |
| 3 | Class `Dequeue` on top of `DLList`, with a test method |
| 4 | Class `Stack` from the lecture, plus `Dequeue.toStack()` and `Stack.toDequeue()` |

## Design

```text
Element ──► DLList ──► Dequeue
 (node)    (links)      │  ▲
                        ▼  │  toStack() / toDequeue()
                       Stack
```

| Class | Job |
|---|---|
| `Element` | One node: an `int` value plus references to the `next` and `prev` nodes |
| `DLList` | Keeps `head` and `tail`, and adds or removes at both ends in O(1) |
| `Dequeue` | The double-ended queue interface: `insertToFront`, `insertToEnd`, `deleteFirstElem`, `deleteLastElem`. Every call is passed on to `DLList` |
| `Stack` | LIFO: `push` adds at the end of a `DLList`, `pop` removes from the end |
| `Test` | Runs all tests on the data set `{5, 10, 15, …, 50}` |

`Dequeue` does not manage any nodes itself. It holds a `DLList` and delegates to it (composition), so the linking logic lives in one place.

### The edge cases in a doubly linked list

Most of the work is in keeping `head`, `tail` and both directions of links consistent:

- **Adding to an empty list:** the new element becomes both `head` and `tail`.
- **Removing the only element:** both `head` and `tail` must become `null`; otherwise `tail` still points to a removed node.
- **Removing from a longer list:** the new first element's `prev` (or the new last element's `next`) must be set to `null`, so nothing points back to the removed node.

### Transformations

- `Dequeue.toStack()` takes elements from the front and pushes them, so the front of the dequeue ends up at the bottom of the stack.
- `Stack.toDequeue()` pops elements and inserts each one at the front of the dequeue, which restores the original order.

## Test output

```text
=== Testing DLList ===
After adding to front:
10 5
After adding to end:
10 5 15 20
Removed first: 10
List after removing first:
5 15 20
Removed last: 20
List after removing last:
5 15
=== Testing Dequeue ===
After inserting to front:
30 25
After inserting to end:
30 25 35 40
Deleted first: 30
Dequeue after deleting first:
25 35 40
Deleted last: 40
Dequeue after deleting last:
25 35
=== Testing Transformations ===
Dequeue before transformation:
50 45
Stack after transforming from Dequeue:
50 45
Stack before transformation:
45 50
Dequeue after transforming from Stack:
45 50
```

Stacks are printed from bottom to top.

## Individual version

[`individual_version/`](individual_version/) is my own version of the lab. It differs from the group solution in a few ways:

- `DLList` and `Stack` use private inner `Node` classes instead of a separate `Element` class.
- `Stack` uses a singly linked list, since a stack only ever works at the top.
- Every class tracks its `size`, and empty-list access throws an exception instead of failing with a `NullPointerException`.
- `toStack()` and `toDequeue()` restore the original structure afterwards. In the group solution the conversion empties the source.
- The test data has duplicates (`{8, 3, 6, 7, 5, 5, 4, 1, 6, 2}`), which matters for sorting in Lab 2.

## Run

```bash
javac -d out src/lab1/*.java
java -cp out lab1.Test
```
