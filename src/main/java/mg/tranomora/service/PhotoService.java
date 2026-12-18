package mg.tranomora.service;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.PhotoDAO;
import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Photo;
import mg.tranomora.model.Maison;

public class PhotoService {

    private MaisonDAO maisonDAO;

    public PhotoService() {
        maisonDAO = new MaisonDAO();
    }

    // AFFICHER TOUS LES PHOTOS
    public List<Photo> listerToutesLesPhotos() throws SQLException {
        return PhotoDAO.listerTousMaison();
    }

    // AFFICHER TOUS LES PHOTOS D'UNE MAISON
    public List<Photo> listerPhotosParMaison(int idMaison)
            throws SQLException {

        return PhotoDAO.listerParMaison(idMaison);
    }

    // CHERCHER UNE PHOTO PAR SON IDENTIFIANT
    public Photo trouverPhotoParId(int idPhoto) throws SQLException {

        if (idPhoto <= 0) {
            throw new IllegalArgumentException("Identifiant photo invalide.");
        }

        return PhotoDAO.listerPhotoMaison(idPhoto);
    }

    // AJOUTER UNE PHOTO A UNE MAISON
    public boolean ajouterPhoto(int idMaison, String publicId,
                                String urlPhoto, int ordre,
                                boolean estPrincipale)
                                throws SQLException {

        if (idMaison <= 0) {
            throw new IllegalArgumentException("Maison invalide.");
        }

        Maison maison = maisonDAO.trouverParId(idMaison);

        if (maison == null) {
            throw new IllegalArgumentException("Cette maison n'existe pas.");
        }

        if (urlPhoto == null || urlPhoto.trim().isEmpty()) {
            throw new IllegalArgumentException("L'URL de la photo est obligatoire.");
        }

        if (ordre < 0) {
            throw new IllegalArgumentException("L'ordre ne peut pas être négatif.");
        }

        return PhotoDAO.enregistrerPhoto(
            idMaison, publicId, urlPhoto, ordre, estPrincipale
        );
    }

    // MODIFIER UNE PHOTO D'UNE  MAISON
    public boolean modifierPhoto(
            int idPhoto,
            int idMaison,
            String publicId,
            String urlPhoto,
            int ordre,
            boolean estPrincipale) throws SQLException {

        if (idPhoto <= 0 || idMaison <= 0) {
            return false;
        }

        if (urlPhoto == null || urlPhoto.trim().isEmpty()) {
            return false;
        }

        if (ordre < 0) {
            return false;
        }

        Maison maison = maisonDAO.trouverParId(idMaison);

        if (maison == null) {
            return false;
        }

        return PhotoDAO.updatePhotoById(
							            idPhoto,
							            idMaison,
							            publicId,
							            urlPhoto,
							            ordre,
							            estPrincipale
							        );
    }

    // SUPPRIMER UNE PHOTO
    public boolean supprimerPhoto(int idPhoto) throws SQLException {

        if (idPhoto <= 0) {
            throw new IllegalArgumentException("Identifiant photo invalide.");
        }

        return PhotoDAO.supprimerPhotoById(idPhoto);
    }
}