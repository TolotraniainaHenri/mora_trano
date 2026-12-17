package mg.tranomora.service;

import java.sql.SQLException;

import mg.tranomora.dao.ReservationDAO;
import mg.tranomora.model.Reservation;

public class CreerReservationService {

    private ReservationDAO reservationDAO;
    
    public CreerReservationService() {
        reservationDAO = new ReservationDAO();
    }

    // CREER UNE RESERVATION
    public boolean creerReservation(int idUtilisateur,Reservation reservation)
    		 throws SQLException {
                                   

        // TROUVET LE CLIENT CORRESPONDANT A L'UTILISATEUR
        int idClient = reservationDAO.trouverIdClientParUtilisateur(idUtilisateur);

        if (idClient <= 0) {
            throw new IllegalArgumentException(
                "Votre profil client est introuvable. "
                + "Veuillez contacter l'administration."
            );
        }

        // VERIFIER LE MODE DE PAIMENT
        String modePaiement = reservation.getModePaiement();

        if (!"MVOLA".equals(modePaiement)
                && !"ORANGE_MONEY".equals(modePaiement)
                && !"AIRTEL_MONEY".equals(modePaiement)) {

            throw new IllegalArgumentException(
                "Mode de paiement invalide."
            );
        }

        // ASSOCIE LE CLIENT A LA RESERVATION
        reservation.setIdClient(idClient);

        // ENREGISTRER LE RESERVATION
        return reservationDAO.creerReservation(reservation);
    }
}