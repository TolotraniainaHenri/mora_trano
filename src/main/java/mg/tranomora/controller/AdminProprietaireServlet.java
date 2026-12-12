package mg.tranomora.controller;
import mg.tranomora.dao.ProprietaireDAO;
import mg.tranomora.model.Proprietaire;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;


import java.sql.SQLException;
import java.util.List;


@WebServlet("/adminProprietaire")
public class AdminProprietaireServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
   
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		

		        HttpSession session = request.getSession(false);

		       
		        if (session == null || session.getAttribute("email") == null) {
		            response.sendRedirect(
		                request.getContextPath() + "/connexion"
		            );
		            return;
		        }

		       
		        String role = (String) session.getAttribute("role");
		        String statut = (String) session.getAttribute("statut");

		        if (!"ADMIN".equalsIgnoreCase(role)
		                || !"ACTIF".equalsIgnoreCase(statut)) {

		            response.sendRedirect(
		                request.getContextPath() + "/connexion"
		            );
		            return;
		        }
		        
		        
		        

		        try {
		           
		            List<Proprietaire> proprietaires = ProprietaireDAO.listerTousLesProprietaires();

		            int totalProprietaires = proprietaires.size();
		            int proprietairesActifs = 0;
		            int proprietairesInactifs = 0;

		           
		            for (Proprietaire p : proprietaires) {

		                String etat = p.getStatut();

		                if ("ACTIF".equalsIgnoreCase(etat)) {
		                    proprietairesActifs++;
		                } else {
		                    proprietairesInactifs++;
		                }
		            }

		              
		            
		            request.setAttribute("proprietaires", proprietaires);
		            request.setAttribute("totalProprietaires", totalProprietaires);
		            request.setAttribute("proprietairesActifs", proprietairesActifs);
		            request.setAttribute("proprietairesInactifs", proprietairesInactifs);

		            request.getRequestDispatcher(
		                "/admin/proprietaires.jsp"
		            ).forward(request, response);

		        } catch (SQLException e) {
		            throw new ServletException(
		                "Erreur lors du chargement des propriétaires.", e
		            );
		        }
	
		
	}

	

}
