package mg.tranomora.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import mg.tranomora.model.Photo;
import mg.tranomora.model.Maison;
import mg.tranomora.service.PhotoService;
import mg.tranomora.dao.MaisonDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/photo/modifier")
public class ModifierPhotoServlet extends HttpServlet {

    private PhotoService photoService;
    private MaisonDAO maisonDAO;

    @Override
    public void init() throws ServletException {
        photoService = new PhotoService();
        maisonDAO = new MaisonDAO();
    }

    // AFFICHER LE FORMULAIRE DE MODIFICATION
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
            int idPhoto = Integer.parseInt(request.getParameter("id"));

            Photo photo = photoService.trouverPhotoParId(idPhoto);

            if (photo == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Photo introuvable.");
                return;
            }

            List<Maison> maisons = maisonDAO.listerToutesLesMaisons();

            request.setAttribute("photo", photo);
            request.setAttribute("maisons", maisons);

            request.getRequestDispatcher("/admin/modifier-photo.jsp")
                   .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide.");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // ENREGISTRER LES MODIFICATIONS
    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
                          throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"ADMIN".equals(session.getAttribute("role"))
                || !"ACTIF".equals(session.getAttribute("statut"))) {

            response.sendRedirect(request.getContextPath() + "/connexion");
            return;
        }

        try {
            int idPhoto = Integer.parseInt(request.getParameter("idPhoto"));
            int idMaison = Integer.parseInt(request.getParameter("idMaison"));
            String publicId = request.getParameter("publicId");
            String urlPhoto = request.getParameter("urlPhoto");
            int ordre = Integer.parseInt(request.getParameter("ordre"));

            boolean estPrincipale =
                    "true".equals(request.getParameter("estPrincipale"));

            boolean resultat = photoService.modifierPhoto(
                    idPhoto,
                    idMaison,
                    publicId,
                    urlPhoto,
                    ordre,
                    estPrincipale
            );

            if (resultat) {
                session.setAttribute("success",
                        "Photo modifiée avec succès !");
            } else {
                session.setAttribute("error",
                        "Modification impossible. Vérifiez les informations.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/photos");

        } catch (NumberFormatException e) {

            session.setAttribute("error", "Informations invalides.");
            response.sendRedirect(request.getContextPath() + "/admin/photos");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}