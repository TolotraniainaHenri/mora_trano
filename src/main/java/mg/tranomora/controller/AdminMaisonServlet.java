package mg.tranomora.controller;

import mg.tranomora.service.AdminMaisonService;
import mg.tranomora.model.Maison;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/adminMaison")
public class AdminMaisonServlet extends HttpServlet {

    private AdminMaisonService maisonService;
    
    @Override
    public void init() {
        maisonService = new AdminMaisonService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    		 throws ServletException, IOException { 
                        

        // VERIFICATION DE SESSION
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("email") == null) {

            response.sendRedirect(request.getContextPath() + "/login.jsp"

            );
            return;
        }

        // Vérification du rôle et du statut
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

            // Récupération des maisons
            List<Maison> maisons =
                maisonService.listerToutesLesMaisons();

            // Calcul des statistiques
            int totalMaisons = maisons.size();

            long disponibles = maisons.stream()
                .filter(m -> "DISPONIBLE".equalsIgnoreCase(m.getStatus()))
                .count();

            long reservees = maisons.stream()
                .filter(m -> m.getStatus() != null
                    && m.getStatus().toUpperCase().contains("RESERV"))
                .count();

            long desactivees = maisons.stream()
                .filter(m -> "DESACTIVE".equalsIgnoreCase(m.getStatus())
                    || "DESACTIVEE".equalsIgnoreCase(m.getStatus())
                    || "INACTIVE".equalsIgnoreCase(m.getStatus()))
                .count();

            // Transmission à la JSP
            request.setAttribute("maisons", maisons);

            request.setAttribute("totalMaisons", totalMaisons);
            request.setAttribute("maisonsDisponibles", disponibles);
            request.setAttribute("maisonsReservees", reservees);
            request.setAttribute("maisonsDesactivees", desactivees);

            // Affichage
            request.getRequestDispatcher(
                "/admin/maisons.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                "Erreur lors du chargement de la gestion des maisons.",
                e
            );
        }
    }
}