import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SortingTest {
    public static void main(String[] args){
        List<Node> data = createInitialData(); //list of Node objects (StudentResults) for the data set to sort.
        System.out.println("Original:");   //Prints a label so the user knows the next lines are the unsorted list.
        print(data);  //Prints every element of the list in its current (unsorted) order.

        QuickSort qs = new QuickSort(null,MedianStrategy.MIDDLE_OF_THREE); //Creates a QuickSort instance; null means no visual Plotter is used, and the pivot selection method is “median of three”.
        qs.start(data);  //Runs the QuickSort algorithm on the list in-place, meaning that after this call the list is sorted.

        System.out.println("Sorted:"); //Prints a label to signal that the next output represents the sorted list.
        print(data); //Prints every element after sorting, showing the list in ascending order based on getKey().
    }

    static List<Node> createInitialData(){  //Defines a static helper that constructs and returns a list of Node objects to sort.
        List<Node> l=new ArrayList<>();  //Creates an empty ArrayList to store StudentResult entries.
        l.add(new StudentResult("S001","Alice",87)); //score is the sorting key).
        l.add(new StudentResult("S002","Bob",73));
        l.add(new StudentResult("S003","Charlie",95));
        l.add(new StudentResult("S004","Diana",60));
        l.add(new StudentResult("S005","Elias",78));
        l.add(new StudentResult("S006","Fatima",89));
        l.add(new StudentResult("S007","George",52));
        l.add(new StudentResult("S008","Hannah",91));
        l.add(new StudentResult("S009","Ida",66));
        l.add(new StudentResult("S010","Jonas",83));
        return l;
    }

    static void print(List<Node> data){   //Defines a helper method that prints every element of a given list.
        for(Node n:data) System.out.println(n);  //Loops through each Node in the list and prints it using its toString() method.
    }
}
