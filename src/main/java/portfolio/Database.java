package portfolio;
import java.sql.*;
public final class Database {
 private Database(){}
 public static Connection connect() throws SQLException {
  String password=System.getenv("DB_PASSWORD");
  if(password==null)throw new SQLException("Set DB_PASSWORD");
  return DriverManager.getConnection(System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/students"),System.getenv().getOrDefault("DB_USER","studentapp"),password);
 }
}
