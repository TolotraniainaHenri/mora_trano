package mg.tranomora.controller;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Maison;
import mg.tranomora.model.Photo;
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

@WebServlet("/admin/photos")
public class AdminPhotoServlet extends HttpServlet {

    private PhotoService photoService;
    private MaisonDAO maisonDAO;

    @Override
    public void init() throws ServletException {
        photoService = new PhotoService();
        maisonDAO = new MaisonDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    		 throws ServletException, IOException {
                        
        HttpSession session = request.getSession(false);

        // VERIFICATION DE LA CONNECTION
        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect(request.getContextPath() + "/connexion");
            return;
        }

        // VERIFICATION DU ROLE D' ADMIN
        String role = (String) session.getAttribute("role");
        String statut = (String) session.getAttribute("statut");

        if (!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {
            response.sendRedirect(request.getContextPath() + "/connexion");
            return;
        }

        try {

            // RECUPERER TOUS LES PHOTOS
            List<Photo> photos = photoService.listerToutesLesPhotos();

            // RECUPERER TOUS LES MAISONS
            List<Maison> maisons = maisonDAO.listerToutesLesMaisons();

            // ENVOIER LA LIST VERS JSP
            request.setAttribute("photos", photos);
            request.setAttribute("maisons", maisons);

            request.getRequestDispatcher("/admin/photos.jsp").forward(request, response);
                
        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement des photos.", e);
        }
    }
}