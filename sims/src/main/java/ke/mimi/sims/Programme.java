package ke.mimi.sims;

/** Programme offered by a department, such as Software Engineering. */
public class Programme {
    private final int programmeId;
    private final String programmeName;
    private final int departmentId;

    public Programme(int programmeId, String programmeName, int departmentId) {
        this.programmeId = programmeId;
        this.programmeName = programmeName;
        this.departmentId = departmentId;
    }
    public int getProgrammeId() { return programmeId; }
    public String getProgrammeName() { return programmeName; }
    public int getDepartmentId() { return departmentId; }
}
