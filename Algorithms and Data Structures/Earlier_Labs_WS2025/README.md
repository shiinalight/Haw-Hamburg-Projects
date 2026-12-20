# Earlier Labs (winter semester 2025/26)

My earlier work on the Algorithms and Data Structures labs, before the final versions in the parent folder.

| Folder | What it is | Key ideas |
|---|---|---|
| [Lab2_QuickSort](Lab2_QuickSort/) | Quicksort and selection sort on student results, behind a common `AbstractSort`, with selectable pivot strategies (`MedianStrategy`) and an optional bar-chart `Plotter` | Pivot choice (e.g. median of three), in-place partitioning, Strategy-style configuration |
| [Lab3_BST](Lab3_BST/) | A binary search tree of student scores with an in-order iterator; two class trees are merged, then searched with `find`, `min` and `succ` | BST insert/search/successor, `Iterable`, height and balance checks |
| [Lab3_BST_variant](Lab3_BST_variant/) | A second version of the same lab with its own tree and merge | Same ideas, different implementation |

## Fixes made when publishing

- **Lab3_BST:** `merge` inserted nodes while iterating over the other tree. Because `insert` resets a node's links, the iterator lost its place and the program hung. The nodes are now collected first and inserted afterwards.
- **Lab3_BST_variant:** the package name now matches the folder, the missing `Student` class is added, and `TreeTest` has a `main` method.
- **Lab2_QuickSort:** `Plotter` depended on the Harry Plotter project; it is now a small self-contained Swing bar chart.

```bash
javac -d out $(find src -name '*.java')
java -cp out SortingTest            # Lab2_QuickSort
java -cp out treelab.Lab3Test       # Lab3_BST
java -cp out lab3ir.TreeTest        # Lab3_BST_variant
```
