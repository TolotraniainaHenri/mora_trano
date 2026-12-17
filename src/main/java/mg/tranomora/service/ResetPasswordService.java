package mg.tranomora.service;

import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.util.PasswordUtil;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class ResetPasswordService {

    private static final int MAX_TENTATIVES = 5;

    /**
     * Vérifie le code et modifie le mot de passe.
     *
     * @return true si le mot de passe a été modifié,
     *         false si le code est incorrect.
     */
    public boolean reinitialiserMotDePasse(
            String email,
            String hashAttendu,
            Long expiration,
            int tentatives,
            String code,
            String nouveauMotDePasse,
            String confirmation) throws Exception {

       
        if (email == null || hashAttendu == null || expiration == null) {
            throw new IllegalArgumentException(
                    "Demande de réinitialisation invalide."
            );
        }

        // Verification d'expiration
        if (System.currentTimeMillis() > expiration) {
            throw new IllegalArgumentException(
                    "Le code a expiré. Veuillez en demander un nouveau."
            );
        }

        // Verification de nbr de tentative
        if (tentatives >= MAX_TENTATIVES) {
            throw new IllegalArgumentException(
                    "Trop de tentatives. Veuillez demander un nouveau code."
            );
        }

        // Verification du code champ
        if (code == null || code.trim().isEmpty()
                || nouveauMotDePasse == null
                || confirmation == null
                || nouveauMotDePasse.isEmpty()
                || confirmation.isEmpty()) {

            throw new IllegalArgumentException(
                    "Veuillez remplir tous les champs."
            );
        }

        // Verification de deux mot de pass
        if (!nouveauMotDePasse.equals(confirmation)) {
            throw new IllegalArgumentException(
                    "Les deux mots de passe ne correspondent pas."
            );
        }

        // Verification de longeur
        if (nouveauMotDePasse.length() < 8) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }

        // Calcul du hash du code saisi
        byte[] empreinte = MessageDigest.getInstance("SHA-256")
                .digest(code.trim().getBytes(StandardCharsets.UTF_8));
        StringBuilder hashSaisi = new StringBuilder();

        for (byte b : empreinte) {
            hashSaisi.append(String.format("%02x", b & 0xff));
        }

        // Comparaison sécurisée des empreintes
        boolean codeValide = MessageDigest.isEqual(
                hashSaisi.toString().getBytes(StandardCharsets.UTF_8),
                hashAttendu.getBytes(StandardCharsets.UTF_8)
        );

        if (!codeValide) {
            return false;
        }

        // Hachage du nouveau mot de passe
        String nouveauHash =  PasswordUtil.hashMotdepass(nouveauMotDePasse);
              
        // Mise à jour dans la base de données
        boolean modifie = UtilisateurDAO.updateUtlisateurByEmail(email, nouveauHash);
                                      
        if (!modifie) {
            throw new IllegalArgumentException( "Compte introuvable." );                              
        }

        return true;
    }
}