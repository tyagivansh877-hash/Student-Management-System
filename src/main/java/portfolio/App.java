package portfolio;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
public final class App {
 private final Repository repo;
 private final JFrame frame=new JFrame("Student Management System");
 private final DefaultTableModel model=new DefaultTableModel(){public boolean isCellEditable(int r,int c){return false;}};
 private final JLabel status=new JLabel("Ready");
 private final JPanel actions=new JPanel(new FlowLayout());
 private App(Repository.Role role){repo=new Repository(role);frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setSize(1050,600);frame.add(new JScrollPane(new JTable(model)));frame.add(actions,BorderLayout.NORTH);frame.add(status,BorderLayout.SOUTH);
 button("Students",()->students(""));
 button("Search",()->students(ask("Name or email")));
 button("Courses",()->table(new String[]{"ID","Course","Credits"},repo.courses()));
 button("Reports",()->table(new String[]{"ID","Name","Course","Marks","Attendance %","Credits"},repo.report()));
 button("GPA",()->{long id=id("Student ID");var rows=repo.report().stream().filter(r->r[0].equals(Long.toString(id))&&!r[3].isEmpty()).toList();double[] m=rows.stream().mapToDouble(r->Double.parseDouble(r[3])).toArray();int[] c=rows.stream().mapToInt(r->Integer.parseInt(r[5])).toArray();status.setText("GPA: "+String.format("%.2f",Academics.gpa(m,c)));});
 button("Export",()->{var chooser=new JFileChooser();if(chooser.showSaveDialog(frame)!=JFileChooser.APPROVE_OPTION)return;var lines=new ArrayList<String>();lines.add("id,name,course,marks,attendance,credits");for(var row:repo.report())lines.add(String.join(",",Arrays.stream(row).map(Academics::csv).toList()));Files.write(chooser.getSelectedFile().toPath(),lines,StandardOpenOption.CREATE_NEW);status.setText("Exported");});
 if(role==Repository.Role.ADMIN){
 button("Add student",()->{repo.save(new Student(0,ask("Name"),ask("Email")));students("");});
 button("Edit student",()->{repo.save(new Student(id("Student ID"),ask("Name"),ask("Email")));students("");});
 button("Delete student",()->{long id=id("Student ID");if(JOptionPane.showConfirmDialog(frame,"Delete student and academic records?")==JOptionPane.YES_OPTION){repo.delete(id);students("");}});
 button("Add course",()->{repo.course(ask("Course title"),Integer.parseInt(ask("Credits")));table(new String[]{"ID","Course","Credits"},repo.courses());});
 button("Enroll",()->{repo.enroll(id("Student ID"),id("Course ID"));status.setText("Enrolled");});
 button("Marks",()->{repo.marks(id("Student ID"),id("Course ID"),Double.parseDouble(ask("Marks 0-100")));status.setText("Marks saved");});
 button("Attendance",()->{long s=id("Student ID"),c=id("Course ID");var date=java.time.LocalDate.parse(ask("Date YYYY-MM-DD"));String value=ask("Present? yes/no");if(!value.equalsIgnoreCase("yes")&&!value.equalsIgnoreCase("no"))throw new IllegalArgumentException("Enter yes or no");repo.attendance(s,c,date,value.equalsIgnoreCase("yes"));status.setText("Attendance saved");});
 }
 actions.setPreferredSize(new Dimension(1000,100));frame.setLocationRelativeTo(null);frame.setVisible(true);run(()->students(""));
 }
 @FunctionalInterface private interface Action{void run()throws Exception;}
 private void run(Action a){try{a.run();}catch(java.util.concurrent.CancellationException ignored){}catch(Exception e){JOptionPane.showMessageDialog(frame,e instanceof IllegalArgumentException?e.getMessage():"Operation failed. Check database and input.","Error",JOptionPane.ERROR_MESSAGE);}}
 private void button(String label,Action a){var b=new JButton(label);b.addActionListener(e->run(a));actions.add(b);}
 private String ask(String label){String s=JOptionPane.showInputDialog(frame,label);if(s==null)throw new java.util.concurrent.CancellationException();return s.strip();}
 private long id(String label){long id=Long.parseLong(ask(label));if(id<=0)throw new IllegalArgumentException("ID must be positive");return id;}
 private void table(String[] headers,java.util.List<String[]> rows){model.setDataVector(rows.toArray(String[][]::new),headers);status.setText(rows.size()+" records");}
 private void students(String q)throws Exception{table(new String[]{"ID","Name","Email"},repo.search(q).stream().map(s->new String[]{Long.toString(s.id()),s.name(),s.email()}).toList());}
 public static void main(String[] args)throws Exception{
 if(args.length==3&&args[0].equals("create-user")){var console=System.console();if(console==null)throw new IllegalStateException("Run with an interactive terminal");char[] p=console.readPassword("Password: ");try{Repository.createUser(args[1],p,Repository.Role.valueOf(args[2]));}finally{Arrays.fill(p,'\0');}return;}
 SwingUtilities.invokeLater(()->{var user=new JTextField();var pass=new JPasswordField();Object[] fields={"Username",user,"Password",pass};if(JOptionPane.showConfirmDialog(null,fields,"Sign in",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;char[] p=pass.getPassword();try{var role=Repository.login(user.getText(),p);if(role==null)JOptionPane.showMessageDialog(null,"Invalid credentials");else new App(role);}catch(Exception e){JOptionPane.showMessageDialog(null,"Login failed. Check database configuration.");}finally{Arrays.fill(p,'\0');pass.setText("");}});
 }
}
