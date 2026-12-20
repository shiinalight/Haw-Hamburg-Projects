# Algorithms and Data Structures – Lecture Exercises

Small programs from the lectures and exercise sessions.

| Folder | What it is | Concept |
|---|---|---|
| [StackExample](StackExample/) | A stack of names built on a singly linked list | Stack on top of a list, `push`/`pop`/`top` |
| [TreeExample](TreeExample/) | A generic binary search tree with insert, remove, contains, in-order and height, plus JUnit 5 tests in `test/` | Generics with `Comparable`, deleting nodes with two children, unit testing |
| [CompleteTreesInArrays](CompleteTreesInArrays/) | Parent, left and right child indices of a complete binary tree stored in an array | Storing trees in arrays |
| [FirstSession](FirstSession/) | Insertion sort, selection sort, a complete binary tree in a growing array, and recursive BST insert | Basic sorting and tree building |

`FirstSession/binaryTree` was unfinished class work that didn't compile; it is now completed (recursive `add` into the left or right branch, and a recursive `print`).

```bash
javac -d out $(find src -name '*.java')
java -cp out tree.Main
```
