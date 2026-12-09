package portfolio;
import javax.swing.*;
import java.awt.*;
import java.util.List;
public final class Dashboard extends JPanel {
 public record Metrics(int students,int courses,int enrollments,int[] grades,double attendance,int attendanceCount){}
 public static Metrics summarize(int students,int courses,List<String[]> rows){
  int[] grades=new int[5];double sum=0;int count=0;
  for(var row:rows){if(!row[3].isEmpty()){double m=Double.parseDouble(row[3]);grades[Math.min(4,(int)m/20)]++;}if(!row[4].isEmpty()){sum+=Double.parseDouble(row[4]);count++;}}
  return new Metrics(students,courses,rows.size(),grades,count==0?0:sum/count,count);
 }
 private final Metrics metrics;
 public Dashboard(Metrics m){metrics=m;setBackground(new Color(245,247,251));setPreferredSize(new Dimension(760,440));}
 @Override protected void paintComponent(Graphics graphics){
  super.paintComponent(graphics);var g=(Graphics2D)graphics.create();
  try{g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int w=getWidth(),cw=Math.max(1,(w-64)/3);
   String[] labels={"Students","Courses","Enrollments"};int[] values={metrics.students(),metrics.courses(),metrics.enrollments()};
   for(int i=0;i<3;i++){int x=16+i*(cw+16);g.setColor(Color.WHITE);g.fillRoundRect(x,16,cw,92,18,18);g.setColor(new Color(71,85,105));g.setFont(new Font("SansSerif",Font.PLAIN,14));g.drawString(labels[i],x+14,42);g.setColor(new Color(15,23,42));g.setFont(new Font("SansSerif",Font.BOLD,28));g.drawString(""+values[i],x+14,80);}
   g.setFont(new Font("SansSerif",Font.BOLD,17));g.drawString("Marks distribution",24,145);
   int max=1;for(int v:metrics.grades())max=Math.max(max,v);
   int bw=Math.max(1,(w-100)/5);String[] bands={"0–19","20–39","40–59","60–79","80–100"};
   for(int i=0;i<5;i++){int x=35+i*bw,h=(int)(140.0*metrics.grades()[i]/max);g.setColor(new Color(37,99,235));g.fillRoundRect(x,310-h,Math.max(1,bw-22),h,8,8);g.setColor(new Color(15,23,42));g.setFont(new Font("SansSerif",Font.PLAIN,12));g.drawString(""+metrics.grades()[i],x,305-h);g.drawString(bands[i],x,330);}
   g.setFont(new Font("SansSerif",Font.BOLD,15));g.drawString(metrics.attendanceCount()==0?"Attendance: no records":String.format("Mean enrollment attendance: %.1f%%",metrics.attendance()),24,375);
   g.setColor(new Color(226,232,240));g.fillRoundRect(24,390,Math.max(1,w-48),14,10,10);g.setColor(new Color(13,148,136));g.fillRoundRect(24,390,(int)(Math.max(1,w-48)*metrics.attendance()/100),14,10,10);
  }finally{g.dispose();}
 }
}
