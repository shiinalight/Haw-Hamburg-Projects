# Lab 2 – Inventing a Sorting Algorithm with Dequeues

The task was to invent a sorting algorithm under one hard constraint: **the only temporary storage allowed is the `Dequeue` from Lab 1**, restricted to its six operations from the lecture. No arrays, no indices, no random access. Efficiency did not matter; the idea and a clean object-oriented design did.

**Group 1:** Faizul Ahmed Robin, Nooshin Pourkamali

## The constraint

A dequeue only lets you touch its two ends:

| Insert | Look | Delete |
|---|---|---|
| `insertToFront(x)` | `first()` | `deleteFirstElem()` |
| `insertToEnd(x)` | `last()` | `deleteLastElem()` |

So you can't "look at element *i*" or swap two elements. To look at the whole content, you have to take every element out and put it somewhere else, and then put it all back.

## The algorithm: selection sort on dequeues

Two dequeues: `unsorted` holds the input, `sorted` collects the result.

```text
while unsorted is not empty:
    1. find the minimum of unsorted
    2. remove one copy of that minimum from unsorted
    3. insert it at the end of sorted
```

Both helper steps use a third, temporary dequeue to walk through the data without losing it:

- **`findMin()`** takes every element from the front of `unsorted`, remembers the smallest, and puts each one into `temp`. Then it moves everything from `temp` back, so `unsorted` is unchanged.
- **`removeFirst(min)`** does the same walk, but skips the first element equal to `min`. A `removed` flag makes sure only one copy is dropped, so duplicates survive and are sorted correctly.

Example with `8 3 6 1`:

| Round | min | unsorted after | sorted after |
|---|---|---|---|
| 1 | 1 | 8 3 6 | 1 |
| 2 | 3 | 8 6 | 1 3 |
| 3 | 6 | 8 | 1 3 6 |
| 4 | 8 | | 1 3 6 8 |

**Cost:** each round walks through the remaining elements twice (once to find the minimum, once to remove it), so sorting *n* items takes about *n²* dequeue operations, the same order as selection sort on an array.

## Design

```text
Element ──► DLList ──► Dequeue ──► Sort ──► TestLab2
```

| Class | Job |
|---|---|
| `Element` | One node with `prev` and `next` |
| `DLList` | The linked structure with both ends |
| `Dequeue` | Exposes only the six dequeue operations (plus `isEmpty` and `print` for loops and testing) |
| `Sort` | The algorithm: `sort()` with the private helpers `findMin()` and `removeFirst()` |
| `TestLab2` | Tests the dequeue operations and four sorting cases |

Each class has one job, and `Sort` never sees an `Element` or a `DLList`: it only uses the dequeue interface, which is exactly the constraint.

## Test output

```text
=== Task 2: Testing Sort ===
-- Lab1 data (ascending) --
Input:  5 10 15 20 25 30 35 40 45 50
Sorted: 5 10 15 20 25 30 35 40 45 50

-- Reversed data --
Input:  50 45 40 35 30 25 20 15 10 5
Sorted: 5 10 15 20 25 30 35 40 45 50

-- Shuffled data --
Input:  30 5 50 15 40 10 45 25 20 35
Sorted: 5 10 15 20 25 30 35 40 45 50

-- Single element --
Input:  42
Sorted: 42
```

The test cases cover the already sorted, the worst-case reversed and a shuffled order, plus the smallest non-empty input. With duplicates, such as `{8, 3, 6, 7, 5, 5, 4, 1, 6, 2}`, the result is `1 2 3 4 5 5 6 6 7 8`.

## First version

[`first_version/`](first_version/) is an earlier iteration of the same idea with a different way of removing the minimum: `removeMin()` moves **every** copy of the minimum to `sorted` in one pass, so duplicates are handled per round instead of one at a time. It starts the minimum search at `Integer.MAX_VALUE` instead of the first element.

## Run

```bash
javac -d out src/lab2/*.java
java -cp out lab2.TestLab2
```
