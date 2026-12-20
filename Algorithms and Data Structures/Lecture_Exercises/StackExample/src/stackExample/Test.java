package stackExample;

public class Test {
    public static void main(String[] args) {
        // Demonstrate Stack
        Stack names = new Stack();
        names.push("Alice");
        names.push("Bob");
        System.out.println("Top element: " + names.top());
        System.out.println("Popped: " + names.pop());
        System.out.println("Top element: " + names.top());
        System.out.println("Stack empty? " + names.empty());

        // Demonstrate List
        List myList = new List();
        myList.append("Alice");
        myList.append("Bob");
        myList.append("Chris");
        myList.print();
        System.out.println("Length: " + myList.length());

        myList.includeAt(1, "Zara");
        myList.print();

        myList.removeAt(2);
        myList.print();
    }
}
