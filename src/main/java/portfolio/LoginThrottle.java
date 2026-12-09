package portfolio;
import java.time.Clock;
public final class LoginThrottle {
 private final Clock clock;private int failures;private long until;
 public LoginThrottle(Clock clock){this.clock=clock;}
 public boolean allowed(){if(until!=0&&clock.millis()>=until){until=0;failures=0;}return until==0;}
 public void failed(){if(++failures>=5)until=clock.millis()+30000;}
 public void succeeded(){failures=0;until=0;}
}
