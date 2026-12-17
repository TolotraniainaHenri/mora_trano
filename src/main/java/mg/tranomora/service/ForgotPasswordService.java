package mg.tranomora.service;

import mg.tranomora.util.EmailUtil;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

public class ForgotPasswordService {

    private static final SecureRandom RANDOM = new SecureRandom();

    /*
     * Génère un code a 4 chiffres, envoie le code par email
     * et retourne son empreinte SHA-256.
     */
    public String envoyerCodeVerification(String email) throws Exception {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(  "Veuillez saisir votre adresse email.");
        }

        email = email.trim();

        // Generation d'un code a 4 chiffre
        String code =String.valueOf(1000 + RANDOM.nextInt(10000));	

        // Preparation de l' email 
        String sujet = "Réinitialisation de votre mot de passe - Mora Trano";

        String contenu =
                "Bonjour,\n\n"
                + "Voici votre code de vérification : " + code + "\n\n"
                + "Ce code expire dans 10 minutes.\n"
                + "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n"
                + "L'équipe Mora Trano.";

        // Envoi de l'email
        EmailUtil.envoyerEmail(email, sujet, contenu);

        // Calcul de l'empreinte SHA-256
        byte[] empreinte = MessageDigest.getInstance("SHA-256")
                .digest(code.getBytes(StandardCharsets.UTF_8));

        // Conversion en hexadécimal
        StringBuilder codeHash = new StringBuilder();

        for (byte b : empreinte) {
            codeHash.append(String.format("%02x", b & 0xff));
        }

        return codeHash.toString();
    }
}