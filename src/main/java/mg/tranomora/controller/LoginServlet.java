package mg.tranomora.controller;
import mg.tranomora.util.*;
import jakarta.servlet.http.HttpSession;
import mg.tranomora.model.*;
import mg.tranomora.dao.*;
import mg.tranomora.exception.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/loginServlet")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String email = request.getParameter("email").trim();
		String pwd = request.getParameter("password").trim(); 
		
		
		
		try {
			Utilisateur u1= new Utilisateur();
			u1.setEmail(email);
			u1.setMotdepass(pwd);
			Utilisateur u2= UtilisateurDAO.afficherUtilisateurByEmail(email);
			if (u2 == null) {
			    request.setAttribute("erreur", "Email ou mot de passe incorrect.");
			    request.getRequestDispatcher("login.jsp").forward(request, response);
			    return;
			}
			boolean check = PasswordUtil.checkpassword(u1.getMotdepass(),u2.getMotdepasshash());
			
			if (!"ACTIF".equalsIgnoreCase(u2.getStatut())) {

	            request.setAttribute(
	                    "erreur",
	                    "Votre compte n'est pas encore activé."
	            );

	            request.getRequestDispatcher("login.jsp").forward(request, response);
	            return;
			}
			
			if(check){
				
				HttpSession ancienneSession = request.getSession(false);
				if(ancienneSession != null){
					ancienneSession.invalidate();
				}
		        
				HttpSession session = request.getSession(true);
				             session.setAttribute("email", u2.getEmail());  
				             
				             session.setAttribute("idUtilisateur", u2.getIdUtilisateur());
				             session.setAttribute("role", u2.getRole());
				             session.setAttribute("statut", u2.getStatut());

			 request.setAttribute("message", "Bien venue , vous etes connecter");
			 if ("ADMIN".equals(u2.getRole())) {

			     response.sendRedirect(request.getContextPath() + "/admin/dashboard");

			 } else if ("PROPRIETAIRE".equals(u2.getRole())) {

			     response.sendRedirect(request.getContextPath() + "/proprietaire/dashboard");

			 } else if ("UTILISATEUR".equals(u2.getRole())) {

			     response.sendRedirect(request.getContextPath() + "/utilisateur/dashboard");

			 } else {

			     session.invalidate();
			     response.sendRedirect(request.getContextPath() + "/login.jsp");
			 }
								
				
				
			}else {
				request.setAttribute("erreur","Email ou mot de passe incorrect.");
				request.getRequestDispatcher("login.jsp").forward(request, response);
			}
			
			 
			
			
		}catch(UtilisateurException e) {
			
			request.setAttribute(
	                "erreur",
	                "Une erreur est survenue pendant la connexion" + e
	            );
			
			request.getRequestDispatcher("login.jsp").forward(request, response);
				
			
		}
		
		
		
		
	
	}

}
