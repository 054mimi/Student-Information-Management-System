package ke.mimi.sims;

/** Registration linking a student to a course unit in an academic period. */
public class CourseRegistration {
    private final int registrationId;
    private final String studentNo;
    private final int courseUnitId;
    private final int periodId;

    public CourseRegistration(int registrationId, String studentNo, int courseUnitId, int periodId) {
        this.registrationId = registrationId;
        this.studentNo = studentNo;
        this.courseUnitId = courseUnitId;
        this.periodId = periodId;
    }
    public int getRegistrationId() { return registrationId; }
    public String getStudentNo() { return studentNo; }
    public int getCourseUnitId() { return courseUnitId; }
    public int getPeriodId() { return periodId; }
}
