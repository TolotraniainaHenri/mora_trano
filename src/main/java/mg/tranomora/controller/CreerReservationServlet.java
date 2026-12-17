package mg.tranomora.controller;

import mg.tranomora.model.Reservation;
import mg.tranomora.service.CreerReservationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/reservation/creer")
public class CreerReservationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private CreerReservationService reservationService;

    @Override
    public void init() {
        reservationService = new CreerReservationService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)                       
                          throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);

        // vERIFIER LA CONNEXION
        if (session == null || session.getAttribute("idUtilisateur") == null) {
               
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // VERIFIER LE ROLE
        String role = (String) session.getAttribute("role");

        if (!"UTILISATEUR".equals(role)) {

            response.sendError( HttpServletResponse.SC_FORBIDDEN,"Accès réservé aux utilisateurs."
            );
            return;
        }

        try {

            // RECUPER L'UTILISATEUR CONNECTER
            int idUtilisateur = (Integer) session.getAttribute("idUtilisateur");

            // RECUPER LES INFORMATIONS DU FORMULAIRE
            int idMaison = Integer.parseInt(
                request.getParameter("idMaison")
            );

            LocalDate dateDebut = LocalDate.parse(
                request.getParameter("dateDebut")
            );

            LocalDate dateFin = LocalDate.parse(
                request.getParameter("dateFin")
            );

            int nbPersonnes = Integer.parseInt(
                request.getParameter("nbPersonnes")
            );

            String message = request.getParameter("message");
            String modePaiement = request.getParameter("modePaiement");

            // CREER OBJER RESERVATION
            Reservation reservation = new Reservation();

            reservation.setIdMaison(idMaison);
            reservation.setDateDebut(dateDebut);
            reservation.setDateFin(dateFin);
            reservation.setNbPersonnes(nbPersonnes);
            reservation.setMessage(message);
            reservation.setModePaiement(modePaiement);

            // APPELER LE SERVICE
            boolean resultat = reservationService.creerReservation(
                idUtilisateur,
                reservation
            );

            if (resultat) {
                session.setAttribute(
                    "messageSucces",
                    "Votre demande de réservation a été envoyée avec succès.");
             

            } else {

                session.setAttribute(
                    "messageErreur",
                    "Impossible d'enregistrer votre réservation.");
            }

        } catch (IllegalArgumentException e) {
        	
            session.setAttribute("messageErreur",e.getMessage());
                
        } catch (SQLException e) {

            getServletContext().log(
                "Erreur SQL lors de la création de réservation.", e
            );

            session.setAttribute(
                "messageErreur",
                "Une erreur est survenue lors de l'enregistrement."
            );

        } catch (Exception e) {

            getServletContext().log(
                "Erreur inattendue lors de la création de réservation.", e
            );

            session.setAttribute(
                "messageErreur",
                "Une erreur inattendue est survenue."
            );
        }

        // Redirection vers les réservations du client
        response.sendRedirect(
            request.getContextPath() + "/MesReservationsServlet"
        );
    }
}