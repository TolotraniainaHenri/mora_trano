package mg.tranomora.controller;

import mg.tranomora.service.UtilisateurDashboardService;
import mg.tranomora.model.Maison;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/utilisateurDashboard")
public class UtilisateurServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private UtilisateurDashboardService dashboardService;

    @Override
    public void init() {
        dashboardService = new UtilisateurDashboardService();
    }

    @Override
    protected void doGet( HttpServletRequest request, HttpServletResponse response)
    		 throws ServletException, IOException {
         
        try {

            List<Maison> maisons = dashboardService.listerMaisonsAccueil();                  

            int totalMaisons =  dashboardService.compterMaisons();                   
            int maisonsDisponibles = dashboardService.compterMaisonsDisponibles();                    
            int maisonsReservees = dashboardService.compterMaisonsReservees();
                    
            request.setAttribute("maisons", maisons);
            request.setAttribute("totalMaisons", totalMaisons);
            request.setAttribute("maisonsDisponibles", maisonsDisponibles);
            request.setAttribute("maisonsReservees", maisonsReservees);

            request.getRequestDispatcher("/utilisateur/dashboard.jsp").forward(request, response);
                           
        } catch (SQLException e) {

            getServletContext().log(
                    "Erreur chargement dashboard utilisateur",
                    e
            );

            throw new ServletException(
                    "Impossible de charger le tableau de bord.",
                    e
            );
        }
    }
}