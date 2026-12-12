
package mg.tranomora.dao;

import mg.tranomora.config.DBConnection;

import mg.tranomora.model.Proprietaire;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProprietaireDAO {

    
    public static List<Proprietaire> listerTousLesProprietaires() throws SQLException {

        List<Proprietaire> proprietaires = new ArrayList<>();

        String sql = """
            SELECT
                p.id_proprietaire,
                p.id_utilisateur,
                p.nom,
                p.email,
                p.tel,
                p.adresse,
                u.statut,
                u.date_creation
            FROM proprietaire p
            LEFT JOIN utilisateur u
                ON p.id_utilisateur = u.id_utilisateur
            ORDER BY p.id_proprietaire DESC
        """;

        try (Connection conn = DBConnection.getConnexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Proprietaire proprietaire = new Proprietaire();

                proprietaire.setIdProprietaire(rs.getInt("id_proprietaire"));
                proprietaire.setIdUtilisateur(rs.getInt("id_utilisateur"));
                proprietaire.setNom(rs.getString("nom"));
                proprietaire.setEmail(rs.getString("email"));
                proprietaire.setTel(rs.getString("tel"));
                proprietaire.setAdresse(rs.getString("adresse"));
                proprietaire.setStatut(rs.getString("statut"));

                proprietaires.add(proprietaire);
            }
        }

        return proprietaires;
    }
}
