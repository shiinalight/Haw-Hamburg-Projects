package treelab;

/**
 * Application node for Lab 3.
 *
 * Each StudentTreeNode represents one student and is also a tree node:
 * - It extends {@link Node}, so it can be directly stored in SortedBinaryTree.
 * - The BST key is the student's score by default (used for ordering).
 *
 * If you ever want to sort by something else (e.g. student ID), simply
 * change the value you pass to super(...) in the constructor.
 */
public class StudentTreeNode extends Node {

    // Domain data (what we actually care about)
    private final String id;     // e.g. "A01"
    private final String name;   // e.g. "Noah"
    private final int score;     // used as the BST key here

    /**
     * Constructs a StudentTreeNode where the key of the underlying BST node
     * is the given score.
     *
     * @param id    short identifier for the student (e.g. "A01")
     * @param name  student's name
     * @param score numeric value used both as domain data AND as the BST key
     */
    public StudentTreeNode(String id, String name, int score) {
        super(score); // score is the key that determines the ordering in the tree
        this.id = id;
        this.name = name;
        this.score = score;
    }

    // --- Getters for the domain data ---

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Returns the student's score (which is also used as the tree key).
     */
    public int getScore() {
        return score;
    }

    @Override
    public String toString() {
        // This is what will be printed by your iterator in Lab3Test
        // Nice and readable for your tutor.
        return id + " | " + name + " | score=" + score;
    }
}
