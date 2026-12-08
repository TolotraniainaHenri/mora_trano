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

    public static List<Photo> listerParMaison(int idMaison) throws SQLException {

        List<Photo> photos = new ArrayList<>();

        String sql = """
            SELECT
                id_photo,
                id_maison,
                public_id,
                url_photo,
                ordre,
                est_principale
            FROM photo
            WHERE id_maison = ?
            ORDER BY est_principale DESC, ordre ASC, id_photo ASC
        """;

        try (Connection connexion = DBConnection.getConnexion();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setInt(1, idMaison);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                	   Photo photo = new Photo();
                       try {
                        photo.setIdPhoto(rs.getInt("id_photo"));
                        photo.setIdMaison(rs.getInt("id_maison"));
                        photo.setPublicId(rs.getString("public_id"));
                        photo.setUrlPhoto(rs.getString("url_photo"));
                        photo.setOrdre(rs.getInt("ordre"));
                        photo.setEstPrincipale(
                            rs.getBoolean("est_principale")
                        );
                       }catch(PhotoException e) {
                    	   System.out.println(e);
                       }

                    photos.add(photo);
                }
            }
        }

        return photos;
    }
    public static boolean updatePhotoById(int id_photo, int id_maison,String url_photo,int ordre,boolean est_principale) throws SQLException{
    	
    	boolean check = false;
    	String sql = "UPDATE photo SET id_maison=? ,url_photo=?, ordre=?, est_principale=? WHERE id_photo=?";
    	try(Connection con=DBConnection.getConnexion();
    			PreparedStatement ps = con.prepareStatement(sql)){
    		ps.setInt(1, id_maison);
    		ps.setString(2, url_photo);
    		ps.setInt(3, ordre);
    		ps.setBoolean(4, est_principale);
    		ps.setInt(5,  id_photo);
    		int result  = ps.executeUpdate();
    		
    		if(result >0) {
    			check = true;
    		}else {
    			check = false;
    		}
    	}
    	return check;
    }
    
    public static List<Photo> listerTousMaison() throws SQLException {

        List<Photo> photos = new ArrayList<>();

        String sql = "SELECT*FROM photo";
                
           

        try (Connection connexion = DBConnection.getConnexion();
             PreparedStatement ps = connexion.prepareStatement(sql)) {


            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Photo photo = new Photo();
                   try {
                    photo.setIdPhoto(rs.getInt("id_photo"));
                    photo.setIdMaison(rs.getInt("id_maison"));
                    photo.setPublicId(rs.getString("public_id"));
                    photo.setUrlPhoto(rs.getString("url_photo"));
                    photo.setOrdre(rs.getInt("ordre"));
                    photo.setEstPrincipale(
                        rs.getBoolean("est_principale")
                    );
                   }catch(PhotoException e) {
                	   System.out.println(e);
                   }

                    photos.add(photo);
                }
            }
        }

        return photos;
    }
    public static Photo listerPhotoMaison(int id_photo) throws SQLException {

    	Photo photo = new Photo();

        String sql = "SELECT*FROM photo WHERE id_photo=?";            
           

        try (Connection connexion = DBConnection.getConnexion();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
                              ps.setInt(1, id_photo);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    
                   try {
                    photo.setIdPhoto(rs.getInt("id_photo"));
                    photo.setIdMaison(rs.getInt("id_maison"));
                    photo.setPublicId(rs.getString("public_id"));
                    photo.setUrlPhoto(rs.getString("url_photo"));
                    photo.setOrdre(rs.getInt("ordre"));
                    photo.setEstPrincipale(
                        rs.getBoolean("est_principale")
                    );
                   }catch(PhotoException e) {
                	   System.out.println(e);
                   }

                }
            }
        }

        return photo;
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
    
}