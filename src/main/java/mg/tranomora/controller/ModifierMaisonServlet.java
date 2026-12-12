package mg.tranomora.controller;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.dao.PhotoDAO;

import mg.tranomora.model.Maison;

import mg.tranomora.config.CloudinaryService;
import mg.tranomora.config.CloudinaryConfig;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

import java.math.BigDecimal;
import java.sql.SQLException;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import java.util.Map;

import com.cloudinary.utils.ObjectUtils;


@WebServlet("/admin/maison/modifier")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 6 * 1024 * 1024
)
public class ModifierMaisonServlet extends HttpServlet {

    private MaisonDAO maisonDAO;
    private PhotoDAO photoDAO;


    @Override
    public void init() {
        maisonDAO = new MaisonDAO();
        photoDAO = new PhotoDAO();
    }


    // VERIFICATION ADMINISTRATEUR
    private boolean verifierAdmin(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("email") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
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
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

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
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // 1. Vérifier l'administrateur
        if (!verifierAdmin(request, response)) {
            return;
        }

        try {

            // 2. Récupérer le fichier photo
            Part fichierPhoto = request.getPart("photo");

            boolean nouvellePhoto = fichierPhoto != null
                    && fichierPhoto.getSize() > 0;

            byte[] contenuPhoto = null;

            // 3. Vérifier la photo
            if (nouvellePhoto) {

                String typeMime = fichierPhoto.getContentType();

                if (!"image/jpeg".equals(typeMime)
                        && !"image/png".equals(typeMime)) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Formats acceptés : JPG et PNG."
                    );
                    return;
                }

                contenuPhoto = fichierPhoto.getInputStream().readAllBytes();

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

                if (image.getWidth() > 6000
                        || image.getHeight() > 6000) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Les dimensions de la photo sont trop grandes."
                    );
                    return;
                }
            }


            // 4. Récupérer l'identifiant de la maison
            int idMaison = Integer.parseInt(
                request.getParameter("idMaison")
            );

            if (idMaison <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }


            // 5. Récupérer la maison existante
            Maison maison = maisonDAO.trouverParId(idMaison);

            if (maison == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Maison introuvable."
                );
                return;
            }


            // 6. Récupérer les données du formulaire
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


            // 7. Modifier les informations de la maison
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


            // Vérifier latitude
            if (maison.getLatitude() != null
                    && (maison.getLatitude().compareTo(
                            new BigDecimal("-90")) < 0
                    || maison.getLatitude().compareTo(
                            new BigDecimal("90")) > 0)) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Latitude invalide."
                );
                return;
            }


            // Vérifier longitude
            if (maison.getLongitude() != null
                    && (maison.getLongitude().compareTo(
                            new BigDecimal("-180")) < 0
                    || maison.getLongitude().compareTo(
                            new BigDecimal("180")) > 0)) {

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


            // 8. Enregistrer les informations dans MySQL
            boolean modifie = maisonDAO.modifierMaison(maison);

            if (!modifie) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Maison introuvable."
                );
                return;
            }


            // 9. Envoyer la nouvelle photo vers Cloudinary
            if (nouvellePhoto) {

                String nomFichier = "maison_" + idMaison + "_"
                        + System.currentTimeMillis();

                Map resultatCloudinary;

                try (
                    InputStream input = new ByteArrayInputStream(contenuPhoto)
                ) {

                    resultatCloudinary = CloudinaryService.uploadPhoto(
                        input,
                        nomFichier
                    );

                } catch (Exception e) {

                    throw new ServletException(
                        "Erreur lors de l'envoi de la photo vers Cloudinary.",
                        e
                    );
                }


                // 10. Récupérer les informations Cloudinary
                String publicId = (String) resultatCloudinary.get("public_id");

                String urlPhoto = (String) resultatCloudinary.get("secure_url");

                if (publicId == null || urlPhoto == null) {
                    throw new ServletException(
                        "Cloudinary n'a pas retourné les informations de la photo."
                    );
                }


                // 11. Enregistrer la nouvelle photo dans MySQL
                String ancienPublicId;

                try {

                    ancienPublicId = photoDAO.remplacerPhotoPrincipale(
                        idMaison,
                        publicId,
                        urlPhoto
                    );

                } catch (SQLException e) {

                    // Supprimer la nouvelle photo si MySQL échoue
                    try {
                        CloudinaryConfig.getCloudinary().uploader().destroy(
                            publicId,
                            ObjectUtils.emptyMap()
                        );
                    } catch (Exception suppressionErreur) {
                        getServletContext().log(
                            "Impossible de supprimer la nouvelle photo Cloudinary.",
                            suppressionErreur
                        );
                    }

                    throw e;
                }


                // 12. Supprimer l'ancienne photo de Cloudinary
                if (ancienPublicId != null
                        && !ancienPublicId.isBlank()) {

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


            // 13. Redirection après modification
            response.sendRedirect(
                request.getContextPath()
                + "/adminMaison?modification=success"
            );


        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Certaines valeurs numériques sont invalides."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Erreur lors de la modification de la maison.",
                e
            );
        }
    }
}