package mg.tranomora.util;
import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
      
      public static String hashMotdepass(String pwd) {
    	  return BCrypt.hashpw(pwd,BCrypt.gensalt(12));
      }
      
      public static boolean checkpassword(String motdepass, String motdepasshash){
    	  try{
    		  
    	  if(motdepass == null || motdepasshash == null ) {
    		  return false;
    	   }
    	  return BCrypt.checkpw(motdepass,motdepasshash);
    	  
    	  }catch(IllegalArgumentException e){
    		return false;
    	  }
    	  
      }
}
