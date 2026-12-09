package mg.tranomora.model;
import mg.tranomora.exception.UtilisateurException;
import java.sql.Date;

public class Utilisateur {
	private  int id_utilisateur;
	private  String nom;
	private  String email;
	private  String tel;
	private  String mot_de_pass;
	private  String mot_de_pass_hash;
	private  String statut;
	private  Date date_creation;
	private String role;
	
	
	public Utilisateur() {}
	
	public void setIdUtilisateur(int id) {
		this.id_utilisateur=id;
	}
	public void setNom (String nom)  {
		this.nom=nom;
	}
	public void setEmail(String email)throws UtilisateurException{
		
		if(email == null || email.trim().isEmpty() || !email.contains("@gmail.com")) {
			throw new UtilisateurException("Erreur, Email doit contenir '@gmail.com'\n");
		}else {
		    this.email=email;
		}
		
	}
	
	public void setMotdepasshash(String motdepasshash)throws UtilisateurException{
		
		if ( motdepasshash.trim() == null ){
			throw new UtilisateurException("Erreur1, le mot de pass cripter est null");
		}else{
			this.mot_de_pass_hash=motdepasshash;
		}
		
	}
	public void setStatut(String statut){
		this.statut=statut;
	}
	
	public void setDate_creation(Date datecreation){
		this.date_creation=datecreation;
	}

	public void setMotdepass(String motdepass) throws UtilisateurException {
		if (motdepass == null || motdepass.length() < 8){
			throw new UtilisateurException("Erreur, mot de pass doit au moin 8 character \n");
			
		}else {
			this.mot_de_pass=motdepass;
		}	
		
	}
	
	public void setTel(String tel) {
		this.tel=tel;
	}
	
	public int getIdUtilisateur(){
		return id_utilisateur;
	}
	public String getNom(){
		return nom;
	}
	public String getEmail(){
		return email;
	}
	public String getMotdepasshash(){
		return mot_de_pass_hash;
	}
	
	public Date getDateCreation(){
		return date_creation;
	}
    public String getMotdepass(){
    	return mot_de_pass;
    }
    
    public String getTel(){
    	return tel;
    }
    
    public String getStatut(){
		return statut;
	}
    public void setRole(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
	
}
