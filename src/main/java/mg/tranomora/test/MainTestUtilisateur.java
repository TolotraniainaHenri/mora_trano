package mg.tranomora.test;
import mg.tranomora.model.Utilisateur;
import mg.tranomora.exception.UtilisateurException;
import mg.tranomora.util.PasswordUtil;

public class MainTestUtilisateur {
	public static void main(String[] args){
		
		Utilisateur u = new Utilisateur();
		PasswordUtil p = new PasswordUtil();
		
		try {
		  u.setIdUtilisateur(0);
		  u.setNom("Henri");
		  u.setEmail("tolotrana@gmail.com");
		  u.setMotdepass("12345678");
		  u.setDate_creation("4dec2026");

		    System.out.println(u.getIdUtilisateur());
			System.out.println(u.getNom());
			System.out.println(u.getEmail());
			System.out.println(u.getMotdepass());
			
			
			
			String hash = p.hashMotdepass(u.getMotdepass());
			boolean check = p.checkpassword(u.getMotdepass(), hash );
			System.out.println("Hash : " + hash);
			System.out.println("Verification : " + check);
		  

		}catch(UtilisateurException e){
		   System.out.println(e);
		}
		
		
		
		
	}
}
