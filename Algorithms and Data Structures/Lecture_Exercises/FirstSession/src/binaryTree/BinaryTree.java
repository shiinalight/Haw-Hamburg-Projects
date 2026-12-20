package binaryTree;

public class BinaryTree {
	private Node root;

	public BinaryTree() {
		root = null;
	}

	public boolean empty() {
		return root == null;
	}

	public void add(int data) {
		Node newNode = new Node(data);
		if (empty()) {
			root = newNode;
		} else {
			add(newNode, root);
		}
	}

	private void add(Node newNode, Node current) {
		if (newNode.getData() < current.getData()) {
			// left branch
			if (current.getLeft() == null) {
				current.addLeft(newNode);
			} else {
				add(newNode, current.getLeft());
			}
		} else {
			// right branch
			if (current.getRight() == null) {
				current.addRight(newNode);
			} else {
				add(newNode, current.getRight());
			}
		}
	}

	public void print() {
		System.out.println("Print Tree: ");
		print(root);
	}

	private void print(Node current) {
		if (current != null) {
			System.out.print("current: " + current.getData());
			if (current.getLeft() != null) {
				System.out.print("  left: " + current.getLeft().getData());
			}
			if (current.getRight() != null) {
				System.out.print("  right: " + current.getRight().getData());
			}
			System.out.println();
			print(current.getLeft());
			print(current.getRight());
		}
	}
}
