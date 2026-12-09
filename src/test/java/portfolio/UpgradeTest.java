package portfolio;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.List;
class UpgradeTest {
 @Test void metrics(){var m=Dashboard.summarize(2,1,List.of(new String[]{"1","A","C","100","80","3"},new String[]{"2","B","C","","","3"}));assertEquals(2,m.enrollments());assertEquals(1,m.grades()[4]);assertEquals(80,m.attendance());assertEquals(1,m.attendanceCount());}
 @Test void empty(){var m=Dashboard.summarize(0,0,List.of());assertEquals(0,m.attendanceCount());assertEquals(0,m.attendance());}
 @Test void throttle(){var t=new LoginThrottle(Clock.fixed(Instant.EPOCH,ZoneOffset.UTC));for(int i=0;i<5;i++){assertTrue(t.allowed());t.failed();}assertFalse(t.allowed());t.succeeded();assertTrue(t.allowed());}
 @Test void courseAuthorization(){var v=new Repository(Repository.Role.VIEWER);assertThrows(SecurityException.class,()->v.editCourse(1,"New",3));assertThrows(SecurityException.class,()->v.deleteCourse(1));}
 @Test void chartPaint(){var panel=new Dashboard(Dashboard.summarize(0,0,List.of()));panel.setSize(760,440);var image=new java.awt.image.BufferedImage(760,440,java.awt.image.BufferedImage.TYPE_INT_RGB);var g=image.createGraphics();try{panel.paint(g);}finally{g.dispose();}}
}
