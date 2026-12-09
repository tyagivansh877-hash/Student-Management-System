package portfolio;
public record Student(long id,String name,String email) {
 public Student { if(name==null||name.isBlank()||name.length()>120||email==null||email.length()>180||!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new IllegalArgumentException("Invalid student name or email"); }
}
