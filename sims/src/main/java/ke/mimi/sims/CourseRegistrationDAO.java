package ke.mimi.sims;
import java.sql.*;
import java.util.*;
/** Database operations for student-to-course-unit registrations by academic period. */
public class CourseRegistrationDAO {
 public List<CourseRegistration> findForStudent(String studentNo) throws SQLException {
  List<CourseRegistration> out=new ArrayList<>();
  try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT registration_id,student_no,course_id,period_id FROM CourseRegistration WHERE student_no=? ORDER BY registered_at DESC")){
   p.setString(1,studentNo);
   try(ResultSet r=p.executeQuery()){while(r.next())out.add(new CourseRegistration(r.getInt(1),r.getString(2),r.getInt(3),r.getInt(4)));}
  } return out;
 }
 public void register(String studentNo,int courseUnitId,int periodId) throws SQLException {
  try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO CourseRegistration(student_no,course_id,period_id) VALUES(?,?,?)")){
   p.setString(1,studentNo);p.setInt(2,courseUnitId);p.setInt(3,periodId);p.executeUpdate();
  }
 }
}