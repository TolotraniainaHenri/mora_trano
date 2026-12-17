package mg.tranomora.controller;
import mg.tranomora.exception.UtilisateurException;

import mg.tranomora.service.RegisterService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private RegisterService registerService;

    @Override
    public void init() {
        registerService = new RegisterService();
    }

    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)            
            throws ServletException, IOException {
    	
        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String tel = request.getParameter("tel");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {

            boolean inscriptionReussie =
            		registerService.inscrireUtilisateur( email, tel, password, confirmPassword );
                                               
            if (inscriptionReussie) {

                request.setAttribute(
                        "message",
                        "Inscription réussie ! Vous pouvez maintenant vous connecter."
                );

                request.getRequestDispatcher("/login.jsp").forward(request, response);                     

            } else {

                request.setAttribute("erreur", "Erreur lors de l'inscription. Vérifiez les informations et réessayez."                                               
                );

                request.getRequestDispatcher("/inscription.jsp").forward(request, response);
                       
            }

        } catch (IllegalArgumentException | UtilisateurException e) {

            request.setAttribute("erreur", e.getMessage());
            request.getRequestDispatcher("/inscription.jsp").forward(request, response);
                   

        } catch (Exception e) {

            getServletContext().log("Erreur lors de l'inscription", e);
            request.setAttribute("erreur","Une erreur est survenue lors de l'inscription. Veuillez réessayer."           
            );

            request.getRequestDispatcher("/inscription.jsp")
                   .forward(request, response);
        }
    }
}