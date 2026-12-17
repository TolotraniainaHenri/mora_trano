package mg.tranomora.service;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.dao.AdminDashboardDAO;
import mg.tranomora.model.Maison;

public class UtilisateurDashboardService {

    private MaisonDAO maisonDAO;
    private AdminDashboardDAO dashboardDAO;

    public UtilisateurDashboardService() {
        maisonDAO = new MaisonDAO();
        dashboardDAO = new AdminDashboardDAO();
    }

    public List<Maison> listerMaisonsAccueil() throws SQLException {
        return maisonDAO.listerMaisonsAccueil();
    }

    public int compterMaisons() throws SQLException {
        return dashboardDAO.compterMaisons();
    }

    public int compterMaisonsDisponibles() throws SQLException {
        return dashboardDAO.compterMaisonsDisponibles();
    }

    public int compterMaisonsReservees() throws SQLException {
        return dashboardDAO.compterMaisonsReservees();
    }
}