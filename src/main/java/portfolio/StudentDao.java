package portfolio;
import java.sql.SQLException;
import java.util.List;
public interface StudentDao {
 List<Student> search(String query) throws SQLException;
 void save(Student student) throws SQLException;
 void delete(long id) throws SQLException;
}
