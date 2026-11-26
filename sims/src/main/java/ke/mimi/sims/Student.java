package ke.mimi.sims;

public class Student {

    private final String studentNo;
    private final String fullName;
    private final String programme;
    private final int yearOfStudy;

    public Student(String studentNo, String fullName,
                   String programme, int yearOfStudy) {
        this.studentNo = studentNo;
        this.fullName = fullName;
        this.programme = programme;
        this.yearOfStudy = yearOfStudy;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getFullName() {
        return fullName;
    }

    public String getProgramme() {
        return programme;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }
}