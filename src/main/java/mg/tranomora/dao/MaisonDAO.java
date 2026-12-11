package mg.tranomora.dao;


import mg.tranomora.config.DBConnection;
import mg.tranomora.model.Maison;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class MaisonDAO {
	 private static final String SQL_MAISONS_ACCUEIL =
		        "SELECT m.id_maison, m.titre, m.adress, m.ville, m.quartier, " +
		        "m.prix, m.devise, m.superficie, m.nb_chambres, m.description, m.status, " +
		        "m.latitude, m.longitude ," +  
		        "(SELECT p.url_photo FROM photo p " +
		        " WHERE p.id_maison = m.id_maison " +
		        " ORDER BY p.est_principale DESC, p.ordre ASC, p.id_photo ASC " +
		        " LIMIT 1) AS url_photo " +
		        "FROM maison m " +
		        "WHERE UPPER(m.status) = 'DISPONIBLE' " +
		        "ORDER BY m.date_creation DESC " +
		        "LIMIT 9";
	 
	 
	// Liste complet  des maisons pour l'administration
	 public List<Maison> listerToutesLesMaisons() throws SQLException {

	     List<Maison> maisons = new ArrayList<>();

	     String sql = """
	         SELECT
	             m.id_maison,
	             m.id_proprietaire,
	             m.titre,
	             m.adress,
	             m.ville,
	             m.quartier,
	             m.prix,
	             m.devise,
	             m.superficie,
	             m.nb_chambres,
	             m.description,
	             m.status,
	             m.latitude,
	             m.longitude,

	             p.nom AS nom_proprietaire,
	             p.email AS email_proprietaire,
	             p.tel AS tel_proprietaire,

	             (
	                 SELECT ph.url_photo
	                 FROM photo ph
	                 WHERE ph.id_maison = m.id_maison
	                 ORDER BY ph.est_principale DESC,
	                          ph.ordre ASC,
	                          ph.id_photo ASC
	                 LIMIT 1
	             ) AS url_photo

	         FROM maison m

	         LEFT JOIN proprietaire p
	             ON p.id_proprietaire = m.id_proprietaire

	         ORDER BY m.date_creation DESC
	     """;

	     try (Connection con = DBConnection.getConnexion();
	          PreparedStatement ps = con.prepareStatement(sql);
	          ResultSet rs = ps.executeQuery()) {

	         while (rs.next()) {

	             Maison maison = new Maison();

	             maison.setIdMaison(rs.getInt("id_maison"));

	             maison.setIdProprietaire(
	                 rs.getObject("id_proprietaire", Integer.class)
	             );

	             maison.setTitre(rs.getString("titre"));
	             maison.setAdresse(rs.getString("adress"));
	             maison.setVille(rs.getString("ville"));
	             maison.setQuartier(rs.getString("quartier"));

	             maison.setPrix(rs.getBigDecimal("prix"));
	             maison.setDevise(rs.getString("devise"));
	             maison.setSuperficie(rs.getBigDecimal("superficie"));

	             maison.setNbChambres(
	                 rs.getObject("nb_chambres", Integer.class)
	             );

	             maison.setDescription(rs.getString("description"));
	             maison.setStatus(rs.getString("status"));

	             maison.setLatitude(rs.getBigDecimal("latitude"));
	             maison.setLongitude(rs.getBigDecimal("longitude"));

	             maison.setUrlPhoto(rs.getString("url_photo"));

	             // Informations du propriétaire
	             maison.setNomProprietaire(
	                 rs.getString("nom_proprietaire")
	             );

	             maison.setEmailProprietaire(
	                 rs.getString("email_proprietaire")
	             );

	             maison.setTelProprietaire(
	                 rs.getString("tel_proprietaire")
	             );

	             maisons.add(maison);
	         }
	     }

	     return maisons;
	 }
	 public List<Maison> listerMaisonsAccueil() throws SQLException {
		 
		 List<Maison> maisons = new ArrayList<>();
		 
		 try( Connection con = DBConnection.getConnexion();
			  PreparedStatement ps = con.prepareStatement(SQL_MAISONS_ACCUEIL) ;
		      ResultSet resultat = ps.executeQuery()){
			 
			 while (resultat.next()) {
				 Maison maison = new Maison(); 
				 
				maison.setIdMaison(resultat.getInt("Id_maison"));
				maison.setTitre(resultat.getString("titre"));
                maison.setAdresse(resultat.getString("adress"));
                maison.setVille(resultat.getString("ville"));
                maison.setQuartier(resultat.getString("quartier"));
                maison.setPrix(resultat.getBigDecimal("prix"));
                maison.setDevise(resultat.getString("devise"));
                maison.setSuperficie(resultat.getBigDecimal("superficie"));
                maison.setLatitude(resultat.getBigDecimal("latitude"));
                maison.setLongitude(resultat.getBigDecimal("longitude"));
                
                int chambres = resultat.getInt("nb_chambres");
                maison.setNbChambres(
                    resultat.wasNull() ? null : chambres
                );
                maison.setDescription(resultat.getString("description"));
                maison.setStatus(resultat.getString("status"));
                maison.setUrlPhoto(resultat.getString("url_photo"));
                
                maisons.add(maison);
                
			 }
			 
		 }
		 
		 return maisons;
		 
		 
		 
	 }
	 public Maison trouverParId(int idMaison) throws SQLException {
		    String sql = """
		        SELECT
		            m.id_maison,
		            m.titre,
		            m.adress,
		            m.ville,
		            m.quartier,
		            m.prix,
		            m.devise,
		            m.superficie,
		            m.nb_chambres,
		            m.description,
		            
		            m.latitude,
                    m.longitude,
                    
		            m.status,
		            (
		                SELECT p.url_photo
		                FROM photo p
		                WHERE p.id_maison = m.id_maison
		                ORDER BY p.est_principale DESC, p.ordre ASC, p.id_photo ASC
		                LIMIT 1
		            ) AS url_photo
		        FROM maison m
		        WHERE m.id_maison = ?
		    """;

		    try (Connection connexion = DBConnection.getConnexion();
		         PreparedStatement ps = connexion.prepareStatement(sql)) {

		        ps.setInt(1, idMaison);

		        try (ResultSet rs = ps.executeQuery()) {
		            if (rs.next()) {
		                Maison maison = new Maison();
		                
		                maison.setLatitude(rs.getBigDecimal("latitude"));
		                maison.setLongitude(rs.getBigDecimal("longitude"));

		                maison.setIdMaison(rs.getInt("id_maison"));
		                maison.setTitre(rs.getString("titre"));
		                maison.setAdresse(rs.getString("adress"));
		                maison.setVille(rs.getString("ville"));
		                maison.setQuartier(rs.getString("quartier"));
		                maison.setPrix(rs.getBigDecimal("prix"));
		                maison.setDevise(rs.getString("devise"));
		                maison.setSuperficie(rs.getBigDecimal("superficie"));
		                maison.setNbChambres(rs.getObject("nb_chambres", Integer.class));
		                maison.setDescription(rs.getString("description"));
		                maison.setStatus(rs.getString("status"));
		                maison.setUrlPhoto(rs.getString("url_photo"));

		                return maison;
		            }
		        }
		    }

		    return null;
		}

}
