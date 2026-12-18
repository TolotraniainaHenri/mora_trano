package mg.tranomora.controller;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Maison;
import mg.tranomora.service.PhotoService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/photo/ajouter")
public class AjouterPhotoServlet extends HttpServlet {

    private PhotoService photoService;
    private MaisonDAO maisonDAO;

    @Override
    public void init() throws ServletException {
        photoService = new PhotoService();
        maisonDAO = new MaisonDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"ADMIN".equals(session.getAttribute("role"))
                || !"ACTIF".equals(session.getAttribute("statut"))) {

            response.sendRedirect(request.getContextPath() + "/connexion");
            return;
        }

        try {
            List<Maison> maisons = maisonDAO.listerToutesLesMaisons();

            request.setAttribute("maisons", maisons);
            request.getRequestDispatcher("/admin/ajouter-photo.jsp").forward(request, response);
                 
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    		   throws ServletException, IOException {
  
                       
        HttpSession session = request.getSession(false);

        if (session == null
                || !"ADMIN".equals(session.getAttribute("role"))
                || !"ACTIF".equals(session.getAttribute("statut"))) {

            response.sendRedirect(request.getContextPath() + "/connexion");
            return;
        }

        try {

            int idMaison = Integer.parseInt(request.getParameter("idMaison"));

            String publicId = request.getParameter("publicId");
            String urlPhoto = request.getParameter("urlPhoto");

            int ordre = Integer.parseInt(request.getParameter("ordre"));

            boolean estPrincipale =
                    "true".equals(request.getParameter("estPrincipale"));

            boolean resultat = photoService.ajouterPhoto(
                    idMaison,
                    publicId,
                    urlPhoto,
                    ordre,
                    estPrincipale
            );

            if (resultat) {
                session.setAttribute("success",
                        "Photo ajoutée avec succès !");
            } else {
                session.setAttribute("error",
                        "Impossible d'ajouter la photo.");
            }

        } catch (NumberFormatException e) {

            session.setAttribute("error", "Veuillez vérifier les valeurs saisies.");

        } catch (IllegalArgumentException e) {

            session.setAttribute("error", e.getMessage());

        } catch (SQLException e) {

            throw new ServletException(e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/photos");
    }
}