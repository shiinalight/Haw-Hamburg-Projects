package tree;

public class Main {
    public static void main(String[] args) {
        BinarySearchTree<Integer> bst = new BinarySearchTree<>();
        bst.insert(5);
        bst.insert(3);
        bst.insert(7);
        bst.insert(1);
        bst.insert(9);

        System.out.println("Inorder: " + bst.inorder());
        System.out.println("Contains 7? " + bst.contains(7));
        System.out.println("Height: " + bst.height());
        bst.remove(5);
        System.out.println("After removing 5: " + bst.inorder());
    }
}
