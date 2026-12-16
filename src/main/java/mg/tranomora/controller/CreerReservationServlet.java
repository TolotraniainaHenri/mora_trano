
package mg.tranomora.controller;

import mg.tranomora.dao.ReservationDAO;
import mg.tranomora.model.Reservation;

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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    		 throws ServletException, IOException {              
           

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null ||
                session.getAttribute("idUtilisateur") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String role = (String) session.getAttribute("role");

        if (!"UTILISATEUR".equals(role)) {
            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Accès réservé aux utilisateurs."
            );
            return;
        }

        try {

           
            int idUtilisateur = (Integer) session.getAttribute("idUtilisateur");
                         
            ReservationDAO reservationDAO = new ReservationDAO();
            int idClient =reservationDAO.trouverIdClientParUtilisateur(idUtilisateur);
            
            if (idClient <= 0) {
                throw new IllegalArgumentException(
                    "Votre profil client est introuvable. "
                    + "Veuillez contacter l'administration."
                );
            }

            int idMaison = Integer.parseInt(request.getParameter("idMaison"));                
            LocalDate dateDebut = LocalDate.parse(request.getParameter("dateDebut"));               
            LocalDate dateFin = LocalDate.parse(request.getParameter("dateFin") );                         
            int nbPersonnes = Integer.parseInt( request.getParameter("nbPersonnes"));                          
            String message = request.getParameter("message");
            String modePaiement = request.getParameter("modePaiement");
    
            if (!"MVOLA".equals(modePaiement)
                    && !"ORANGE_MONEY".equals(modePaiement)
                    && !"AIRTEL_MONEY".equals(modePaiement)) {

                throw new IllegalArgumentException(
                    "Mode de paiement invalide."
                );
            }

            
            
            
            Reservation reservation = new Reservation();
            reservation.setIdMaison(idMaison);
            reservation.setIdClient(idClient);
            reservation.setDateDebut(dateDebut);
            reservation.setDateFin(dateFin);
            reservation.setNbPersonnes(nbPersonnes);
            reservation.setMessage(message);
            reservation.setModePaiement(modePaiement);

            // 8. Enregistrer dans la base de données
            boolean resultat =
                reservationDAO.creerReservation(reservation);

            if (resultat) {

                session.setAttribute(
                    "messageSucces",
                    "Votre demande de réservation a été envoyée avec succès."
                );

            } else {

                session.setAttribute(
                    "messageErreur",
                    "Impossible d'enregistrer votre réservation."
                );
            }

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                "messageErreur",
                e.getMessage()
            );

        } catch (SQLException e) {

            e.printStackTrace();

            session.setAttribute(
                "messageErreur",
                "Erreur SQL : " + e.getMessage()
            );

        } catch (Exception e) {

            e.printStackTrace();

            session.setAttribute(
                "messageErreur",
                "Une erreur inattendue est survenue."
            );
        }

        // 9. Redirection
        response.sendRedirect(
            request.getContextPath() + "/MesReservationsServlet"
        );
    }
    
}