package portfolio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfEnvironmentVariable(named="RUN_DB_TESTS",matches="true")
class DatabaseTest {
 @Test void workflow()throws Exception{
 var admin=new Repository(Repository.Role.ADMIN);
 String token=java.util.UUID.randomUUID().toString();
 char[] p="integration-password".toCharArray();
 Repository.createUser(token,p,Repository.Role.ADMIN);
 assertEquals(Repository.Role.ADMIN,Repository.login(token,p));
 admin.save(new Student(0,"Test "+token,token+"@example.org"));
 var s=admin.search(token).getFirst();
 try{
 admin.save(new Student(s.id(),"Updated "+token,s.email()));
 assertEquals("Updated "+token,admin.search(token).getFirst().name());
 admin.course(token,3);
 long c=Long.parseLong(admin.courses().stream().filter(r->r[1].equals(token)).findFirst().orElseThrow()[0]);
 admin.editCourse(c,token+" updated",4);
 assertTrue(admin.courses().stream().anyMatch(row->row[0].equals(Long.toString(c))&&row[1].equals(token+" updated")&&row[2].equals("4")));
 admin.enroll(s.id(),c);admin.marks(s.id(),c,85);
 admin.attendance(s.id(),c,java.time.LocalDate.of(2026,1,1),true);
 var row=admin.report().stream().filter(r->r[0].equals(Long.toString(s.id()))).findFirst().orElseThrow();
 assertEquals(85,Double.parseDouble(row[3]));assertEquals(100,Double.parseDouble(row[4]));
 admin.deleteCourse(c);
 assertTrue(admin.report().stream().noneMatch(x->x[0].equals(Long.toString(s.id()))));
 }finally{admin.delete(s.id());}
 assertTrue(admin.search(token).isEmpty());
 }
}
