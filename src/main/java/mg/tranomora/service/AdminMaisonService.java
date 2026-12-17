package mg.tranomora.service;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Maison;

public class AdminMaisonService {

    private MaisonDAO maisonDAO;

    public AdminMaisonService() {
        maisonDAO = new MaisonDAO();
    }

    public List<Maison> listerToutesLesMaisons() throws SQLException {
        return maisonDAO.listerToutesLesMaisons();
    }
}