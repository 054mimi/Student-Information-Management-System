package ke.mimi.sims;

/** Academic year and semester in which course units are offered. */
public class AcademicPeriod {
    private final int periodId;
    private final String academicYear;
    private final String semester;
    private final boolean current;

    public AcademicPeriod(int periodId, String academicYear, String semester, boolean current) {
        this.periodId = periodId;
        this.academicYear = academicYear;
        this.semester = semester;
        this.current = current;
    }
    public int getPeriodId() { return periodId; }
    public String getAcademicYear() { return academicYear; }
    public String getSemester() { return semester; }
    public boolean isCurrent() { return current; }
}
