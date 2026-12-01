package ke.mimi.sims;
import java.sql.*;
import java.util.*;
/** Database operations for academic years and semesters. */
public class AcademicPeriodDAO {
 public List<AcademicPeriod> findAll() throws SQLException {
  List<AcademicPeriod> out=new ArrayList<>();
  try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT period_id,academic_year,semester,is_current FROM AcademicPeriod ORDER BY academic_year DESC,semester")){
   while(r.next()) out.add(new AcademicPeriod(r.getInt(1),r.getString(2),r.getString(3),r.getBoolean(4)));
  } return out;
 }
 public void add(String year,String semester) throws SQLException {
  try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO AcademicPeriod(academic_year,semester) VALUES(?,?)")){
   p.setString(1,year.trim()); p.setString(2,semester.trim()); p.executeUpdate();
  }
 }
}