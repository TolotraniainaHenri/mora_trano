package mg.tranomora.controller;

import mg.tranomora.dao.ReservationDAO;
import mg.tranomora.model.Reservation;
import jakarta.servlet.http.HttpSession;
import java.util.List;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;


@WebServlet("/MesReservationsServlet")
public class MesReservationsServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
   
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	
		
	ReservationDAO reservationDAO = new ReservationDAO();
	HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("idUtilisateur") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp" );
        return;
    }
    // Verifier le role 
    String role = (String) session.getAttribute("role");

    if (!"UTILISATEUR".equals(role)) {
        response.sendError(  HttpServletResponse.SC_FORBIDDEN,  "Accès interdit.");
        return;
    }
		try {
			
			int idUtilisateur = (Integer) session.getAttribute("idUtilisateur");
			//On trouve le vrais idClient
			int idClient = reservationDAO.trouverIdClientParUtilisateur(idUtilisateur);
			List<Reservation> reservations = reservationDAO.afficherReservationsParClient(idClient);
			request.setAttribute("reservations", reservations);
			request.getRequestDispatcher("/utilisateur/mes-reservation.jsp").forward(request, response);
			
		}catch(Exception e) {
			throw new ServletException( "Erreur lors du chargement des réservations.", e);
		}
		
	}

}
