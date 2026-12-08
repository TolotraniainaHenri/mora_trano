
package mg.tranomora.controller;

import mg.tranomora.dao.AdminDashboardDAO;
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

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private AdminDashboardDAO dashboardDAO;

    @Override
    public void init() {
        dashboardDAO = new AdminDashboardDAO();
    }

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
           
        HttpSession session = request.getSession(false);

        // Vérification de connexion
        if (session == null
                || session.getAttribute("email") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Vérification du rôle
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
            request.setAttribute(
                "totalMaisons",
                dashboardDAO.compterMaisons()
            );

            request.setAttribute(
                "maisonsDisponibles",
                dashboardDAO.compterMaisonsDisponibles()
            );

            request.setAttribute(
                "maisonsReservees",
                dashboardDAO.compterMaisonsReservees()
            );

            request.setAttribute(
                "totalUtilisateurs",
                dashboardDAO.compterUtilisateurs()
            );

            request.setAttribute(
                "totalProprietaires",
                dashboardDAO.compterProprietaires()
            );

            request.setAttribute(
                "totalAdmins",
                dashboardDAO.compterAdministrateurs()
            );

            // Dernières maisons
            List<Maison> dernieresMaisons =
                dashboardDAO.listerDernieresMaisons();

            request.setAttribute(
                "dernieresMaisons",
                dernieresMaisons
            );

            // Maisons sur la carte
            List<Maison> maisonsCarte =
                dashboardDAO.listerMaisonsGeolocalisees();

            request.setAttribute(
                "maisonsCarte",
                maisonsCarte
            );

            request.getRequestDispatcher(
                "/admin/dashboard.jsp"
            ).forward(request, response);

            } catch (SQLException e) {

            throw new ServletException(
                "Erreur lors du chargement du dashboard ADMIN.",
                e
            );
        }
    }
}