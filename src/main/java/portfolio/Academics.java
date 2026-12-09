package portfolio;
public final class Academics {
 private Academics(){}
 public static int gradePoint(double marks){if(!Double.isFinite(marks)||marks<0||marks>100)throw new IllegalArgumentException("Invalid marks");return marks>=90?10:marks>=80?9:marks>=70?8:marks>=60?7:marks>=50?6:marks>=40?5:0;}
 public static double gpa(double[] marks,int[] credits){if(marks.length!=credits.length||marks.length==0)throw new IllegalArgumentException("Invalid courses");double total=0,weight=0;for(int i=0;i<marks.length;i++){if(credits[i]<1)throw new IllegalArgumentException("Invalid credits");total+=gradePoint(marks[i])*(double)credits[i];weight+=credits[i];}return total/weight;}
 public static String csv(String value){if(!value.isEmpty()&&"=+-@\t\r\n".indexOf(value.charAt(0))>=0)value="'"+value;return "\""+value.replace("\"","\"\"")+"\"";}
}
