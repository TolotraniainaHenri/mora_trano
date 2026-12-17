package mg.tranomora.controller;

import mg.tranomora.model.Utilisateur;
import mg.tranomora.service.LoginService;
import mg.tranomora.exception.UtilisateurException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/loginServlet")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private LoginService loginService;

    public void init() {
        loginService = new LoginService();
    }

    
    protected void doPost( HttpServletRequest request, HttpServletResponse response)
    		 throws ServletException, IOException {
                     
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {

            // Authentification via le Service
            Utilisateur utilisateur = loginService.authentifier(email, password);
                    
            if (utilisateur == null) {

                request.setAttribute("erreur","Email ou mot de passe incorrect.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            // Invalidation de l'ancienne session
            HttpSession ancienneSession = request.getSession(false);

            if (ancienneSession != null) {
                ancienneSession.invalidate();
            }

            // Création de la nouvelle session
            HttpSession session = request.getSession(true);

            session.setAttribute("email", utilisateur.getEmail());
            session.setAttribute("idUtilisateur",utilisateur.getIdUtilisateur());            
            session.setAttribute("role", utilisateur.getRole());
            session.setAttribute("statut", utilisateur.getStatut());

            // Redirection selon le rôle
            String role = utilisateur.getRole();

            if ("ADMIN".equals(role)) {

                response.sendRedirect(request.getContextPath() + "/adminDashboard");
                
            } else if ("PROPRIETAIRE".equals(role)) {

                response.sendRedirect(request.getContextPath() + "/proprietaire/dashboard");

            } else if ("UTILISATEUR".equals(role)) {

                response.sendRedirect(request.getContextPath() + "/utilisateurDashboard");
                  
            } else {

                session.invalidate();

                request.setAttribute("erreur","Rôle utilisateur non reconnu.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);                      
            }

        } catch (UtilisateurException e) {

            request.setAttribute("erreur", e.getMessage());
            request.getRequestDispatcher("/login.jsp")
                   .forward(request, response);
        }
    }
}