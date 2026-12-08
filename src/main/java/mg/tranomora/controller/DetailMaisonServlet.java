package mg.tranomora.controller;
import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.dao.PhotoDAO;
import mg.tranomora.model.Photo;

import mg.tranomora.model.Maison;
import  mg.tranomora.exception.MaisonException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet implementation class DetailMaisonServlet
 */
@WebServlet("/detail-maison")
public class DetailMaisonServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private final MaisonDAO maisonDAO = new MaisonDAO() ;  
    private final PhotoDAO photoDAO = new PhotoDAO();
    
     
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
    String idParam = request.getParameter("id");
    
    try {
    	int id = Integer.parseInt(idParam);
    	if(id <= 0 ) {
    		response.sendError(HttpServletResponse.SC_BAD_REQUEST);
    		return;
    	 }
    	   try {
    		   	Maison maison = maisonDAO.trouverParId(id);
    		   	List<Photo> photos = photoDAO.listerParMaison(id);
    	
    		   	if (maison == null ) {
    	  	
    		    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
    	     	return;
    	       }
    		   	
    		   	
           		request.setAttribute("photos", photos);
           		request.setAttribute("maison", maison);
           		
           		
           		request.getRequestDispatcher("/detail-maison.jsp")
           	        .forward(request, response);
    	 
    	
    
    	
    	     }catch (NumberFormatException e ) {
    	   
    		   response.sendError(HttpServletResponse.SC_BAD_REQUEST);
    	   
    	   	}
       } catch (SQLException e) {
        throw new ServletException("Erreur lors du chargement de la maison.", e);
       }
    	   
	
	}
}
