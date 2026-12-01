package ke.mimi.sims;
import java.sql.*;
import java.util.*;
/** Database operations for degree/course-of-study records. */
public class CourseDAO {
 public List<Course> findAll() throws SQLException {
  List<Course> out=new ArrayList<>();
  try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT course_id,course_code,course_name,programme_id FROM Course ORDER BY course_name")){
   while(r.next()) out.add(new Course(r.getInt(1),r.getString(2),r.getString(3),r.getInt(4)));
  } return out;
 }
 public void add(String code,String name,int programmeId) throws SQLException {
  try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO Course(course_code,course_name,programme_id) VALUES(?,?,?)")){
   p.setString(1,code.trim()); p.setString(2,name.trim()); p.setInt(3,programmeId); p.executeUpdate();
  }
 }
}