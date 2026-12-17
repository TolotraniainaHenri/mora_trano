package mg.tranomora.controller;

import mg.tranomora.service.ForgotPasswordService;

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
    private ForgotPasswordService forgotPasswordService;

    @Override
    public void init() {
        forgotPasswordService = new ForgotPasswordService();
    }

    @Override
    protected void doPost( HttpServletRequest request,HttpServletResponse response)
    		throws ServletException, IOException {
            
        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");

        try {

            // Appel du Service
            String codeHash = forgotPasswordService.envoyerCodeVerification(email);
                    
            // Gestion de la session
            HttpSession session = request.getSession(true);
            
            session.setAttribute("resetEmail", email.trim());
            session.setAttribute("resetCodeHash", codeHash);

            // Expiration apres 10 minutes
            session.setAttribute("resetCodeExpiresAt",System.currentTimeMillis() + 10 * 60 * 1000                   
            );
            
            // Initialisation du nombre de tentatives
            session.setAttribute("resetAttempts", 0);

            request.setAttribute(
                    "message",
                    "Un code de vérification a été envoyé à votre adresse email."
            );

            request.getRequestDispatcher("/verification.jsp")
                   .forward(request, response);

        } catch (IllegalArgumentException e) {

            request.setAttribute("erreur", e.getMessage());
            request.getRequestDispatcher("/forgotPassword.jsp").forward(request, response);
                  
        } catch (Exception e) {

            getServletContext().log("Erreur pendant la récupération du mot de passe",e);
            request.setAttribute(
                    "erreur",
                    "Une erreur est survenue lors de l'envoi du code. Veuillez réessayer."
            );      
            request.getRequestDispatcher("/forgotPassword.jsp")
                   .forward(request, response);
        }
    }
}