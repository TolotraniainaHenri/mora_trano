package mg.tranomora.controller;

import mg.tranomora.dao.PhotoDAO;
import mg.tranomora.model.Photo;
import mg.tranomora.exception.PhotoException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;


@WebServlet("/PhotoModifierServlet")
public class PhotoModifierServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
    
	   
    public PhotoModifierServlet (){
        super();
    }
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		int id_photo = Integer.parseInt(request.getParameter("id"));
		try {
				Photo p = new Photo();
				try {
				  p.setIdPhoto(id_photo);
				} catch (PhotoException e) {
		         // TODO Auto-generated catch block
		          e.printStackTrace();
		         }
		          Photo  photo=PhotoDAO.listerPhotoMaison(p.getIdPhoto());
		          request.setAttribute("photo", photo);
		          request.getRequestDispatcher("modificationPhoto.jsp").forward(request, response);
		          
		}catch(SQLException e){
			  e.printStackTrace();
			  request.getRequestDispatcher("listePhoto.jsp");
		}
		
	}


}
