package completeTreesInArrays;

public class Test {
    public static void main(String[] args) {
        Tree myTree = new Tree(10);

        int kParent = 8;
        System.out.println("parent(" + kParent + ") = " + myTree.parent(kParent));

        int kChild = 4;
        System.out.println("left(" + kChild + ")   = " + myTree.left(kChild));
        System.out.println("right(" + kChild + ")  = " + myTree.right(kChild));
    }
}
