package mg.tranomora.dao;
import mg.tranomora.model.Utilisateur;
import mg.tranomora.util.PasswordUtil;
import mg.tranomora.exception.UtilisateurException;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import mg.tranomora.config.DBConnection;

public class UtilisateurDAO {
	
	public static List<Utilisateur> afficherUtilisateur() throws UtilisateurException {
		
	   String   sql = "SELECT*FROM utilisateur ORDER BY date_creation DESC ";
	   List<Utilisateur> users = new ArrayList<>();
	   
	   try(Connection con = DBConnection.getConnexion();
		   PreparedStatement ps = con.prepareStatement(sql)){
		   ResultSet  resultat=ps.executeQuery();
		   
		   while(resultat.next()) {   
			     
			     Utilisateur u = new Utilisateur();
			     try {
			     u.setIdUtilisateur(resultat.getInt("id_utilisateur"));
			     u.setNom(resultat.getString("nom"));
			     u.setEmail(resultat.getString("email"));
			     u.setTel(resultat.getString("tel"));
			     u.setRole(resultat.getString("role"));
			     u.setStatut(resultat.getString("statut"));
			     u.setDate_creation(resultat.getDate("date_creation"));
			     u.setMotdepasshash(resultat.getString("mot_de_passe_hash"));
			     }catch(UtilisateurException e){
			    	 System.out.print(e); }
			     
			     users.add(u);
			 
		      }
		    }catch(SQLException e){
		    	System.out.println(e);
		    }
	   
	return users;

     }
	public static Utilisateur afficherUtilisateurByID(int id){
		
		String sql = "SELECT id_utilisateur, nom, email, mot_de_passe_hash, role, statut, date_creation FROM utilisateur WHERE id_utilisateur=?";
		Utilisateur u = new Utilisateur(); 
		
		try(Connection con = DBConnection.getConnexion();
				   PreparedStatement ps = con.prepareStatement(sql)){
			                            
			                         ps.setInt(1, id);
			                       
				   ResultSet  resultat=ps.executeQuery();
				                
				               
				   
				   while(resultat.next()) {   
					     
					     try {
					     u.setIdUtilisateur(resultat.getInt("id_utilisateur"));
					     u.setNom(resultat.getString("nom"));
					     u.setEmail(resultat.getString("email"));
					     u.setMotdepasshash(resultat.getString("mot_de_passe_hash"));
					     }catch(UtilisateurException e){
					    	 System.out.print(e); }
					     
				      }
				    }catch(SQLException e){
				    	System.out.println(e);
				    }
		return u;
		
	}
	
	public static Utilisateur afficherUtilisateurByEmail(String email) {

	    String sql = "SELECT id_utilisateur, nom, email, mot_de_passe_hash, role, statut, date_creation, tel "
	               + "FROM utilisateur WHERE email = ?";

	    Utilisateur u = null;

	    try (Connection con = DBConnection.getConnexion();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setString(1, email);

	        ResultSet resultat = ps.executeQuery();

	        if (resultat.next()) {

	            u = new Utilisateur();

	            try {
	                u.setIdUtilisateur(resultat.getInt("id_utilisateur"));
	                u.setNom(resultat.getString("nom"));
	                u.setEmail(resultat.getString("email"));
	                u.setMotdepasshash(resultat.getString("mot_de_passe_hash"));
	            } catch (UtilisateurException e) {
	                System.out.println("Erreur utilisateur : " + e.getMessage());
	                return null;
	            }

	            u.setRole(resultat.getString("role"));
	            u.setStatut(resultat.getString("statut"));
	            u.setDate_creation(resultat.getDate("date_creation"));
	            u.setTel(resultat.getString("tel"));
	        }

	    } catch (SQLException e) {
	        System.out.println("Erreur SQL : " + e.getMessage());
	    }

	    return u;
	}
	
