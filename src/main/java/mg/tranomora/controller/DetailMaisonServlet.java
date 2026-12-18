package mg.tranomora.controller;

import mg.tranomora.service.DetailMaisonService;
import mg.tranomora.model.Maison;
import mg.tranomora.model.Photo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/detail-maison")
public class DetailMaisonServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private DetailMaisonService detailMaisonService;

    @Override
    public void init() {
        detailMaisonService = new DetailMaisonService();
    }

    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
    		throws ServletException, IOException {
                         
        // RECUPERE L'IDENTIFIANT DU MAISON
        String idParam = request.getParameter("id");

        try {

            int id = Integer.parseInt(idParam);

            if (id <= 0) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST
                );
                return;
            }

            // RECUPER LA MAISON
            Maison maison =   detailMaisonService.trouverMaisonParId(id);
              

            if (maison == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,"Maison introuvable.");
                return;
            }

            // RECUPERER LES MAISONS
            List<Photo> photos = detailMaisonService.listerPhotosParMaison(id);
               

            // ENVOIER LE DONNER A LA JSP
            request.setAttribute("maison", maison);
            request.setAttribute("photos", photos);

            // AFFICHER LA PAGE
            request.getRequestDispatcher("/detail-maison.jsp" ).forward(request, response);
                
           

        } catch (NumberFormatException e) {

            response.sendError( HttpServletResponse.SC_BAD_REQUEST,"Identifiant de maison invalide."
            );

        } catch (SQLException e) {
            throw new ServletException( "Erreur lors du chargement de la maison.",e);
        }
    }
}