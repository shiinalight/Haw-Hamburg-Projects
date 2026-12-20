package firstsession;

public class SelectionSort {

    private int[] a;

    public SelectionSort() {
        a = new int[]{8, 5, 2, 1};
    }

    public void sort() {
        int n = a.length;

        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            int minValue = a[i];

            for (int j = i + 1; j < n; j++) {
                if (foundSmallerValue(a[j], minValue)) {
                    minIndex = j;
                    minValue = a[j];
                }
            }

            swap(i, minIndex);
        }
    }

    private boolean foundSmallerValue(int x, int y) {
        return x < y;
    }

    private void swap(int i, int j) {
        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }

    public void printArray() {
        for (int i = 0; i < a.length; i++) {
            System.out.print(a[i] + " ");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        SelectionSort s = new SelectionSort();

        System.out.println("Before sorting:");
        s.printArray();

        s.sort();

        System.out.println("After sorting:");
        s.printArray();
    }
}