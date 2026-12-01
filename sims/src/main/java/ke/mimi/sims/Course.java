package ke.mimi.sims;

/** Degree/course of study associated with an academic programme. */
public class Course {
    private final int courseId;
    private final String courseCode;
    private final String courseName;
    private final int programmeId;

    public Course(int courseId, String courseCode, String courseName, int programmeId) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.programmeId = programmeId;
    }
    public int getCourseId() { return courseId; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public int getProgrammeId() { return programmeId; }
}
