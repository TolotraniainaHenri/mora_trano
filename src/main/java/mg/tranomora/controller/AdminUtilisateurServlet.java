package mg.tranomora.controller;

import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.model.Utilisateur;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import mg.tranomora.exception.UtilisateurException;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/AdminUtilisateurServlet")
public class AdminUtilisateurServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
   

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		//verification de lA session
		
		HttpSession session = request.getSession(false);
		
		if(session == null || session.getAttribute("email") == null ) {
			
			response.sendRedirect(request.getContextPath() + "/login.jsp");
			return;
		}
		
		// Verification du role et statut
		
		String role = (String) session.getAttribute("role");
		String statut = (String) session.getAttribute("statut");
		
		if(!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {

			response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acces reserver aux adminstrateur actifs");
			return;
		}
		
		try {
			
			List<Utilisateur> utilisateurs = UtilisateurDAO.afficherUtilisateur();
			request.setAttribute("utilisateurs", utilisateurs);
			request.getRequestDispatcher("/admin/utilisateurs.jsp").forward(request, response);
			
			
		}catch(UtilisateurException e){
			
			throw new ServletException("Erreur lors du chargement des utilisateurs.", e);
		}
		
		
	}

	

}
