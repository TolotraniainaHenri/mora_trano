package mg.tranomora.controller;
import jakarta.servlet.annotation.MultipartConfig;




import mg.tranomora.dao.PhotoDAO;
import mg.tranomora.config.CloudinaryService;
import mg.tranomora.config.CloudinaryConfig;

import jakarta.servlet.http.Part;

import java.io.InputStream;
import java.util.Map;
import com.cloudinary.utils.ObjectUtils;



import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;





import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Maison;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/admin/maison/modifier")
@MultipartConfig(
	    fileSizeThreshold = 1024 * 1024,
	    maxFileSize = 5 * 1024 * 1024,
	    maxRequestSize = 6 * 1024 * 1024
	)
public class ModifierMaisonServlet extends HttpServlet {

    private MaisonDAO maisonDAO;
    private PhotoDAO photoDAO;

    // Méthode publique appelée une fois au démarrage
    
    @Override
    public void init() {
        maisonDAO = new MaisonDAO();
        photoDAO = new PhotoDAO();
    }

    // Vérification de la session administrateur
    private boolean verifierAdmin(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("email") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return false;
        }

        String role = (String) session.getAttribute("role");
        String statut = (String) session.getAttribute("statut");

        if (!"ADMIN".equals(role) || !"ACTIF".equals(statut)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        return true;
    }

