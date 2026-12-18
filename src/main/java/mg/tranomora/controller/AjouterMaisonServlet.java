package mg.tranomora.controller;

import mg.tranomora.service.MaisonService;
import mg.tranomora.exception.MaisonException;
import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.dao.ProprietaireDAO;
import mg.tranomora.model.Proprietaire;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.sql.SQLException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/admin/maison/ajouter")
public class AjouterMaisonServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private MaisonService maisonService;
    private ProprietaireDAO proprietaireDAO;
    
    public void init() {
    	maisonService = new MaisonService();
        proprietaireDAO = new ProprietaireDAO();
    }

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) 
			throws ServletException, IOException {
		
		
		// VERIFIER LA SESSION 
		HttpSession session = request.getSession(false);
		
		if ( session == null || ! "ADMIN".equals(session.getAttribute("role"))
				             || ! "ACTIF".equals(session.getAttribute("statut")) ){
			response.sendRedirect(request.getContextPath() + "/login.jsp");
			return;
		}
		
		try {
			List<Proprietaire> proprietaires = proprietaireDAO.listerTousLesProprietaires();
			
			request.setAttribute("proprietaires", proprietaires);
			
			request.getRequestDispatcher("/admin/ajouter-maison.jsp")
			        .forward(request, response);
			
			
			
		}catch(SQLException e ) {
			throw new ServletException(e);
			
		}	
		
	}
	
    @Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
		throws ServletException, IOException {

		// VERIFIER LA SESSION 
		HttpSession session = request.getSession(false);
		
		if ( session == null || ! "ADMIN".equals(session.getAttribute("role"))
				             || ! "ACTIF".equals(session.getAttribute("statut")) ){
			response.sendRedirect( request.getContextPath() + "/login.jsp");
			return;
		}
    	
    	try {
    		int id_proprietaire = Integer.parseInt(request.getParameter("id_proprietaire"));

    		String titre = request.getParameter("titre");

    		String adress = request.getParameter("adress");

    		String ville = request.getParameter("ville");

    		String quartier = request.getParameter("quartier");

    		BigDecimal prix = new BigDecimal(request.getParameter("prix"));

    		BigDecimal frais_reservation = new BigDecimal(request.getParameter("frais_reservation"));

    		String devise = request.getParameter("devise");

    		BigDecimal superficie = new BigDecimal(request.getParameter("superficie"));

    		int nb_chambres = Integer.parseInt(request.getParameter("nb_chambres"));

    		int nb_pieces = Integer.parseInt(request.getParameter("nb_pieces"));

    		int nb_salles_bain = Integer.parseInt(request.getParameter("nb_salles_bain"));

    		String description = request.getParameter("description");

    		BigDecimal latitude = new BigDecimal(request.getParameter("latitude"));

    		BigDecimal longitude = new BigDecimal(request.getParameter("longitude"));

    		String status = request.getParameter("status");
    		
    		
    		
    		boolean resultat = maisonService.ajouterMaisonService(id_proprietaire,
    				                                               titre,
    				                                               adress,
    				                                               ville, 
    				                                               quartier,
    				                                               prix, 
    				                                               frais_reservation,
    				                                               devise, superficie, 
    				                                               nb_chambres,
    				                                               nb_pieces,
    				                                               nb_salles_bain,
    				                                               description,
    				                                               latitude,
    				                                               longitude,
    				                                               status);

            if (resultat) {
                session.setAttribute("success",
                        "Maison ajoutée avec succès !");      
            } else {
                session.setAttribute("error",
                        "Impossible d'ajouter de  maison.");
            }
    		
	}catch(SQLException e){
		throw new ServletException(e.getMessage());
		
	}catch(MaisonException e) {
		request.setAttribute("erreur", e.getMessage());
	}
    	
   request.getRequestDispatcher("/admin/ajouter-maison.jsp");

  }
}
