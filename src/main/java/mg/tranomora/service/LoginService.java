package mg.tranomora.service;

import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.model.Utilisateur;
import mg.tranomora.util.PasswordUtil;
import mg.tranomora.exception.UtilisateurException;

public class LoginService {

    public Utilisateur authentifier(String email, String motDePasse)
            throws UtilisateurException {

        // Verification des champs
        if (email == null || email.trim().isEmpty()
                || motDePasse == null || motDePasse.trim().isEmpty()) {
            return null;
        }

        email = email.trim();

        // Recherche de l'utilisateur
        Utilisateur utilisateur = UtilisateurDAO.afficherUtilisateurByEmail(email);
            
        // Identifiants incorrects
        if (utilisateur == null) {
            return null;
        }
       // Verification du mot de passe
        boolean motDePasseCorrect = PasswordUtil.checkpassword(motDePasse, utilisateur.getMotdepasshash() );
                
        if (!motDePasseCorrect) {
            return null;
        }
        
        // Verification du statut
        if (!"ACTIF".equalsIgnoreCase(utilisateur.getStatut())) {
            throw new UtilisateurException("Votre compte n'est pas encore activé.");
        }

        return utilisateur;
    }
}