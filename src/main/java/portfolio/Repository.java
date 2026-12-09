package portfolio;
import java.sql.*;
import java.util.*;
public final class Repository implements StudentDao {
 public enum Role {ADMIN,VIEWER}
 private final Role role;
 public Repository(Role role){this.role=Objects.requireNonNull(role);}
 private void admin(){if(role!=Role.ADMIN)throw new SecurityException("Administrator required");}
 public static Role login(String user,char[] password)throws Exception{
  try(var c=Database.connect();var p=c.prepareStatement("SELECT password_hash,role FROM users WHERE username=?")){
   p.setString(1,user);try(var r=p.executeQuery()){return r.next()&&Security.verify(password,r.getString(1))?Role.valueOf(r.getString(2)):null;}
  }
 }
 public static void createUser(String user,char[] password,Role role)throws Exception{
  try(var c=Database.connect();var p=c.prepareStatement("INSERT INTO users VALUES(?,?,?)")){
   p.setString(1,user);p.setString(2,Security.hash(password));p.setString(3,role.name());p.executeUpdate();
  }
 }
 private static void execute(String sql,Object... values)throws SQLException{
  try(var c=Database.connect();var p=c.prepareStatement(sql)){for(int i=0;i<values.length;i++)p.setObject(i+1,values[i]);p.executeUpdate();}
 }
 public List<Student> search(String query)throws SQLException{
  var list=new ArrayList<Student>();
  try(var c=Database.connect();var p=c.prepareStatement("SELECT id,name,email FROM students WHERE name LIKE ? OR email LIKE ? ORDER BY id")){
   p.setString(1,"%"+query+"%");p.setString(2,"%"+query+"%");
   try(var r=p.executeQuery()){while(r.next())list.add(new Student(r.getLong(1),r.getString(2),r.getString(3)));}
  }return list;
 }
 public void save(Student s)throws SQLException{admin();if(s.id()==0)execute("INSERT INTO students(name,email) VALUES(?,?)",s.name(),s.email());else execute("UPDATE students SET name=?,email=? WHERE id=?",s.name(),s.email(),s.id());}
 public void delete(long id)throws SQLException{admin();execute("DELETE FROM students WHERE id=?",id);}
 public void course(String title,int credits)throws SQLException{admin();if(title.isBlank()||credits<1||credits>10)throw new IllegalArgumentException("Invalid course");execute("INSERT INTO courses(title,credits) VALUES(?,?)",title,credits);}
 public void editCourse(long id,String title,int credits)throws SQLException{admin();if(id<=0||title.isBlank()||title.length()>120||credits<1||credits>10)throw new IllegalArgumentException("Invalid course");execute("UPDATE courses SET title=?,credits=? WHERE id=?",title,credits,id);}
 public void deleteCourse(long id)throws SQLException{admin();execute("DELETE FROM courses WHERE id=?",id);}
 public void enroll(long student,long course)throws SQLException{admin();execute("INSERT INTO enrollments(student_id,course_id) VALUES(?,?)",student,course);}
 public void marks(long student,long course,double marks)throws SQLException{admin();if(!Double.isFinite(marks)||marks<0||marks>100)throw new IllegalArgumentException("Marks must be 0-100");execute("UPDATE enrollments SET marks=? WHERE student_id=? AND course_id=?",marks,student,course);}
 public void attendance(long student,long course,java.time.LocalDate date,boolean present)throws SQLException{admin();execute("INSERT INTO attendance VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE present=?",student,course,date,present,present);}
 public List<String[]> report()throws SQLException{
  var rows=new ArrayList<String[]>();
  String sql="SELECT s.id,s.name,c.title,e.marks,(SELECT AVG(a.present)*100 FROM attendance a WHERE a.student_id=e.student_id AND a.course_id=e.course_id),c.credits FROM enrollments e JOIN students s ON s.id=e.student_id JOIN courses c ON c.id=e.course_id ORDER BY s.id,c.id";
  try(var c=Database.connect();var p=c.prepareStatement(sql);var r=p.executeQuery()){while(r.next()){String[] row=new String[6];for(int i=0;i<6;i++)row[i]=Objects.toString(r.getObject(i+1),"");rows.add(row);}}return rows;
 }
 public List<String[]> courses()throws SQLException{
  var rows=new ArrayList<String[]>();try(var c=Database.connect();var p=c.prepareStatement("SELECT id,title,credits FROM courses ORDER BY id");var r=p.executeQuery()){while(r.next())rows.add(new String[]{r.getString(1),r.getString(2),r.getString(3)});}return rows;
 }
}
