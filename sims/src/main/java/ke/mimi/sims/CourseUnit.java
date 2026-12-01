package ke.mimi.sims;

/** Individual taught unit belonging to a course and academic programme. */
public class CourseUnit {
    private final int courseUnitId;
    private final String unitCode;
    private final String unitName;
    private final int courseId;
    private final int programmeId;

    public CourseUnit(int courseUnitId, String unitCode, String unitName, int courseId, int programmeId) {
        this.courseUnitId = courseUnitId;
        this.unitCode = unitCode;
        this.unitName = unitName;
        this.courseId = courseId;
        this.programmeId = programmeId;
    }
    public int getCourseUnitId() { return courseUnitId; }
    public String getUnitCode() { return unitCode; }
    public String getUnitName() { return unitName; }
    public int getCourseId() { return courseId; }
    public int getProgrammeId() { return programmeId; }
}
