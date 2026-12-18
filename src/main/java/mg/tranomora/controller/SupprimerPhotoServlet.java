package mg.tranomora.controller;

import java.io.IOException;
import java.sql.SQLException;

import mg.tranomora.service.PhotoService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/photo/supprimer")
public class SupprimerPhotoServlet extends HttpServlet {

    private PhotoService photoService;
    @Override
    public void init() throws ServletException {
        photoService = new PhotoService();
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
            int idPhoto = Integer.parseInt(request.getParameter("idPhoto"));

            boolean resultat = photoService.supprimerPhoto(idPhoto);

            if (resultat) {
                session.setAttribute("success",
                        "Photo supprimée avec succès !");
            } else {
                session.setAttribute("error",
                        "Photo introuvable ou déjà supprimée.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/photos");

        } catch (NumberFormatException e) {

            session.setAttribute("error", "Identifiant de photo invalide.");
            response.sendRedirect(request.getContextPath() + "/admin/photos");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}