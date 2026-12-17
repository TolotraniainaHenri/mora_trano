package mg.tranomora.service;

import java.util.List;

import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.model.Utilisateur;
import mg.tranomora.exception.UtilisateurException;

public class AdminUtilisateurService {

    // AFFICHER TOUS LES UTILISATEURS
    public List<Utilisateur> afficherUtilisateurs()
            throws UtilisateurException {

        return UtilisateurDAO.afficherUtilisateur();
    }
}