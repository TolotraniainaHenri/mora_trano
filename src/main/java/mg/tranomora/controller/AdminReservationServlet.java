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
import java.util.List;

@WebServlet("/admin/reservations")
public class AdminReservationServlet extends HttpServlet {

    private ReservationDAO reservationDAO;

    @Override
    public void init() {
        reservationDAO = new ReservationDAO();
    }

    // Afficher toutes les réservations
    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
    		throws ServletException, IOException {            
            
        HttpSession session = request.getSession(false);

        // Vérifier la connexion
        if (session == null || session.getAttribute("email") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Vérifier le rôle ADMIN
        String role = (String) session.getAttribute("role");
        String statut = (String) session.getAttribute("statut");

        if (!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {
            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Accès réservé aux administrateurs actifs."
            );
            return;
        }

        try {

            List<Reservation> reservations =
                reservationDAO.afficherToutesLesReservations();

            request.setAttribute("reservations", reservations);

            request.getRequestDispatcher("/admin/reservations.jsp" ).forward(request, response);
                
           
        } catch (SQLException e) {

            throw new ServletException(
                "Erreur lors du chargement des réservations.",
                e
            );
        }
    }

    // Confirmer ou refuser une réservation
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    		throws ServletException, IOException {
            
        HttpSession session = request.getSession(false);

        // Vérifier la connexion
        if (session == null || session.getAttribute("email") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Vérifier le rôle ADMIN
        String role = (String) session.getAttribute("role");
        String statut = (String) session.getAttribute("statut");

        if (!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {
            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Accès réservé aux administrateurs actifs."
            );
            return;
        }

        try {

            int idReservation = Integer.parseInt(
                request.getParameter("idReservation")
            );

            String action = request.getParameter("action");

            if (idReservation <= 0 || action == null) {
                throw new IllegalArgumentException(
                    "Informations invalides."
                );
            }

            boolean resultat;

            switch (action) {

                case "confirmer":

                    resultat = reservationDAO
                        .confirmerPaiementEtAccepter(idReservation);

                    if (resultat) {
                        session.setAttribute(
                            "messageSucces",
                            "Paiement confirmé et réservation acceptée."
                        );
                    }

                    break;

                case "refuser":

                    resultat = reservationDAO
                        .refuserReservation(idReservation);

                    if (resultat) {
                        session.setAttribute(
                            "messageSucces",
                            "Réservation refusée."
                        );
                    }

                    break;

                default:

                    throw new IllegalArgumentException(
                        "Action inconnue."
                    );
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

            session.setAttribute(
                "messageErreur",
                "Erreur : " + e.getMessage()
            );
        }

        response.sendRedirect(
            request.getContextPath() + "/admin/reservations"
        );
    }
}