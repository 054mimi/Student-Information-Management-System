package ke.mimi.sims;
import java.sql.*;
import java.util.*;
/** Database operations for programmes and their owning departments. */
public class ProgrammeDAO {
 public List<Programme> findAll() throws SQLException {
  List<Programme> out=new ArrayList<>();
  try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT programme_id,programme_name,department_id FROM Programme ORDER BY programme_name")){
   while(r.next()) out.add(new Programme(r.getInt(1),r.getString(2),r.getInt(3)));
  } return out;
 }
 public void add(String name,int departmentId) throws SQLException {
  try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO Programme(programme_name,department_id) VALUES(?,?)")){
   p.setString(1,name.trim()); p.setInt(2,departmentId); p.executeUpdate();
  }
 }
}