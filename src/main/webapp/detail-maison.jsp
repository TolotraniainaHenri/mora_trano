<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="mg.tranomora.model.Maison" %>
<%@ page import="mg.tranomora.model.Photo" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>

<%!
    // Protection contre les injections HTML
    private String esc(Object valeur) {
        if (valeur == null) return "";

        return String.valueOf(valeur)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    // Formatage des nombres pour JavaScript
    private String nombreJs(Object valeur) {
        if (valeur instanceof BigDecimal) {
            return ((BigDecimal) valeur).toPlainString();
        }
        return String.valueOf(valeur);
    }

    // Formatage du prix
    private String formaterPrix(Object valeur) {
        if (valeur instanceof Number) {
            NumberFormat nf = NumberFormat.getNumberInstance(Locale.FRANCE);
            nf.setMaximumFractionDigits(2);
            return nf.format(valeur);
        }
        return esc(valeur);
    }

    private boolean estVide(String s) {
        return s == null || s.trim().isEmpty();
    }
%>

<%
    String ctx = request.getContextPath();

    Maison maison = (Maison) request.getAttribute("maison");

    @SuppressWarnings("unchecked")
    List<Photo> photos = (List<Photo>) request.getAttribute("photos");

    if (maison == null) {
        response.sendError(404, "Maison introuvable");
        return;
    }

    if (photos == null) {
        photos = new ArrayList<>();
    }

    // Conserver uniquement les photos avec une URL valide
    List<Photo> photosValides = new ArrayList<>();

    for (Photo p : photos) {
        if (p != null && !estVide(p.getUrlPhoto())) {
            photosValides.add(p);
        }
    }

    // Construction de l'adresse complète
    List<String> morceaux = new ArrayList<>();

    if (!estVide(maison.getAdresse())) {
        morceaux.add(maison.getAdresse());
    }

    if (!estVide(maison.getQuartier())) {
        morceaux.add(maison.getQuartier());
    }

    if (!estVide(maison.getVille())) {
        morceaux.add(maison.getVille());
    }

    String adresseComplete = String.join(", ", morceaux);

    // Vérification de la localisation
    boolean localisationDisponible =
        maison.getLatitude() != null &&
        maison.getLongitude() != null;

    // Messages de retour
    String messageSucces = (String) session.getAttribute("messageSucces");
    String messageErreur = (String) session.getAttribute("messageErreur");

    // Éviter de réafficher les messages lors d'un prochain affichage
    session.removeAttribute("messageSucces");
    session.removeAttribute("messageErreur");
%>

<!DOCTYPE html>
<html lang="fr">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title><%= esc(maison.getTitre()) %> | Trano Mora</title>

    <link rel="stylesheet"
          type="text/css"
          href="<%= ctx %>/assets/css/details-maison.css">

    <link rel="stylesheet"
          href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">

    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css">

</head>

<body>

<!-- HEADER -->

<header class="topbar">

    <a href="<%= ctx %>/accueil" class="logo">
        <i class="fa-solid fa-house"></i>
        Mora<span>Trano</span>
    </a>

    <a href="<%= ctx %>/accueil" class="back">
        <i class="fa-solid fa-arrow-left"></i>
        Retour à l'accueil
    </a>

</header>


<main class="container">

    <!-- TITRE ET ADRESSE -->

    <div class="page-heading">

        <h1><%= esc(maison.getTitre()) %></h1>

        <% if (!adresseComplete.isEmpty()) { %>

            <p class="location">
                <i class="fa-solid fa-location-dot"></i>
                <%= esc(adresseComplete) %>
            </p>

        <% } %>

    </div>


    <!-- DEUX COLONNES PRINCIPALES -->

    <div class="main-layout">


        <!-- =====================================
             COLONNE GAUCHE : PHOTOS
        ====================================== -->

        <section class="left-column">

            <div class="photo-card">

                <div class="gallery-title">

                    <h2>
                        <i class="fa-regular fa-images"></i>
                        Galerie photos
                    </h2>

                    <span class="photo-counter" id="photoCounter">
                        <%= photosValides.size() %> photo(s)
                    </span>

                </div>


                <% if (photosValides.isEmpty()) { %>

                    <div class="no-photo">

                        <i class="fa-regular fa-image"></i>

                        <p>Aucune photo disponible</p>

                    </div>

                <% } else { %>

                    <div class="carousel" id="carousel">

                        <% for (int i = 0; i < photosValides.size(); i++) {
                               Photo photo = photosValides.get(i);
                        %>

                            <div class="slide <%= i == 0 ? "active" : "" %>">

                                <img
                                    src="<%= esc(photo.getUrlPhoto()) %>"
                                    alt="Photo <%= i + 1 %> de <%= esc(maison.getTitre()) %>"
                                    onclick="agrandirPhoto(this.src)"
                                >

                            </div>

                        <% } %>


                        <% if (photosValides.size() > 1) { %>

                            <button type="button"
                                    class="carousel-btn prev"
                                    onclick="changerPhoto(-1)"
                                    aria-label="Photo précédente">

                                <i class="fa-solid fa-chevron-left"></i>

                            </button>


                            <button type="button"
                                    class="carousel-btn next"
                                    onclick="changerPhoto(1)"
                                    aria-label="Photo suivante">

                                <i class="fa-solid fa-chevron-right"></i>

                            </button>

                        <% } %>


                        <div class="photo-counter-overlay">

                            <span id="currentPhoto">1</span>
                            /
                            <%= photosValides.size() %>

                        </div>

                    </div>

                    <p class="gallery-hint">
                        <i class="fa-solid fa-magnifying-glass-plus"></i>
                        Cliquez sur la photo pour l'agrandir.
                    </p>

                <% } %>

            </div>

        </section>



        <!-- =====================================
             COLONNE DROITE : INFORMATIONS,
             LOCALISATION ET RESERVATION
        ====================================== -->

        <section class="right-column">


            <!-- INFORMATIONS DE LA MAISON -->

            <div class="details-card">

                <div class="details-header">

                    <h2>
                        <i class="fa-solid fa-house"></i>
                        Informations
                    </h2>

                    <span class="status">
                        <i class="fa-solid fa-circle-check"></i>

                        <%= maison.getStatus() == null
                            ? "Non précisé"
                            : esc(maison.getStatus()) %>
                    </span>

                </div>


                <!-- PRIX -->

                <div class="price">

                    <% if (maison.getPrix() != null) { %>

                        <%= formaterPrix(maison.getPrix()) %>
                        <%= esc(maison.getDevise()) %>

                        <small>/ mois</small>

                    <% } else { %>

                        Prix non précisé

                    <% } %>

                </div>


                <!-- CARACTERISTIQUES -->

                <div class="info-grid">

                    <div class="info-item">

                        <i class="fa-solid fa-ruler-combined"></i>
                        Superficie

                        <span>
                            <%= maison.getSuperficie() != null
                                ? esc(maison.getSuperficie()) + " m²"
                                : "Non précisée" %>
                        </span>

                    </div>


                    <div class="info-item">

                        <i class="fa-solid fa-bed"></i>
                        Chambres

                        <span>
                            <%= maison.getNbChambres() != null
                                ? esc(maison.getNbChambres())
                                : "Non précisé" %>
                        </span>

                    </div>

                </div>


                <!-- DESCRIPTION -->

                <h3 class="description-title">
                    <i class="fa-solid fa-align-left"></i>
                    Description
                </h3>

                <p class="description">
                    <%= esc(maison.getDescription()) %>
                </p>

            </div>



            <!-- =====================================
                 CARTE DE LOCALISATION
            ====================================== -->

            <div class="map-card">

                <div class="map-header">

                    <i class="fa-solid fa-map-location-dot"></i>

                    <h2>Localisation</h2>

                </div>


                <% if (localisationDisponible) { %>

                    <div
                        id="map"
                        data-lat="<%= nombreJs(maison.getLatitude()) %>"
                        data-lng="<%= nombreJs(maison.getLongitude()) %>"
                    ></div>

                    <% if (!adresseComplete.isEmpty()) { %>

                        <p class="map-address">

                            <i class="fa-solid fa-location-dot"></i>

                            <%= esc(adresseComplete) %>

                        </p>

                    <% } %>

                <% } else { %>

                    <div class="no-location">

                        <i class="fa-solid fa-map-location-dot"></i>

                        La localisation de cette maison n'est pas encore disponible.

                    </div>

                <% } %>

            </div>



            <!-- =====================================
                 FORMULAIRE DE RESERVATION
                 PLACE SOUS LA LOCALISATION
            ====================================== -->

            <section class="reservation-card">

                <div class="reservation-header">

                    <i class="fa-solid fa-calendar-check"></i>

                    <h2>Réserver cette maison</h2>

                </div>


                <p class="reservation-intro">
                    Remplissez ce formulaire pour envoyer votre demande
                    de réservation à l'administration de Trano Mora.
                </p>


                <!-- FRAIS DE RESERVATION -->

                <div class="reservation-price">

                    <span>Frais de réservation</span>

                    <strong>
                        <%= maison.getFraisReservation() != null
                            ? formaterPrix(maison.getFraisReservation()) + " " + esc(maison.getDevise())
                            : "Non définis" %>
                    </strong>

                </div>


                <!-- FORMULAIRE -->

                <form action="<%= ctx %>/reservation/creer"
                      method="post"
                      class="reservation-form">


                    <!-- Identifiant de la maison -->

                    <input type="hidden"
                           name="idMaison"
                           value="<%= maison.getIdMaison() %>">


                    <!-- DATES -->

                    <div class="date-grid">

                        <div class="form-group">

                            <label for="dateDebut">
                                Date de début *
                            </label>

                            <input type="date"
                                   id="dateDebut"
                                   name="dateDebut"
                                   required>

                        </div>


                        <div class="form-group">

                            <label for="dateFin">
                                Date de fin *
                            </label>

                            <input type="date"
                                   id="dateFin"
                                   name="dateFin"
                                   required>

                        </div>

                    </div>


                    <!-- NOMBRE DE PERSONNES -->

                    <div class="form-group">

                        <label for="nbPersonnes">
                            Nombre de personnes *
                        </label>

                        <input type="number"
                               id="nbPersonnes"
                               name="nbPersonnes"
                               min="1"
                               max="50"
                               value="1"
                               required>

                    </div>


                    <!-- MESSAGE -->

                    <div class="form-group">

                        <label for="message">
                            Message destiné au propriétaire
                        </label>

                        <textarea id="message"
                                  name="message"
                                  maxlength="1000"
                                  placeholder="Présentez votre demande au propriétaire..."></textarea>

                    </div>


                    <!-- MODE DE PAIEMENT -->

                    <div class="form-group">

                        <label for="modePaiement">
                            Mode de paiement *
                        </label>

                        <select id="modePaiement"
                                name="modePaiement"
                                required>

                            <option value="">
                                Choisir un mode de paiement
                            </option>

                            <option value="MVOLA">MVola</option>

                            <option value="ORANGE_MONEY">Orange Money</option>

                            <option value="AIRTEL_MONEY">Airtel Money</option>

                        </select>

                    </div>


                    <!-- BOUTON -->

                    <button type="submit" class="btn-reservation">

                        <i class="fa-solid fa-paper-plane"></i>

                        Envoyer ma demande

                    </button>


                    <p class="reservation-note">
                        Votre demande sera examinée par l'administration.
                        La réservation sera confirmée après vérification
                        de votre paiement.
                    </p>


                    <!-- MESSAGE DE SUCCES -->

                    <% if (messageSucces != null) { %>

                        <p class="reservation-message success">
                            <i class="fa-solid fa-circle-check"></i>
                            <%= esc(messageSucces) %>
                        </p>

                    <% } %>


                    <!-- MESSAGE D'ERREUR -->

                    <% if (messageErreur != null) { %>

                        <p class="reservation-message error">
                            <i class="fa-solid fa-circle-exclamation"></i>
                            <%= esc(messageErreur) %>
                        </p>

                    <% } %>


                </form>

            </section>

        </section>

    </div>

</main>



<!-- =====================================
     MODAL PHOTO
====================================== -->

<div class="modal" id="modalPhoto" onclick="fermerPhoto()">

    <span class="close">&times;</span>

    <img id="photoAgrandie" src="" alt="Photo agrandie">

</div>



<!-- LEAFLET JAVASCRIPT -->

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>


<!-- JAVASCRIPT DE LA PAGE -->

<script src="<%= ctx %>/assets/js/details-maison.js"></script>



<!-- FOOTER -->

<footer class="footer">

    Mora<span>Trano</span> &copy; 2026 -
    Votre maison, votre confort.

</footer>


</body>
</html>