    // AFFICHER LE FORMULAIRE
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!verifierAdmin(request, response)) {
            return;
        }

        String idParam = request.getParameter("id");

        try {
            int idMaison = Integer.parseInt(idParam);

            if (idMaison <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Maison maison = maisonDAO.trouverParId(idMaison);

            if (maison == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Maison introuvable."
                );
                return;
            }

            request.setAttribute("maison", maison);

            request.getRequestDispatcher(
                "/admin/modifier-maison.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Identifiant de maison invalide."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Erreur lors de la récupération de la maison.", e
            );
        }
    }

    // ENREGISTRER LES MODIFICATIONS
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        
        
        
        
     // Récupération du fichier envoyé depuis le formulaire
        Part fichierPhoto = request.getPart("photo");
        
        boolean nouvellePhoto = fichierPhoto != null
                && fichierPhoto.getSize() > 0;
                
                if (nouvellePhoto) {

                    String typeMime = fichierPhoto.getContentType();

                    if (typeMime == null
                            || (!typeMime.equals("image/jpeg")
                            && !typeMime.equals("image/png")
                            && !typeMime.equals("image/webp"))) {

                        response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Format de photo invalide. Formats acceptés : JPG, PNG et WEBP."
                        );
                        return;
                    }
                }
                if (nouvellePhoto) {

                    byte[] contenuPhoto = fichierPhoto.getInputStream().readAllBytes();

                    BufferedImage image = ImageIO.read(
                        new ByteArrayInputStream(contenuPhoto)
                    );

                    if (image == null) {
                        response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Le fichier sélectionné n'est pas une image valide."
                        );
                        return;
                    }

                    if (image.getWidth() > 6000 || image.getHeight() > 6000) {
                        response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Les dimensions de la photo sont trop grandes."
                        );
                        return;
                    }
                }
                
                
                
                
                
                
         
                
                

        if (!verifierAdmin(request, response)) {
            return;
        }

        try {

            // 1. Récupération de l'identifiant
            int idMaison = Integer.parseInt(
                request.getParameter("idMaison")
            );

            if (idMaison <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            // 2. Récupérer la maison existante
            Maison maison = maisonDAO.trouverParId(idMaison);

            if (maison == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Maison introuvable."
                );
                return;
            }

            // 3. Récupérer les données du formulaire
            String titre = request.getParameter("titre");
            String prixParam = request.getParameter("prix");

            if (titre == null || titre.isBlank()
                    || prixParam == null || prixParam.isBlank()) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Le titre et le prix sont obligatoires."
                );
                return;
            }

            BigDecimal prix = new BigDecimal(prixParam);

            if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Le prix doit être supérieur à zéro."
                );
                return;
            }

            // 4. Mise à jour des informations
            maison.setTitre(titre.trim());
            maison.setPrix(prix);
            maison.setDevise(request.getParameter("devise"));
            maison.setDescription(request.getParameter("description"));
            maison.setAdresse(request.getParameter("adresse"));
            maison.setVille(request.getParameter("ville"));
            maison.setQuartier(request.getParameter("quartier"));

            // Superficie
            String superficieParam = request.getParameter("superficie");

            if (superficieParam != null && !superficieParam.isBlank()) {

                BigDecimal superficie = new BigDecimal(superficieParam);

                if (superficie.compareTo(BigDecimal.ZERO) <= 0) {
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "La superficie doit être supérieure à zéro."
                    );
                    return;
                }

                maison.setSuperficie(superficie);

            } else {
                maison.setSuperficie(null);
            }

            // Nombre de chambres
            String chambresParam = request.getParameter("nbChambres");

            if (chambresParam != null && !chambresParam.isBlank()) {

                int chambres = Integer.parseInt(chambresParam);

                if (chambres < 0) {
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Le nombre de chambres est invalide."
                    );
                    return;
                }

                maison.setNbChambres(chambres);

            } else {
                maison.setNbChambres(null);
            }

            // Coordonnées GPS
            String latitudeParam = request.getParameter("latitude");
            String longitudeParam = request.getParameter("longitude");

            maison.setLatitude(
                latitudeParam == null || latitudeParam.isBlank()
                    ? null : new BigDecimal(latitudeParam)
            );

            maison.setLongitude(
                longitudeParam == null || longitudeParam.isBlank()
                    ? null : new BigDecimal(longitudeParam)
            );

            // Vérification des coordonnées
            if (maison.getLatitude() != null
                    && (maison.getLatitude().compareTo(new BigDecimal("-90")) < 0
                    || maison.getLatitude().compareTo(new BigDecimal("90")) > 0)) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Latitude invalide."
                );
                return;
            }

            if (maison.getLongitude() != null
                    && (maison.getLongitude().compareTo(new BigDecimal("-180")) < 0
                    || maison.getLongitude().compareTo(new BigDecimal("180")) > 0)) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Longitude invalide."
                );
                return;
            }

            // Statut
            String status = request.getParameter("status");

            if (!"DISPONIBLE".equals(status)
                    && !"RESERVEE".equals(status)
                    && !"INDISPONIBLE".equals(status)) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Statut invalide."
                );
                return;
            }

            maison.setStatus(status);

            // Le propriétaire et la photo restent inchangés.
            // Ils proviennent de la maison récupérée en base.

            // 5. Enregistrer dans MySQL
            boolean modifie = maisonDAO.modifierMaison(maison);
            
            
            

            if (!modifie) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Maison introuvable.");
                return;
            }

            if (nouvellePhoto) {

                String nomFichier = "maison_" + idMaison + "_"
                        + System.currentTimeMillis();

                Map resultatCloudinary;

                try (InputStream input = fichierPhoto.getInputStream()) {

                    resultatCloudinary = CloudinaryService.uploadPhoto(
                            input,
                            nomFichier
                    );

                } catch (Exception e) {
                    throw new ServletException("Erreur lors de l'envoi de la photo vers Cloudinary.", e);
                }

                String publicId = (String) resultatCloudinary.get("public_id");
                String urlPhoto = (String) resultatCloudinary.get("secure_url");

                String ancienPublicId = photoDAO.remplacerPhotoPrincipale(
                        idMaison,
                        publicId,
                        urlPhoto
                );
                
                if (ancienPublicId != null && !ancienPublicId.isEmpty()) {

                    try {
                        CloudinaryConfig.getCloudinary().uploader().destroy(
                                ancienPublicId,
                                ObjectUtils.emptyMap()
                        );

                    } catch (Exception e) {
                        getServletContext().log(
                                "Impossible de supprimer l'ancienne photo Cloudinary.",
                                e
                        );
                    }
                }
            }
            
            
            response.sendRedirect(request.getContextPath()
                    + "/adminMaison?modification=success");
            
            
            
            
            

           /* if (modifie) {

                response.sendRedirect(
                    request.getContextPath() + "/adminMaison?modification=success"
                );

            } else {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Aucune modification effectuée."
                );
            }
          */
            
            
            
            
            
            
            
            
            
            
            
        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Certaines valeurs numériques sont invalides."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Erreur lors de la modification de la maison.", e
            );
        }
    }
}