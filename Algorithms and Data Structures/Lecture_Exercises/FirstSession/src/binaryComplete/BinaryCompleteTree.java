package binaryComplete;

public class BinaryCompleteTree {

	private int[] a;

	public BinaryCompleteTree() {
		a = new int[0];
	}

	public void add(int newItem) {
		int n = a.length;
		System.out.println("no. of elements: " + n);

		int[] temp = new int[n + 1];
		for (int i = 0; i < n; i++) {
			temp[i] = a[i];
		}

		temp[n] = newItem;
		a = temp;
	}

	public static void main(String[] args) {
		BinaryCompleteTree bt = new BinaryCompleteTree();
		bt.add(42);
	}

}