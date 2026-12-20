public class StudentResult implements Node {
    private String studentId;
    private String name;
    private int score;

    public StudentResult(String studentId, String name, int score) {
        this.studentId = studentId;
        this.name = name;
        this.score = score;
    }

    @Override
    public int getKey() { return score; }

    public String toString() {
        return studentId + " - " + name + " (score=" + score + ")";
    }
}
