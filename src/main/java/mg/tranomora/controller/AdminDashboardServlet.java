package mg.tranomora.controller;

import mg.tranomora.service.AdminDashboardService;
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

@WebServlet("/adminDashboard")
public class AdminDashboardServlet extends HttpServlet {

    private AdminDashboardService dashboardService;

    @Override
    public void init() {
        dashboardService = new AdminDashboardService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    		 throws ServletException, IOException {
    	
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("email") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }
 
         // VERIFICATION DE ROLE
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

            // Statistiques
            int totalMaisons = dashboardService.compterMaisons();
            int maisonsDisponibles = dashboardService.compterMaisonsDisponibles();
            int maisonsReservees = dashboardService.compterMaisonsReservees();

            int totalUtilisateurs = dashboardService.compterUtilisateurs();
            int totalProprietaires = dashboardService.compterProprietaires();
            int totalAdmins = dashboardService.compterAdministrateurs();

            // Dernières maisons
            List<Maison> dernieresMaisons = dashboardService.listerDernieresMaisons();
                

            // Maisons sur la carte
            List<Maison> maisonsCarte = dashboardService.listerMaisonsGeolocalisees();
               

            // Envoyer les donnees au JSP
            request.setAttribute("totalMaisons", totalMaisons);
            request.setAttribute("maisonsDisponibles", maisonsDisponibles);
            request.setAttribute("maisonsReservees", maisonsReservees);

            request.setAttribute("totalUtilisateurs", totalUtilisateurs);
            request.setAttribute("totalProprietaires", totalProprietaires);
            request.setAttribute("totalAdmins", totalAdmins);

            request.setAttribute("dernieresMaisons", dernieresMaisons);
            request.setAttribute("maisonsCarte", maisonsCarte);

            request.getRequestDispatcher( "/admin/dashboard.jsp").forward(request, response);
                           

        } catch (SQLException e) {

            throw new ServletException(
                "Erreur lors du chargement du dashboard ADMIN.",
                e
            );
        }
    }
}