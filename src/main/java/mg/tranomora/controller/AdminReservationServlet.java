package mg.tranomora.controller;

import mg.tranomora.service.AdminReservationService;
import mg.tranomora.model.Reservation;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/reservations")
public class AdminReservationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private AdminReservationService reservationService;

    @Override
    public void init() {
        reservationService = new AdminReservationService();
    }

    // AFFICHER TOUS LES RESERVATIONS
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    		  throws ServletException, IOException {

                       
        HttpSession session = request.getSession(false);

        // VERIFICATION DE SESSION
        if (session == null || session.getAttribute("email") == null) {

            response.sendRedirect( request.getContextPath() + "/login.jsp");          
            return;
        }

        // VERIFIER LE ROLE DE L'ADMIN
        String role = (String) session.getAttribute("role");
        String statut = (String) session.getAttribute("statut");

        if (!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs actifs."                              
            );
            return;
        }

        try {

            // RECUPERER TOUS LES RESERVATIONS
            List<Reservation> reservations = reservationService.afficherToutesLesReservations();
                

            // EVOIE LE DONNEE A JSP
            request.setAttribute("reservations", reservations);

            // AFFICHE  LA PAGE
            request.getRequestDispatcher( "/admin/reservations.jsp"  ).forward(request, response);
                        
        } catch (SQLException e) {

            throw new ServletException("Erreur lors du chargement des réservations.",e);
                
        }
    }

    // CONFIRMER OU REFUSER UNE RESERVATION
    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
    		 throws ServletException, IOException {
                         
        HttpSession session = request.getSession(false);

        // VERIFIER LA SESSION
        if (session == null || session.getAttribute("email") == null) {

            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // VERIFIER LE ROLE DE L' ADMIN
        String role = (String) session.getAttribute("role");
        String statut = (String) session.getAttribute("statut");

        if (!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {

            response.sendError( HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs actifs."       
            );
            return;
        }

        try {

            int idReservation = Integer.parseInt(request.getParameter("idReservation"));
            String action = request.getParameter("action");

            if (idReservation <= 0 || action == null) {
                throw new IllegalArgumentException( "Informations invalides.");
            }

            boolean resultat;

            switch (action) {

                case "confirmer":
                    resultat = reservationService.confirmerPaiementEtAccepter(idReservation);
                    if (resultat) {
                        session.setAttribute(
                            "messageSucces",
                            "Paiement confirmé et réservation acceptée."
                        );
                    }
                    break;
                    
                case "refuser":
                    resultat = reservationService.refuserReservation(idReservation);
                    if (resultat) {
                        session.setAttribute(
                            "messageSucces",
                            "Réservation refusée."
                        );
                    }
                    break;

                default:
                    throw new IllegalArgumentException( "Action inconnue.");
            }
            if (!resultat) {
                session.setAttribute(
                    "messageErreur",
                    "Aucune réservation modifiée. Vérifie son statut."
                );
            }

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                "messageErreur",
                "Identifiant ou action invalide."
            );

        } catch (SQLException e) {

            getServletContext().log(
                "Erreur lors du traitement de la réservation.", e
            );

            session.setAttribute(
                "messageErreur",
                "Une erreur est survenue lors du traitement."
            );
        }

        response.sendRedirect(
            request.getContextPath() + "/admin/reservations"
        );
    }
}