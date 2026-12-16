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
    
    public List<Reservation> afficherToutesLesReservations() throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql =
            "SELECT r.*, " +
            "m.titre AS titre_maison, " +
            "uc.nom AS nom_client, " +
            "uc.email AS email_client, " +
            "uc.tel AS tel_client, " +
            "up.nom AS nom_proprietaire, " +
            "up.tel AS tel_proprietaire " +
            "FROM reservation r " +
            "LEFT JOIN client c ON r.id_client = c.id_client " +
            "LEFT JOIN utilisateur uc ON c.id_utilisateur = uc.id_utilisateur " +
            "LEFT JOIN maison m ON r.id_maison = m.id_maison " +
            "LEFT JOIN utilisateur up ON m.id_proprietaire = up.id_utilisateur " +
            "ORDER BY r.date_creation DESC";

        try (Connection con = DBConnection.getConnexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Reservation reservation = new Reservation();

                reservation.setIdReservation(rs.getInt("id_reservation"));
                reservation.setIdMaison(rs.getInt("id_maison"));
                reservation.setIdClient(rs.getInt("id_client"));

                if (rs.getDate("date_debut") != null) {
                    reservation.setDateDebut(
                        rs.getDate("date_debut").toLocalDate()
                    );
                }

                if (rs.getDate("date_fin") != null) {
                    reservation.setDateFin(
                        rs.getDate("date_fin").toLocalDate()
                    );
                }

                reservation.setNbPersonnes(rs.getInt("nb_personnes"));
                reservation.setMessage(rs.getString("message"));
                reservation.setModePaiement(rs.getString("mode_paiement"));
                reservation.setMontant(rs.getBigDecimal("montant"));
                reservation.setStatut(rs.getString("statut"));
                reservation.setStatutPaiement(rs.getString("statut_paiement"));
                reservation.setReferencePaiement(rs.getString("reference_paiement"));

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

                // Informations du client
                reservation.setNomClient(rs.getString("nom_client"));
                reservation.setEmailClient(rs.getString("email_client"));
                reservation.setTelClient(rs.getString("tel_client"));

                // Informations de la maison
                reservation.setTitreMaison(rs.getString("titre_maison"));

                // Informations du propriétaire
                reservation.setNomProprietaire(rs.getString("nom_proprietaire"));
                reservation.setTelProprietaire(rs.getString("tel_proprietaire"));

                reservations.add(reservation);
            }
        }

        return reservations;
    }
    
    
    
    public boolean confirmerPaiementEtAccepter(int idReservation) throws SQLException {

        String sqlReservation =
            "SELECT id_maison, date_debut, date_fin, statut, statut_paiement " +
            "FROM reservation WHERE id_reservation = ?";

        String sqlVerifDisponibilite =
            "SELECT COUNT(*) FROM reservation " +
            "WHERE id_maison = ? " +
            "AND id_reservation <> ? " +
            "AND statut = 'ACCEPTEE' " +
            "AND date_debut < ? " +
            "AND date_fin > ?";

        String sqlUpdate =
            "UPDATE reservation " +
            "SET statut = 'ACCEPTEE', " +
            "statut_paiement = 'PAYE', " +
            "date_paiement = NOW() " +
            "WHERE id_reservation = ?";

        try (Connection con = DBConnection.getConnexion()) {

            con.setAutoCommit(false);

            try {

                int idMaison;
                LocalDate dateDebut;
                LocalDate dateFin;
                String statut;
                String statutPaiement;

                // 1. Récupérer la réservation
                try (PreparedStatement ps = con.prepareStatement(sqlReservation)) {

                    ps.setInt(1, idReservation);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Réservation introuvable.");
                        }

                        idMaison = rs.getInt("id_maison");
                        dateDebut = rs.getDate("date_debut").toLocalDate();
                        dateFin = rs.getDate("date_fin").toLocalDate();
                        statut = rs.getString("statut");
                        statutPaiement = rs.getString("statut_paiement");
                    }
                }

                // 2. Vérifier son statut
                if (!"EN_ATTENTE".equals(statut)
                        || "PAYE".equals(statutPaiement)) {

                    throw new SQLException(
                        "Cette réservation ne peut pas être confirmée."
                    );
                }

                // 3. Verrouiller la maison pendant la vérification
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT id_maison FROM maison WHERE id_maison = ? FOR UPDATE")) {

                    ps.setInt(1, idMaison);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Maison introuvable.");
                        }
                    }
                }

                // 4. Vérifier les chevauchements de dates
                try (PreparedStatement ps =
                        con.prepareStatement(sqlVerifDisponibilite)) {

                    ps.setInt(1, idMaison);
                    ps.setInt(2, idReservation);
                    ps.setDate(3, java.sql.Date.valueOf(dateFin));
                    ps.setDate(4, java.sql.Date.valueOf(dateDebut));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new SQLException(
                                "Cette maison est déjà réservée pour cette période."
                            );
                        }
                    }
                }

                // 5. Confirmer le paiement et accepter
                try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {

                    ps.setInt(1, idReservation);

                    int resultat = ps.executeUpdate();

                    if (resultat != 1) {
                        throw new SQLException(
                            "Impossible de confirmer la réservation."
                        );
                    }
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }
    
    
    
 public boolean refuserReservation(int idReservation) throws SQLException {

        String sql =
            "UPDATE reservation " +
            "SET statut = 'REFUSEE' " +
            "WHERE id_reservation = ? " +
            "AND statut = 'EN_ATTENTE' " +
            "AND statut_paiement <> 'PAYE'";

        try (Connection con = DBConnection.getConnexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idReservation);

            return ps.executeUpdate() > 0;
        }
    }
}

