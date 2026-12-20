package firstsession;

public class InsertionSort {

	private int[] a;

	public InsertionSort() {
		a = new int[7];
		a[0] = 8;
		a[1] = 3;
		a[2] = 6;
		a[3] = 7;
		a[4] = 5;
		a[5] = 5;
		a[6] = 4;
	}

	private void sort() {
		print();

		for (int i = 1; i < a.length; i++) {
			int j = i - 1;
			int t = a[i];

			while (j >= 0 && a[j] > t) {
				a[j + 1] = a[j];
				j -= 1;
			}

			a[j + 1] = t;
			print();
		}
	}

	private void print() {
		for (int i = 0; i < a.length; i++) {
			System.out.print(a[i] + " ");
		}
		System.out.println();
	}

	public static void main(String[] args) {
		InsertionSort is = new InsertionSort();
		is.sort();
	}

}