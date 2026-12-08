package mg.tranomora.controller;
import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Maison;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


@WebServlet("/accueil")
public class AccueilServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final MaisonDAO maisonDAO = new  MaisonDAO();
       
 
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		
		try {
			
            List<Maison> maisons = maisonDAO.listerMaisonsAccueil();
            
            for (Maison m : maisons) {
                System.out.println("----------------------------");
                System.out.println("ID : " + m.getIdMaison());
                System.out.println("Titre : " + m.getTitre());
                System.out.println("Photo : " + m.getUrlPhoto());
                System.out.println("Latitude : " + m.getLatitude());
                System.out.println("Longitude : " + m.getLongitude());
            }
            System.out.println("Maisons récupérées : " + maisons.size());
            
            System.out.println("Maisons récupérées : " + maisons.size() );
            
            request.setAttribute("maisons", maisons);
            request.getRequestDispatcher("/index.jsp")
                   .forward(request, response);
			
		}catch (SQLException e) {
            throw new ServletException(
                    "Impossible de charger les maisons depuis la base de données.", e);
		
	 }

	}
}
