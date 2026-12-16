package mg.tranomora.controller;

import mg.tranomora.dao.UtilisateurDAO;
import mg.tranomora.model.Utilisateur;
import mg.tranomora.util.PasswordUtil;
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

    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
    		 throws ServletException, IOException {
           

        request.setCharacterEncoding("UTF-8");
        
        String email = request.getParameter("email");
        String tel = request.getParameter("tel");
        String pwd = request.getParameter("password");
        String confirmPwd = request.getParameter("confirmPassword");

        try {

            if (email == null || email.trim().isEmpty()
                    || tel == null || tel.trim().isEmpty()
                    || pwd == null || confirmPwd == null) {

                request.setAttribute("erreur", "Veuillez remplir tous les champs.");
                request.getRequestDispatcher("inscription.jsp").forward(request, response);       
                return;
            }

            email = email.trim();
            tel = tel.trim();

            // Verification  de l'email
            Utilisateur verifier = new Utilisateur();
            verifier.setEmail(email);

            if (UtilisateurDAO.emailExiste(email)) {

                request.setAttribute("erreur", "Cette adresse email existe déjà !");
                request.getRequestDispatcher("inscription.jsp").forward(request, response);          
                return;
            }

            // Vérification du mot de passe
            if (!pwd.equals(confirmPwd)) {
                request.setAttribute("erreur", "Vérifiez le mot de passe de confirmation !"); 
                request.getRequestDispatcher("inscription.jsp").forward(request, response);        
                return;
            }

            // Vérification de la longueur du mot de passe
            Utilisateur u = new Utilisateur();
            u.setMotdepass(pwd);
            u.setEmail(email);
            u.setTel(tel);

            // Cryptage du mot de passe
            String hashPwd = PasswordUtil.hashMotdepass(u.getMotdepass());

            // Enregistrement utilisateur + client
            boolean check = UtilisateurDAO.addUtilisateur(
                    u.getEmail(),
                    u.getTel(),
                    hashPwd
            );

            if (check) {

                request.setAttribute("message","Inscription réussie ! Vous pouvez maintenant vous connecter.");                        
                request.getRequestDispatcher("login.jsp").forward(request, response);
                       

            } else {

                request.setAttribute("erreur","Erreur lors de l'inscription. Vérifiez les informations et réessayez.");
                request.getRequestDispatcher("inscription.jsp") .forward(request, response);       
            }

        } catch (UtilisateurException e) {

            request.setAttribute("erreur", e.getMessage());
            request.getRequestDispatcher("inscription.jsp").forward(request, response);
                   

        } catch (Exception e) {

            getServletContext().log("Erreur lors de l'inscription", e);

            request.setAttribute("erreur","Une erreur est survenue : " + e.getMessage());                    
            request.getRequestDispatcher("inscription.jsp") .forward(request, response);
                  
        }
    }
}