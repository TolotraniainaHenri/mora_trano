package mg.tranomora.controller;

import mg.tranomora.service.AdminUtilisateurService;
import mg.tranomora.model.Utilisateur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

import mg.tranomora.exception.UtilisateurException;

@WebServlet("/adminUtilisateur")
public class AdminUtilisateurServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private AdminUtilisateurService utilisateurService;

    @Override
    public void init() {
        utilisateurService = new AdminUtilisateurService();
    }

    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
    		   throws ServletException, IOException {  
    	
        // VERIFICATION DE SESSION
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("email") == null) {

            response.sendRedirect(request.getContextPath() + "/login.jsp");                         
            return;
        }

        // VERIFICATION DE ROLE ET DU STATUT
        String role = (String) session.getAttribute("role");
        String statut = (String) session.getAttribute("statut");

        if (!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Accès réservé aux administrateurs actifs."
            );
            return;
        }

        try {

            // RECUPERATION DES UTILISATEURS
            List<Utilisateur> utilisateurs = utilisateurService.afficherUtilisateurs();

            // TRANSMISSION A LA JSP
            request.setAttribute("utilisateurs", utilisateurs);

            // AFFICHAGE
            request.getRequestDispatcher("/admin/utilisateurs.jsp").forward(request, response);     
                  
        } catch (UtilisateurException e) {
            throw new ServletException(
                "Erreur lors du chargement des utilisateurs.",
                e
            );
        }
    }
}