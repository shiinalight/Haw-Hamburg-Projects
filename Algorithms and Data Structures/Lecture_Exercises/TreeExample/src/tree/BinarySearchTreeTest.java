package tree;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

public class BinarySearchTreeTest {

    @Test
    void testInsertAndContains() {
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        bst.insert(5);
        bst.insert(3);
        bst.insert(7);
        bst.insert(1);
        bst.insert(9);

        assertTrue(bst.contains(7));
        assertFalse(bst.contains(8));
        assertEquals(List.of(1,3,5,7,9), bst.inorder());
    }

    @Test
    void testRemoveAndHeight() {
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        for (int v : new int[]{5,3,7,1,4,6,9}) bst.insert(v);

        assertTrue(bst.remove(1));
        assertFalse(bst.contains(1));
        assertEquals(2, bst.height());
    }
}
