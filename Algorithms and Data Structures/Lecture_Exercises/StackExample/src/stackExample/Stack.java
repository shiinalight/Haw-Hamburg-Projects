package stackExample;

public class Stack {

    private List names;

    public Stack() {
        this.names = new List();
    }

    public boolean empty() {
        return names.empty();
    }

    public void push(String s) {
        // use List.addToFront instead of prepend
        names.addToFront(s);
    }

    public String top() {
        return names.getHead() != null ? names.getHead().getContents() : null;
    }

    public String pop() {
        if (names.getHead() == null) return null;
        String val = names.getHead().getContents(); // read current head's value
        names.removeAt(0);                          // remove head using removeAt
        return val;
    }
}
