package mg.tranomora.controller;
import mg.tranomora.model.Photo;
import mg.tranomora.dao.PhotoDAO;
import mg.tranomora.exception.PhotoException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet implementation class photoUpdateServlet
 */
@WebServlet("/photoUpdateServlet")
public class photoUpdateServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
   
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		int idPhoto = Integer.parseInt(request.getParameter("id_photo"));
		int id_maison = Integer.parseInt(request.getParameter("id_maison"));
		String url_photo = request.getParameter("url_photo");
		int ordre = Integer.parseInt(request.getParameter("ordre"));
		boolean est_principale = Boolean.parseBoolean(request.getParameter("est_principale"));
		
		Photo ph = new Photo();
		
		try {
			ph.setIdPhoto(idPhoto);
			ph.setIdMaison(id_maison);
			ph.setUrlPhoto(url_photo);
			ph.setOrdre(ordre);
			ph.setEstPrincipale(est_principale);
			
			try {
			boolean result = PhotoDAO.updatePhotoById(ph.getIdPhoto(),ph.getIdMaison(), ph.getUrlPhoto(),ph.getOrdre(), ph.getEstPrincipale());
			request.setAttribute("message", "modification reussie :) ");
			request.getRequestDispatcher("modificationPhoto.jsp").forward(request, response);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				}
			
		}catch(PhotoException e) {
			request.setAttribute("erreur", e);
			request.getRequestDispatcher("modification.jsp").forward(request, response);
		}
		
		
	}

}
