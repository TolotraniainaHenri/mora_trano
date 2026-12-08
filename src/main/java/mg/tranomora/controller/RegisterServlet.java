package mg.tranomora.controller;
import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.model.Utilisateur;


import mg.tranomora.util.*;
import mg.tranomora.model.*;
import mg.tranomora.dao.*;
import mg.tranomora.exception.UtilisateurException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String email = request.getParameter("email");
		String tel = request.getParameter("tel");
		String pwd = request.getParameter("password");  
		String confirmPwd = request.getParameter("confirmPassword");
		
		
		
		
		
		
		
		try {
			try{
			  Utilisateur u = new Utilisateur();
			  
			  Utilisateur verifierUtilisateur = new Utilisateur();
			  
			  verifierUtilisateur.setEmail(email);
			  
			  if(email.equals(verifierUtilisateur.getEmail())) {
					request.setAttribute(confirmPwd, verifierUtilisateur);
					request.setAttribute("erreur", "Erreur, Email deja exister!");
					request.getRequestDispatcher("inscription.jsp").forward(request, response);
					return;
				}

				if(!pwd.equals(confirmPwd)){
					request.setAttribute("erreur", "Verifier le mot passe de confirmation !");
					request.getRequestDispatcher("inscription.jsp").forward(request, response);
					return;
				}
				
				           u.setMotdepass(confirmPwd);
				           u.setEmail(email);
				String  hashPwd = PasswordUtil.hashMotdepass(u.getMotdepass());
				boolean check = UtilisateurDAO.addUtilisateur(u.getEmail(),u.getTel(),hashPwd);
				
				System.out.println("Cheheck");
				
				if(check) {
					request.setAttribute("message", "Inscription reussi !");
		       		request.getRequestDispatcher("login.jsp").forward(request, response);
				}else {
					request.setAttribute("erreur", "Erreur , lors d'incription ");		
		     		request.getRequestDispatcher("inscription.jsp").forward(request, response);
				}
				
				
			}catch(UtilisateurException e) {
	     		request.setAttribute("erreur", e);		
	     		request.getRequestDispatcher("inscription.jsp").forward(request, response);
			}
			
			
			
		}catch(Exception e ) {
			getServletContext().log("Erreur lors d'inscription ", e);
			request.setAttribute("erreur", "Erreur lors d'incription ");		
     		request.getRequestDispatcher("inscription.jsp").forward(request, response);
		}
		
	}
	
}
