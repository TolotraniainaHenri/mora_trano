package mg.tranomora.test;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Maison;

public class MainTestMaisonDAO {

    public static void main(String[] args) {

        System.out.println("=== TEST DE MaisonDAO ===");

        MaisonDAO maisonDAO = new MaisonDAO();
       

        try {
            List<Maison> maisons = maisonDAO.listerMaisonsAccueil();

            System.out.println("Nombre de maisons récupérées : "
                    + maisons.size());

            if (maisons.isEmpty()) {
                System.out.println("Aucune maison disponible.");
            }

            for (Maison maison : maisons) {
                System.out.println("--------------------------------");
                System.out.println("ID : " + maison.getIdMaison());
                System.out.println("Titre : " + maison.getTitre());
                System.out.println("Adresse : " + maison.getAdresse());
                System.out.println("Ville : " + maison.getVille());
                System.out.println("Quartier : " + maison.getQuartier());
                System.out.println("Prix : " + maison.getPrix()
                        + " " + maison.getDevise());
                System.out.println("Superficie : "
                        + maison.getSuperficie() + " m²");
                System.out.println("Chambres : " + maison.getNbChambres());
                System.out.println("Statut : " + maison.getStatus());
                System.out.println("Photo : " + maison.getUrlPhoto());
            }
            Maison maiso =maisonDAO.trouverParId(11);
            
            System.out.println(maiso.getLatitude() );
            System.out.println(maiso.getLongitude() );

        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des maisons :");
            e.printStackTrace();
        }
    }
}