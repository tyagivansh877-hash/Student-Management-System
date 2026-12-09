package portfolio;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public final class Security {
 private Security(){}
 private static byte[] derive(char[] password,byte[] salt) throws GeneralSecurityException {
  var spec=new PBEKeySpec(password,salt,600000,256);
  try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}finally{spec.clearPassword();}
 }
 public static String hash(char[] password) throws GeneralSecurityException {
  if(password.length<12) throw new IllegalArgumentException("Password must contain at least 12 characters");
  byte[] salt=new byte[16]; new SecureRandom().nextBytes(salt);
  return Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(password,salt));
 }
 public static boolean verify(char[] password,String stored) throws GeneralSecurityException {
  try {var parts=stored.split(":",-1); if(parts.length!=2)return false;
   return MessageDigest.isEqual(derive(password,Base64.getDecoder().decode(parts[0])),Base64.getDecoder().decode(parts[1]));
  }catch(IllegalArgumentException e){return false;}
 }
}
