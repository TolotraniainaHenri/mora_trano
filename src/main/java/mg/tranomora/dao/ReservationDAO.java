package mg.tranomora.dao;

import mg.tranomora.config.DBConnection;
import mg.tranomora.model.Reservation;
import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ReservationDAO {

    /**
     *deux methode : creation et affichage
     * 
     * 
     * setMontan(), setStatut(), setStatusPaiment()
     * return true ou false
     */
	
	
	
	
    public boolean creerReservation(Reservation reservation) throws SQLException {

        // Vérifications des données
        if (reservation == null
                || reservation.getIdMaison() <= 0
                || reservation.getIdClient() <= 0
                || reservation.getDateDebut() == null
                || reservation.getDateFin() == null
                || reservation.getNbPersonnes() < 1) {

            throw new IllegalArgumentException("Informations de réservation invalides.");
        }

        if (!reservation.getDateFin().isAfter(reservation.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début.");
        }

        if (reservation.getDateDebut().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date de début ne peut pas être dans le passé.");
        }

        String sqlMaison =
                "SELECT frais_reservation FROM maison WHERE id_maison = ?";

        String sqlReservation =
                "INSERT INTO reservation "
                + "(id_maison, id_client, date_debut, date_fin, "
                + "nb_personnes, message, mode_paiement, montant, "
                + "statut, statut_paiement) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connexion = DBConnection.getConnexion()) {

            connexion.setAutoCommit(false);
            
            

            try {
                BigDecimal montant;

                // Récupérer les frais de réservation de la maison
                
                try (PreparedStatement psMaison = connexion.prepareStatement(sqlMaison)){

                    psMaison.setInt(1, reservation.getIdMaison());

                    try (ResultSet rs = psMaison.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Maison introuvable.");
                        }

                        montant = rs.getBigDecimal("frais_reservation");

                        if (montant == null || montant.compareTo(BigDecimal.ZERO) < 0) {
                            throw new SQLException("Frais de réservation invalides.");
                        }
                    }
                }

                // Insérer la réservation
                try (PreparedStatement ps =
                        connexion.prepareStatement(sqlReservation)) {

                    ps.setInt(1, reservation.getIdMaison());
                    ps.setInt(2, reservation.getIdClient());
                    ps.setDate(3, java.sql.Date.valueOf(reservation.getDateDebut()));
                    ps.setDate(4, java.sql.Date.valueOf(reservation.getDateFin()));
                    ps.setInt(5, reservation.getNbPersonnes());
                    ps.setString(6, reservation.getMessage());
                    ps.setString(7, reservation.getModePaiement());
                    ps.setBigDecimal(8, montant);
                    ps.setString(9, "EN_ATTENTE");
                    ps.setString(10, "NON_PAYE");

                    int resultat = ps.executeUpdate();

                    if (resultat > 0) {
                    	
                        connexion.commit(); // On valide le deux request

                        reservation.setMontant(montant);
                        reservation.setStatut("EN_ATTENTE");
                        reservation.setStatutPaiement("NON_PAYE");
                        return true;
                    }
                }

                connexion.rollback(); // On annulle le request
                return false;

            } catch (SQLException | RuntimeException e) {

                connexion.rollback();
                throw e;

            } finally {
                connexion.setAutoCommit(true); // restauration du mode par defaut
            }

        }

    }
    public int trouverIdClientParUtilisateur(int idUtilisateur) throws SQLException {

        String sql = "SELECT id_client FROM client WHERE id_utilisateur = ?";

        try (Connection con = DBConnection.getConnexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUtilisateur);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_client");
                }
            }
        }

        return -1;
    }
    
    public List<Reservation> afficherReservationsParClient(int idClient) throws SQLException{
    	
    	List<Reservation> reservations = new ArrayList<>();
    	
    	String sql = "SELECT * FROM reservation "
                + "WHERE id_client = ? "
                + "ORDER BY date_creation DESC";
    	
    	try(Connection con = DBConnection.getConnexion();
    		PreparedStatement ps = con.prepareStatement(sql)){
    		 ps.setInt(1, idClient);
    		 
    		 try (ResultSet rs = ps.executeQuery()){
    			 while(rs.next()) {
    			 Reservation reservation = new Reservation();
    			 reservation.setIdReservation(
    	                    rs.getInt("id_reservation")
    	                );

    	                reservation.setIdMaison(
    	                    rs.getInt("id_maison")
    	                );

    	                reservation.setIdClient(
    	                    rs.getInt("id_client")
    	                );

    	                reservation.setDateDebut(
    	                    rs.getDate("date_debut").toLocalDate()
    	                );

    	                reservation.setDateFin(
    	                    rs.getDate("date_fin").toLocalDate()
    	                );

    	                reservation.setNbPersonnes(
    	                    rs.getInt("nb_personnes")
    	                );

    	                reservation.setMessage(
    	                    rs.getString("message")
    	                );

    	                reservation.setModePaiement(
    	                    rs.getString("mode_paiement")
    	                );

    	                reservation.setMontant(
    	                    rs.getBigDecimal("montant")
    	                );

    	                reservation.setStatut(
    	                    rs.getString("statut")
    	                );

    	                reservation.setStatutPaiement(
    	                    rs.getString("statut_paiement")
    	                );

    	                reservation.setReferencePaiement(
    	                    rs.getString("reference_paiement")
    	                );


    	                if (rs.getTimestamp("date_creation") != null) {
    	                    reservation.setDateCreation(
    	                        rs.getTimestamp("date_creation").toLocalDateTime()
    	                    );
    	                }

    	                if (rs.getTimestamp("date_paiement") != null) {
    	                    reservation.setDatePaiement(
    	                        rs.getTimestamp("date_paiement").toLocalDateTime()
    	                    );
    	                }
    	                
    	                
    	                reservations.add(reservation);
    		 }
    		 
    	}
    	
      }
  return reservations;
    } 
}