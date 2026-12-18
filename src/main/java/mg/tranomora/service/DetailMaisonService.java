package mg.tranomora.service;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.dao.PhotoDAO;
import mg.tranomora.model.Maison;
import mg.tranomora.model.Photo;

public class DetailMaisonService {

    private MaisonDAO maisonDAO;
    private PhotoDAO photoDAO;

    public DetailMaisonService() {
        maisonDAO = new MaisonDAO();
        photoDAO = new PhotoDAO();
    }

    // RECUPERER UNE MAISON PAR SON IDENTIFIANT
    public Maison trouverMaisonParId(int id) throws SQLException {
        return maisonDAO.trouverParId(id);
    }

    // RECUPERER LES PHOTOS DES MAISONS
    public List<Photo> listerPhotosParMaison(int id) throws SQLException {
        return photoDAO.listerParMaison(id);
    }
}