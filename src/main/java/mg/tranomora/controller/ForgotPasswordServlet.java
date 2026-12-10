package mg.tranomora.controller;
import mg.tranomora.util.EmailUtil;
import mg.tranomora.util.*;

import mg.tranomora.model.*;
import mg.tranomora.dao.*;
import mg.tranomora.exception.UtilisateurException;

import java.security.MessageDigest;
import java.security.SecureRandom;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/ForgotPasswordServlet")
public class ForgotPasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final SecureRandom RANDOM= new SecureRandom();
  
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email= request.getParameter("email");
		
		Utilisateur u = new Utilisateur();
		String code =String.valueOf(1000 + RANDOM.nextInt(10000));		
		
		try {
		    try {
			    u.setEmail(email);
                String sujet = "Réinitialisation de votre mot de passe , Mora trano";
                String contenu =
                        "Mora Trano ,\n\n"
                        + "Voici votre code de vérification : " + code + "\n\n"
                        + "Ce code expire dans 10 minutes.\n"
                        + "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.";
                
                // On envoie le code vers email
                EmailUtil.envoyerEmail(code, sujet, contenu);
                
                
                
                byte[] empreinte = MessageDigest.getInstance("SHA-256")        // 2. Calculer l'empreinte SHA-256
                        .digest(code.getBytes("UTF-8"));
                StringBuilder codeHash = new StringBuilder();                  // 3. Convertir l'empreinte en hexadécimal
                for (byte b : empreinte) {
                    codeHash.append(String.format("%02x", b));
                }
                
                
                System.out.println("CODE : " + code + "  CodeHash : " + codeHash);
                
                
                
                
                HttpSession session = request.getSession(true);
                            session.setAttribute("resetEmail", email);
                            session.setAttribute("resetCodeHash", codeHash.toString());
                            session.setAttribute("resetCodeExpiresAt", System.currentTimeMillis() + 10 * 60 * 1000);  //retourne le temps actuel en millisecondes depuis le 1er janvier 1970 à minuit UTC.
                            session.setAttribute("resetAttempts", 0); 
                            
                request.setAttribute("message","Un code de vérification a été envoyé à votre adresse email.");
                request.getRequestDispatcher("verification.jsp").forward(request, response);
                

                     } catch (UtilisateurException e) {
                    request.setAttribute("erreur", e);
                    request.getRequestDispatcher("forgotPassword.jsp").forward(request, response);
                  }
            }catch(Exception e) {

                getServletContext().log("Erreur pendant la récupération du mot de passe", e);
                request.setAttribute("erreur", "Erreur : " + e);
                request.getRequestDispatcher("forgotpassword.jsp").forward(request, response);
            }
	}
	}
