package mg.tranomora.service;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.AdminDashboardDAO;
import mg.tranomora.model.Maison;

public class AdminDashboardService {

    private AdminDashboardDAO dashboardDAO;

    public AdminDashboardService() {
        dashboardDAO = new AdminDashboardDAO();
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

    public int compterUtilisateurs() throws SQLException {
        return dashboardDAO.compterUtilisateurs();
    }

    public int compterProprietaires() throws SQLException {
        return dashboardDAO.compterProprietaires();
    }

    public int compterAdministrateurs() throws SQLException {
        return dashboardDAO.compterAdministrateurs();
    }

    public List<Maison> listerDernieresMaisons() throws SQLException {
        return dashboardDAO.listerDernieresMaisons();
    }

    public List<Maison> listerMaisonsGeolocalisees() throws SQLException {
        return dashboardDAO.listerMaisonsGeolocalisees();
    }
}