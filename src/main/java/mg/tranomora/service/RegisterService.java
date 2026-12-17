package mg.tranomora.service;

import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.util.PasswordUtil;
import mg.tranomora.exception.UtilisateurException;

public class RegisterService {

    public boolean inscrireUtilisateur( String email, String tel, String password,String confirmPassword)
    throws Exception {
            
        // Verification des champs
        if (email == null || email.trim().isEmpty()
                || tel == null || tel.trim().isEmpty()
                || password == null || password.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()) {

            throw new IllegalArgumentException("Veuillez remplir tous les champs.");           
        }

        email = email.trim();
        tel = tel.trim();

        // Verification de l'adresse email
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException( "Veuillez saisir une adresse email valide.");
         }

        // Verification de l'existence de l'email
        if (UtilisateurDAO.emailExiste(email)) {
            throw new UtilisateurException( "Cette adresse email existe déjà");
        }

        // Verification du mot de passe
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Vérifiez le mot de passe de confirmation !");         
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException( "Le mot de passe doit contenir au moins 8 caractères.");          
        }

        // Hachage du mot de passe
        String hashPassword = PasswordUtil.hashMotdepass(password);

        // Enregistrement utilisateur + client
        return UtilisateurDAO.addUtilisateur( email,tel, hashPassword             
        );
    }
}