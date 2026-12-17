package mg.tranomora.service;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.ProprietaireDAO;
import mg.tranomora.model.Proprietaire;

public class AdminProprietaireService {

    public List<Proprietaire> listerTousLesProprietaires()
            throws SQLException {

        return ProprietaireDAO.listerTousLesProprietaires();
    }
}