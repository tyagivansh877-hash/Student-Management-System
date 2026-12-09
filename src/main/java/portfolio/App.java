package portfolio;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
public final class App {
 private final Repository repo;
 private final JFrame frame=new JFrame("Academic Studio | Student Management");
 private final DefaultTableModel model=new DefaultTableModel(){public boolean isCellEditable(int r,int c){return false;}};
 private final JLabel status=new JLabel("Ready");
 private final JPanel actions=new JPanel(new GridLayout(0,1,6,6));
 private final JPanel center=new JPanel(new BorderLayout());
 private final JTable table=new JTable(model);
 private final JScrollPane scroll=new JScrollPane(table);
 private boolean busy;
 private App(Repository.Role role){
  repo=new Repository(role);frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setSize(1150,720);frame.setMinimumSize(new Dimension(900,600));
  var header=new JLabel("  Academic Studio  |  "+role);header.setOpaque(true);header.setBackground(new Color(15,23,42));header.setForeground(Color.WHITE);header.setFont(new Font("SansSerif",Font.BOLD,22));header.setPreferredSize(new Dimension(100,64));frame.add(header,BorderLayout.NORTH);
  actions.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));var side=new JPanel(new BorderLayout());side.add(actions,BorderLayout.NORTH);frame.add(side,BorderLayout.WEST);frame.add(center);frame.add(status,BorderLayout.SOUTH);
  table.setRowHeight(30);table.setAutoCreateRowSorter(true);table.setFillsViewportHeight(true);
  button("Dashboard",this::dashboard);
  button("Students",()->students(""));
  button("Search",()->students(ask("Name or email")));
  button("Courses",this::courses);
  button("Reports",()->work(repo::report,rows->showTable(new String[]{"ID","Name","Course","Marks","Attendance %","Credits"},rows)));
  button("GPA",()->{long id=id("Student ID");work(()->{var rows=repo.report().stream().filter(r->r[0].equals(Long.toString(id))&&!r[3].isEmpty()).toList();return Academics.gpa(rows.stream().mapToDouble(r->Double.parseDouble(r[3])).toArray(),rows.stream().mapToInt(r->Integer.parseInt(r[5])).toArray());},v->status.setText(String.format("GPA: %.2f",v)));});
  button("Export CSV",()->{var chooser=new JFileChooser();if(chooser.showSaveDialog(frame)!=JFileChooser.APPROVE_OPTION)return;var path=chooser.getSelectedFile().toPath();work(()->{var lines=new ArrayList<String>();lines.add("id,name,course,marks,attendance,credits");for(var row:repo.report())lines.add(String.join(",",Arrays.stream(row).map(Academics::csv).toList()));Files.write(path,lines,StandardOpenOption.CREATE_NEW);return "Exported";},status::setText);});
  if(role==Repository.Role.ADMIN){
   button("Add student",()->{var s=new Student(0,ask("Name"),ask("Email"));change(()->repo.save(s),()->students(""));});
   button("Edit student",()->{var s=new Student(id("Student ID"),ask("Name"),ask("Email"));change(()->repo.save(s),()->students(""));});
   button("Delete student",()->{long id=id("Student ID");if(confirm("Delete student and related records?"))change(()->repo.delete(id),()->students(""));});
   button("Add course",()->{String title=ask("Course title");int credits=Integer.parseInt(ask("Credits"));change(()->repo.course(title,credits),this::courses);});
   button("Edit course",()->{long id=id("Course ID");String title=ask("Course title");int credits=Integer.parseInt(ask("Credits"));change(()->repo.editCourse(id,title,credits),this::courses);});
   button("Delete course",()->{long id=id("Course ID");if(confirm("Delete course and related records?"))change(()->repo.deleteCourse(id),this::courses);});
   button("Enroll",()->{long s=id("Student ID"),c=id("Course ID");change(()->repo.enroll(s,c),this::dashboard);});
   button("Marks",()->{long s=id("Student ID"),c=id("Course ID");double m=Double.parseDouble(ask("Marks 0-100"));change(()->repo.marks(s,c,m),this::dashboard);});
   button("Attendance",()->{long s=id("Student ID"),c=id("Course ID");var date=java.time.LocalDate.parse(ask("Date YYYY-MM-DD"));String value=ask("Present? yes/no");if(!value.equalsIgnoreCase("yes")&&!value.equalsIgnoreCase("no"))throw new IllegalArgumentException("Enter yes or no");change(()->repo.attendance(s,c,date,value.equalsIgnoreCase("yes")),this::dashboard);});
  }
  frame.setLocationRelativeTo(null);frame.setVisible(true);dashboard();
 }
 @FunctionalInterface private interface Action{void run()throws Exception;}
 private boolean confirm(String s){return JOptionPane.showConfirmDialog(frame,s)==JOptionPane.YES_OPTION;}
 private void error(Throwable e){JOptionPane.showMessageDialog(frame,e instanceof IllegalArgumentException?e.getMessage():"Operation failed. Check database and input.","Error",JOptionPane.ERROR_MESSAGE);}
 private void button(String label,Action a){var b=new JButton(label);b.addActionListener(e->{try{a.run();}catch(java.util.concurrent.CancellationException ignored){}catch(Exception ex){error(ex);}});actions.add(b);}
 private String ask(String label){String s=JOptionPane.showInputDialog(frame,label);if(s==null)throw new java.util.concurrent.CancellationException();return s.strip();}
 private long id(String label){long id=Long.parseLong(ask(label));if(id<=0)throw new IllegalArgumentException("ID must be positive");return id;}
 private void setBusy(boolean value){busy=value;for(var c:actions.getComponents())c.setEnabled(!value);status.setText(value?"Working…":"Ready");}
 private <T> void work(Callable<T> task,Consumer<T> done){
  if(busy)return;setBusy(true);
  new SwingWorker<T,Void>(){protected T doInBackground()throws Exception{return task.call();}protected void done(){setBusy(false);try{done.accept(get());}catch(Exception e){error(e.getCause()==null?e:e.getCause());}}}.execute();
 }
 private void change(Action task,Runnable refresh){work(()->{task.run();return true;},v->refresh.run());}
 private void display(Component c){center.removeAll();center.add(c);center.revalidate();center.repaint();}
 private void showTable(String[] headers,java.util.List<String[]> rows){model.setDataVector(rows.toArray(String[][]::new),headers);display(scroll);status.setText(rows.size()+" records");}
 private void students(String q){work(()->repo.search(q).stream().map(s->new String[]{Long.toString(s.id()),s.name(),s.email()}).toList(),rows->showTable(new String[]{"ID","Name","Email"},rows));}
 private void courses(){work(repo::courses,rows->showTable(new String[]{"ID","Course","Credits"},rows));}
 private void dashboard(){work(()->Dashboard.summarize(repo.search("").size(),repo.courses().size(),repo.report()),m->display(new Dashboard(m)));}
 private static void login(LoginThrottle throttle){
  var user=new JTextField();var pass=new JPasswordField();Object[] fields={"Username",user,"Password",pass};
  if(!throttle.allowed()){JOptionPane.showMessageDialog(null,"Too many attempts. Wait 30 seconds.");var timer=new javax.swing.Timer(30000,e->login(throttle));timer.setRepeats(false);timer.start();return;}
  if(JOptionPane.showConfirmDialog(null,fields,"Sign in",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
  char[] p=pass.getPassword();String name=user.getText();pass.setText("");
  new SwingWorker<Repository.Role,Void>(){protected Repository.Role doInBackground()throws Exception{try{return Repository.login(name,p);}finally{Arrays.fill(p,'\0');}}protected void done(){try{var role=get();if(role==null){throttle.failed();JOptionPane.showMessageDialog(null,"Invalid credentials");login(throttle);}else{throttle.succeeded();new App(role);}}catch(Exception e){JOptionPane.showMessageDialog(null,"Login failed. Check database configuration.");}}}.execute();
 }
 public static void main(String[] args)throws Exception{
  if(args.length==3&&args[0].equals("create-user")){var console=System.console();if(console==null)throw new IllegalStateException("Run with an interactive terminal");char[] p=console.readPassword("Password: ");try{Repository.createUser(args[1],p,Repository.Role.valueOf(args[2]));}finally{Arrays.fill(p,'\0');}return;}
  SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");}catch(Exception ignored){}login(new LoginThrottle(java.time.Clock.systemUTC()));});
 }
}
