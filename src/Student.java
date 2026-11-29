public class Student extends User {
    private String department;

    public Student(String userId, String name, String email, String department) {
        super(userId, name, email);
        this.department = department;
    }

    public String getDepartment() { return department; }

    @Override
    public String getRole() { return "STUDENT"; }
}