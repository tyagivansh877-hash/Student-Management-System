package portfolio;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CoreTest {
 @Test void validation(){assertThrows(IllegalArgumentException.class,()->new Student(0,"","bad"));assertEquals("A",new Student(0,"A","a@example.org").name());}
 @Test void grades(){assertEquals(9,Academics.gradePoint(80));assertEquals(8.5,Academics.gpa(new double[]{90,70},new int[]{1,3}));}
 @Test void invalidGrades(){assertThrows(IllegalArgumentException.class,()->Academics.gradePoint(Double.NaN));assertThrows(IllegalArgumentException.class,()->Academics.gpa(new double[]{90},new int[]{0}));}
 @Test void password()throws Exception{char[] p="long-demo-password".toCharArray();String h=Security.hash(p);assertTrue(Security.verify(p,h));assertFalse(Security.verify("wrong".toCharArray(),h));assertNotEquals(h,Security.hash(p));}
 @Test void authorization(){assertThrows(SecurityException.class,()->new Repository(Repository.Role.VIEWER).delete(1));}
 @Test void csv(){assertEquals("\"'=1+1\"",Academics.csv("=1+1"));assertEquals("\"a\"\"b\"",Academics.csv("a\"b"));}
}
