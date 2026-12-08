package mg.tranomora.controller;
import mg.tranomora.dao.PhotoDAO;
import mg.tranomora.model.*;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;


@WebServlet("/listePhoto")
public class listePhoto extends HttpServlet {
	private static final long serialVersionUID = 1L;
    
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
	
   
		try {
			List<Photo> photos = PhotoDAO.listerTousMaison();
			request.setAttribute("photos", photos);
			request.getRequestDispatcher("listePhoto.jsp").forward(request, response);
			System.out.println("Servlet reussie ");

			} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			}
   
    
     
 }
}
