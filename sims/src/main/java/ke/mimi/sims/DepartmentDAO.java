package ke.mimi.sims;
import java.sql.*;
import java.util.*;
/** Database operations for academic departments. */
public class DepartmentDAO {
 public List<Department> findAll() throws SQLException {
  List<Department> out=new ArrayList<>();
  try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT department_id,department_name FROM Department ORDER BY department_name")){
   while(r.next()) out.add(new Department(r.getInt(1),r.getString(2)));
  } return out;
 }
 public void add(String name) throws SQLException {
  try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO Department(department_name) VALUES(?)")){
   p.setString(1,name.trim()); p.executeUpdate();
  }
 }
}