package mg.tranomora.controller;

import java.io.IOException;

import mg.tranomora.service.ResetPasswordService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ResetPasswordServlet")
public class ResetPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int MAX_TENTATIVES = 5;

    private ResetPasswordService resetPasswordService;

    @Override
    public void init() {
        resetPasswordService = new ResetPasswordService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    		 throws ServletException, IOException {
           
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);

        // Verification de session 
        if (session == null || session.getAttribute("resetEmail") == null) {
                
            erreur(request, response, "/forgotPassword.jsp", "Session expirée. Veuillez demander un nouveau code.");                   
            return;
        }

        String email = (String) session.getAttribute("resetEmail");
        String hashAttendu = (String) session.getAttribute("resetCodeHash");                
        Long expiration = (Long) session.getAttribute("resetCodeExpiresAt");         
        Integer tentatives = (Integer) session.getAttribute("resetAttempts");
             

        if (tentatives == null) {
            tentatives = 0;
        }

        // Verification d'expiration
        if (expiration == null || System.currentTimeMillis() > expiration) {               
            nettoyer(session);
            erreur(request, response, "/forgotPassword.jsp",
                    "Le code a expiré. Veuillez en demander un nouveau.");
            return;
        }

        // Verification de nbr de tentative
        if (tentatives >= MAX_TENTATIVES) {

            nettoyer(session);
            erreur(request, response, "/forgotPassword.jsp",
                    "Trop de tentatives. Veuillez demander un nouveau code.");
            return;
        }

        // Recuperation des donnees de formulaire
        String code = request.getParameter("code");
        String nouveau = request.getParameter("newPassword");
        String confirmation = request.getParameter("confirmPassword");

        try {

            // Appel du Service
            boolean modifie =resetPasswordService.reinitialiserMotDePasse(
													                    email,
													                    hashAttendu,
													                    expiration,
													                    tentatives,
													                    code,
													                    nouveau,
													                    confirmation
													            );
                    

            // On compte si le code est incorect
            if (!modifie) {

               int nouvellesTentatives = tentatives + 1;
               session.setAttribute( "resetAttempts",   nouvellesTentatives);  
               
                if (nouvellesTentatives >= MAX_TENTATIVES) {

                    nettoyer(session);
                    erreur(request, response, "/forgotPassword.jsp",
                            "Trop de tentatives. Veuillez demander un nouveau code.");

                } else {

                    erreur(request, response, "/verification.jsp",
                    				"Code incorrect. Tentative "
                                    + nouvellesTentatives
                                    + " sur " + MAX_TENTATIVES + ".");
                }

                return;
            }

            // Réinitialisation réussie : suppression du code
            nettoyer(session);

            request.setAttribute(
                    "message",
                    "Mot de passe modifié avec succès. Vous pouvez vous connecter."
            );

            request.getRequestDispatcher("/login.jsp")
                   .forward(request, response);

        } catch (IllegalArgumentException e) {

            erreur(request, response, "/verification.jsp",
                    e.getMessage());

        } catch (Exception e) {

            getServletContext().log(
                    "Erreur pendant la réinitialisation du mot de passe",
                    e
            );

            erreur(request, response, "/verification.jsp",
                    "Une erreur est survenue. Veuillez réessayer.");
        }
    }

    // Suppression des données de réinitialisation
    private void nettoyer(HttpSession session) {

        session.removeAttribute("resetEmail");
        session.removeAttribute("resetCodeHash");
        session.removeAttribute("resetCodeExpiresAt");
        session.removeAttribute("resetAttempts");
    }

    // Affichage des messages
    private void erreur(
            HttpServletRequest request,
            HttpServletResponse response,
            String page,
            String message)
            throws ServletException, IOException {

        request.setAttribute("erreur", message);

        request.getRequestDispatcher(page)
               .forward(request, response);
    }
}