	public static boolean updateUtlisateurByID(int id, String motdepasshash){
		boolean check = false;
		String sql = "UPDATE utilisateur SET mot_de_passe_hash= ? WHERE id_utilisateur= ?";
		
		try(Connection con = DBConnection.getConnexion();
			PreparedStatement ps = con.prepareStatement(sql)){
			
			ps.setString(1, motdepasshash);
			ps.setInt(2, id);
			
			int result = ps.executeUpdate();
			
			if(result > 0){
				 check = true;
			}else {
				 check = false;
			}	
			
		}catch(SQLException e) {
			System.out.println(e);
		}
		return check;
	}
	public static boolean updateUtlisateurByEmail(String email , String motdepasshash){
		boolean check = false;
		String sql = "UPDATE utilisateur SET mot_de_passe_hash= ? WHERE email= ?";
		
		try(Connection con = DBConnection.getConnexion();
			PreparedStatement ps = con.prepareStatement(sql)){
			
			ps.setString(1, motdepasshash);
			ps.setString(2, email);
			
			int result = ps.executeUpdate();
			
			if(result > 0){
				 check = true;
			}else {
				 check = false;
			}	
			
		}catch(SQLException e) {
			System.out.println(e);
		}
		return check;
	}
	public static boolean deleteUtilisateurByID(int id){
		boolean check = false;
		String sql = "DELETE FROM  utilisateur WHERE id_utilisateur= ?";
		
		try(Connection con = DBConnection.getConnexion();
			PreparedStatement ps = con.prepareStatement(sql)){
			
			ps.setInt(1, id);
			
			int result = ps.executeUpdate();
			
			if(result > 0){
				 check = true;
			}else {
				 check = false;
			}	
			
		}catch(SQLException e) {
			System.out.println(e);
		}
		return check;
	}
	public static boolean emailExiste(String email) {
	    String sql = "SELECT id_utilisateur FROM utilisateur WHERE email = ?";

	    try (Connection con = DBConnection.getConnexion();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setString(1, email);

	        try (ResultSet rs = ps.executeQuery()) {
	            return rs.next();
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}

	public static boolean addUtilisateur(String email, String tel, String mot_de_passe_hash) {

	    String sqlUtilisateur =
	        "INSERT INTO utilisateur (email, tel, mot_de_passe_hash, role) "
	        + "VALUES (?, ?, ?, 'UTILISATEUR')";

	    String sqlClient =
	        "INSERT INTO client (id_utilisateur, nom, email, tel) "
	        + "VALUES (?, NULL, ?, ?)";

	    try (Connection con = DBConnection.getConnexion()) {

	        con.setAutoCommit(false);

	        try {
	            int idUtilisateur;

	            // 1. Création du compte utilisateur
	            try (PreparedStatement ps = con.prepareStatement(
	                    sqlUtilisateur, Statement.RETURN_GENERATED_KEYS)) {

	                ps.setString(1, email);
	                ps.setString(2, tel);
	                ps.setString(3, mot_de_passe_hash);

	                int resultat = ps.executeUpdate();

	                if (resultat == 0) {
	                    con.rollback();
	                    return false;
	                }

	                try (ResultSet rs = ps.getGeneratedKeys()) {
	                    if (!rs.next()) {
	                        throw new SQLException(
	                            "Impossible de récupérer l'identifiant utilisateur."
	                        );
	                    }

	                    idUtilisateur = rs.getInt(1);
	                }
	            }

	            // 2. Création du profil client lié au compte
	            try (PreparedStatement ps = con.prepareStatement(sqlClient)) {

	                ps.setInt(1, idUtilisateur);
	                ps.setString(2, email);
	                ps.setString(3, tel);

	                ps.executeUpdate();
	            }

	            // 3. Validation des deux insertions
	            con.commit();
	            return true;

	        } catch (SQLException e) {
	            con.rollback();
	            e.printStackTrace();
	            return false;

	        } finally {
	            con.setAutoCommit(true);
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	public static boolean updateUtlisateurByIdStatut(int id, String statut){
		boolean check = false;
		String sql = "UPDATE utilisateur SET statut= ? WHERE id_utilisateur= ?";
		
		try(Connection con = DBConnection.getConnexion();
			PreparedStatement ps = con.prepareStatement(sql)){
			
			ps.setString(1, statut);
			ps.setInt(2, id);
			
			int result = ps.executeUpdate();
			
			if(result > 0){
				 check = true;
			}else {
				 check = false;
			}	
			
		}catch(SQLException e) {
			System.out.println(e);
		}
		return check;
	}
}
