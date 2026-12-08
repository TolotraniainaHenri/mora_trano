
package mg.tranomora.dao;

import mg.tranomora.config.DBConnection;
import mg.tranomora.model.Maison;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardDAO {

    // Nombre total de maisons
    public int compterMaisons() throws SQLException {
        String sql = "SELECT COUNT(*) FROM maison";
        return compter(sql);
    }

    // Maisons disponibles
    public int compterMaisonsDisponibles() throws SQLException {
        String sql = "SELECT COUNT(*) FROM maison "
                   + "WHERE UPPER(status) = 'DISPONIBLE'";
        return compter(sql);
    }

    // Maisons réservées
    // Recherche les statuts contenant RESERV
    public int compterMaisonsReservees() throws SQLException {
        String sql = "SELECT COUNT(*) FROM maison "
                   + "WHERE UPPER(status) LIKE '%RESERV%'";
        return compter(sql);
    }

    // Nombre total d'utilisateurs
    public int compterUtilisateurs() throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur";
        return compter(sql);
    }

    // Nombre de propriétaires
    public int compterProprietaires() throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur "
                   + "WHERE UPPER(role) = 'PROPRIETAIRE'";
        return compter(sql);
    }

    // Nombre d'administrateurs
    public int compterAdministrateurs() throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur "
                   + "WHERE UPPER(role) = 'ADMIN'";
        return compter(sql);
    }

    // Méthode commune pour les comptages
    private int compter(String sql) throws SQLException {

        try (Connection con = DBConnection.getConnexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Les cinq dernières maisons
    public List<Maison> listerDernieresMaisons() throws SQLException {

        List<Maison> maisons = new ArrayList<>();

        String sql = """
            SELECT
                m.id_maison,
                m.titre,
                m.adress,
                m.ville,
                m.quartier,
                m.prix,
                m.devise,
                m.status,
                m.latitude,
                m.longitude,
                (
                    SELECT p.url_photo
                    FROM photo p
                    WHERE p.id_maison = m.id_maison
                    ORDER BY p.est_principale DESC,
                             p.ordre ASC,
                             p.id_photo ASC
                    LIMIT 1
                ) AS url_photo
            FROM maison m
            ORDER BY m.date_creation DESC
            LIMIT 5
        """;

        try (Connection con = DBConnection.getConnexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Maison maison = new Maison();

                maison.setIdMaison(rs.getInt("id_maison"));
                maison.setTitre(rs.getString("titre"));
                maison.setAdresse(rs.getString("adress"));
                maison.setVille(rs.getString("ville"));
                maison.setQuartier(rs.getString("quartier"));
                maison.setPrix(rs.getBigDecimal("prix"));
                maison.setDevise(rs.getString("devise"));
                maison.setStatus(rs.getString("status"));
                maison.setLatitude(rs.getBigDecimal("latitude"));
                maison.setLongitude(rs.getBigDecimal("longitude"));
                maison.setUrlPhoto(rs.getString("url_photo"));

                maisons.add(maison);
            }
        }

        return maisons;
    }

    // Maisons possédant des coordonnées GPS
    public List<Maison> listerMaisonsGeolocalisees()
            throws SQLException {

        List<Maison> maisons = new ArrayList<>();

        String sql = """
            SELECT
                id_maison,
                titre,
                adress,
                ville,
                quartier,
                prix,
                devise,
                status,
                latitude,
                longitude
            FROM maison
            WHERE latitude IS NOT NULL
              AND longitude IS NOT NULL
        """;

        try (Connection con = DBConnection.getConnexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Maison maison = new Maison();

                maison.setIdMaison(rs.getInt("id_maison"));
                maison.setTitre(rs.getString("titre"));
                maison.setAdresse(rs.getString("adress"));
                maison.setVille(rs.getString("ville"));
                maison.setQuartier(rs.getString("quartier"));
                maison.setPrix(rs.getBigDecimal("prix"));
                maison.setDevise(rs.getString("devise"));
                maison.setStatus(rs.getString("status"));
                maison.setLatitude(rs.getBigDecimal("latitude"));
                maison.setLongitude(rs.getBigDecimal("longitude"));

                maisons.add(maison);
            }
        }

        return maisons;
    }
}