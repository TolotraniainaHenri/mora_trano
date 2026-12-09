package mg.tranomora.test;
import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.exception.UtilisateurException;
import java.util.List;
import mg.tranomora.model.Utilisateur;

public class TestDB {
public static void main(String[] args ) {
	
	try {
	List<Utilisateur> users = UtilisateurDAO.afficherUtilisateur();
	//boolean addUser = UtilisateurDAO.addUtilisateur("koto@gmail.com","0340000000","kotohash123444");
	boolean statut = UtilisateurDAO.updateUtlisateurByIdStatut(1, "NONACTIVE");
	Utilisateur teste = UtilisateurDAO.afficherUtilisateurByEmail("teste@gmail.com");
	
	
	
	Utilisateur user = UtilisateurDAO.afficherUtilisateurByID(1);
	boolean update = UtilisateurDAO.updateUtlisateurByID(1, "updatehash-1234");
    boolean delete = UtilisateurDAO.deleteUtilisateurByID(3);
    
    
    System.out.println(" ====== TEST BY EMAIL  ====== ");
	System.out.println("tese email : " + teste.getMotdepasshash());
	System.out.println("tese email : " + teste.getEmail());
	System.out.println(" ===============================  \n");
    
    System.out.println(" ====== Add utilisateur  ====== ");
	//System.out.println("Add utilisateur: " + addUser);
	System.out.println(" ===============================  \n");
	
	System.out.println(" ====== Add utilisateur byIDStatus  ====== ");
	System.out.println("Add utilisateur: " + statut);
	System.out.println(" ===============================  \n");
	
	System.out.println(" ============= Afficahge Tous les utilisateurs  ======\n");
	for(Utilisateur u : users) {
		System.out.println(u.getIdUtilisateur());
		System.out.println(u.getNom());
		System.out.println(u.getEmail());
		System.out.println(u.getMotdepasshash());
		System.out.println(u.getTel());
		System.out.println(u.getRole());
		System.out.println(u.getDateCreation());
		
	}
	
	System.out.println(" ====== Affficher utilisateur by id ====== ");
	System.out.println(user.getIdUtilisateur());
	System.out.println(user.getNom());
	System.out.println(user.getEmail());
	System.out.println(user.getMotdepasshash());
	
	System.out.println("==== Teste update ==== ");
	System.out.println("Utilisateur update : "+ update);
	
	System.out.println("====== Test supprime === ");
	System.out.println("Utilisateut delete :" + delete);
	
	
	
	}catch(UtilisateurException e) {
		
	}
	
  }
}
