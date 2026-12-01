package ke.mimi.sims;
import java.sql.*;
import java.util.*;
/** Database operations for individual taught units and their degree/course links. */
public class CourseUnitDAO {
 public List<CourseUnit> findAll() throws SQLException {
  List<CourseUnit> out=new ArrayList<>();
  try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT course_id,course_code,course_name,degree_course_id,programme_id FROM CourseUnit ORDER BY course_code")){
   while(r.next()) out.add(new CourseUnit(r.getInt(1),r.getString(2),r.getString(3),r.getInt(4),r.getInt(5)));
  } return out;
 }
 public void add(String code,String name,int programmeId,int courseId) throws SQLException {
  try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO CourseUnit(course_code,course_name,programme_id,degree_course_id) VALUES(?,?,?,?)")){
   p.setString(1,code.trim()); p.setString(2,name.trim()); p.setInt(3,programmeId); p.setInt(4,courseId); p.executeUpdate();
  }
 }
}