package mg.tranomora.dao;
import mg.tranomora.exception.PhotoException;

import mg.tranomora.config.DBConnection;
import mg.tranomora.model.Photo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class PhotoDAO {
	public static Photo listerPhotoMaison(int id_photo) throws SQLException {

	    Photo photo = null;

	    String sql = "SELECT * FROM photo WHERE id_photo = ?";

	    try (Connection con = DBConnection.getConnexion();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setInt(1, id_photo);

	        try (ResultSet rs = ps.executeQuery()) {

	            if (rs.next()) {

	                photo = new Photo();

	                try {
	                    photo.setIdPhoto(rs.getInt("id_photo"));
	                    photo.setIdMaison(rs.getInt("id_maison"));
	                    photo.setPublicId(rs.getString("public_id"));
	                    photo.setUrlPhoto(rs.getString("url_photo"));
	                    photo.setOrdre(rs.getInt("ordre"));
	                    photo.setEstPrincipale(rs.getBoolean("est_principale"));

	                } catch (PhotoException e) {
	                    e.printStackTrace();
	                }
	            }
	        }
	    }

	    return photo;
	}
	public static boolean updatePhotoById(
									        int id_photo,
									        int id_maison,
									        String public_id,
									        String url_photo,
									        int ordre,
									        boolean est_principale) throws SQLException {

	    String sql = "UPDATE photo SET id_maison = ?, public_id = ?, "
	               + "url_photo = ?, ordre = ?, est_principale = ? "
	               + "WHERE id_photo = ?";

	    try (Connection con = DBConnection.getConnexion();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setInt(1, id_maison);
	        ps.setString(2, public_id);
	        ps.setString(3, url_photo);
	        ps.setInt(4, ordre);
	        ps.setBoolean(5, est_principale);
	        ps.setInt(6, id_photo);

	        return ps.executeUpdate() > 0;
	    }
	}
    
	public static List<Photo> listerTousMaison() throws SQLException {

	    List<Photo> photos = new ArrayList<>();

	    String sql = """
	        SELECT
	            p.id_photo,
	            p.id_maison,
	            p.public_id,
	            p.url_photo,
	            p.ordre,
	            p.est_principale,
	            m.titre AS titre_maison

	        FROM photo p

	        LEFT JOIN maison m
	            ON p.id_maison = m.id_maison

	        ORDER BY p.id_photo DESC
	    """;

	    try (Connection con = DBConnection.getConnexion();
	         PreparedStatement ps = con.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {

	            Photo photo = new Photo();

	            try {
	                photo.setIdPhoto(rs.getInt("id_photo"));
	                photo.setIdMaison(rs.getInt("id_maison"));
	                photo.setPublicId(rs.getString("public_id"));
	                photo.setUrlPhoto(rs.getString("url_photo"));
	                photo.setOrdre(rs.getInt("ordre"));
	                photo.setEstPrincipale(rs.getBoolean("est_principale"));

	            } catch (PhotoException e) {
	                e.printStackTrace();
	            }

	            photo.setTitreMaison(rs.getString("titre_maison"));

	            photos.add(photo);
	        }
	    }

	    return photos;
	}
    
public static boolean supprimerPhotoById(int id_photo) throws SQLException{
    	
    	boolean check = false;
    	String sql = "DELETE FROM photo WHERE id_photo=?";
    	try(Connection con=DBConnection.getConnexion();
    			PreparedStatement ps = con.prepareStatement(sql)){
    		
    		ps.setInt(1,  id_photo);
    		int result  = ps.executeUpdate();
    		
    		if(result >0) {
    			check = true;
    		}else {
    			check = false;
    		}
    	}
    	return check;
    }

public static boolean enregistrerPhoto(
        int idMaison,
        String publicId,
        String urlPhoto,
        int ordre,
        boolean estPrincipale
) throws SQLException {

    String sql = """
        INSERT INTO photo
        (id_maison, public_id, url_photo, ordre, est_principale)
        VALUES (?, ?, ?, ?, ?)
    """;

    try (Connection con = DBConnection.getConnexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, idMaison);
        ps.setString(2, publicId);
        ps.setString(3, urlPhoto);
        ps.setInt(4, ordre);
        ps.setBoolean(5, estPrincipale);

        return ps.executeUpdate() > 0;
    }
}
public static String remplacerPhotoPrincipale(
        int idMaison,
        String publicId,
        String urlPhoto ) throws SQLException {

    String ancienPublicId = null;

    String sqlRecherche = """
        SELECT id_photo, public_id
        FROM photo
        WHERE id_maison = ? AND est_principale = TRUE
        LIMIT 1
        FOR UPDATE
    """;

    String sqlDesactiver = """
        UPDATE photo
        SET est_principale = FALSE
        WHERE id_maison = ?
    """;

    String sqlModifier = """
        UPDATE photo
        SET public_id = ?, url_photo = ?, est_principale = TRUE
        WHERE id_photo = ?
    """;

    String sqlAjouter = """
        INSERT INTO photo
        (id_maison, public_id, url_photo, ordre, est_principale)
        VALUES (?, ?, ?, 1, TRUE)
    """;

    try (Connection con = DBConnection.getConnexion()) {

        con.setAutoCommit(false);
        
        //On cherche le photo s'il existe , negatif s'il est vide
        try {
            int idPhoto = -1;

            try (PreparedStatement ps = con.prepareStatement(sqlRecherche)) {
                ps.setInt(1, idMaison);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idPhoto = rs.getInt("id_photo");
                        ancienPublicId = rs.getString("public_id");
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlDesactiver)) {
                ps.setInt(1, idMaison);
                ps.executeUpdate();
            }
           
            // Si la photo exite on modifie
            if (idPhoto > 0) {

                try (PreparedStatement ps = con.prepareStatement(sqlModifier)) {
                    ps.setString(1, publicId);
                    ps.setString(2, urlPhoto);
                    ps.setInt(3, idPhoto);
                    ps.executeUpdate();
                }

            } else {

                try (PreparedStatement ps = con.prepareStatement(sqlAjouter)) {
                    ps.setInt(1, idMaison);
                    ps.setString(2, publicId);
                    ps.setString(3, urlPhoto);
                    ps.executeUpdate();
                }
            }

            con.commit();

        } catch (SQLException e) {
            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }

    return ancienPublicId;
  }   
}