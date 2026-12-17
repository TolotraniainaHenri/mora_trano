package mg.tranomora.service;

import java.sql.SQLException;
import java.util.List;

import mg.tranomora.dao.ReservationDAO;
import mg.tranomora.model.Reservation;

public class AdminReservationService {

    private ReservationDAO reservationDAO;

    public AdminReservationService() {
        reservationDAO = new ReservationDAO();
    }

    // AFFICHE TOUS LES RESERVATION 
    public List<Reservation> afficherToutesLesReservations()
            throws SQLException {
        return reservationDAO.afficherToutesLesReservations();
    }

    // Confirmer le paiement et accepter la reservation
    public boolean confirmerPaiementEtAccepter(int idReservation)
            throws SQLException {

        return reservationDAO.confirmerPaiementEtAccepter(idReservation);
    }

    // Refuser une reservation
    public boolean refuserReservation(int idReservation)
            throws SQLException {

        return reservationDAO.refuserReservation(idReservation);
    }
}