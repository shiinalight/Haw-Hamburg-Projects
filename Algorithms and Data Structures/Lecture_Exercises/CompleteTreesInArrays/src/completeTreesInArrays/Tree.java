package completeTreesInArrays;

public class Tree {

    public int NOTEXISTING = -1;

    private Node[] nodes;

    public Tree(int n) {
        nodes = new Node[n];
        for (int i = 0; i < n; i++) {
            nodes[i] = new Node(i);
        }
    }

    public int parent(int k) {
        double x = k / 2.0;
        int y = (int) Math.ceil(x);
        return y - 1;
    }

    public int left(int k) {
        int l = (2 * k) + 1;
        if (l < nodes.length) {
            return l;
        } else {
            return NOTEXISTING;
        }
    }

    public int right(int k) {
        int r = (2 * k) + 2;
        if (r < nodes.length) {
            return r;
        } else {
            return NOTEXISTING;
        }
    }
}
