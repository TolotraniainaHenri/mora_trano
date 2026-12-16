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
%>

<!DOCTYPE html>
<html lang="fr">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title><%= esc(maison.getTitre()) %> | Trano Mora</title>

    <!-- LEAFLET CSS -->
    <link rel="stylesheet"
          href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">

    <!-- ICONES -->
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css">

    <style>
    
            
        :root {
            --bg: #111113;
            --surface: #1c1c20;
            --surface-light: #25252b;
            --border: #34343d;
            --text: #f5f5f7;
            --muted: #a1a1aa;
            --orange: #fb542b;
            --red: #e94343;
            --purple: #8b5cf6;
            --green: #22c55e;
        }

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: var(--bg);
            color: var(--text);
        }

        /* HEADER */

        .topbar {
            height: 75px;
            padding: 0 5%;
            display: flex;
            align-items: center;
            justify-content: space-between;
            background: #171719;
            border-bottom: 1px solid var(--border);
        }

        .logo {
            font-size: 23px;
            font-weight: bold;
            color: var(--orange);
            text-decoration: none;
        }

        .logo span {
            color: white;
        }

        .back {
            color: var(--muted);
            text-decoration: none;
            transition: 0.3s;
        }

        .back:hover {
            color: var(--orange);
        }

        /* CONTENEUR PRINCIPAL */

        .container {
            max-width: 1450px;
            margin: 35px auto;
            padding: 0 25px;
        }

        .page-heading {
            margin-bottom: 25px;
        }

        .page-heading h1 {
            font-size: 30px;
            margin: 0 0 10px;
        }

        .page-heading .location {
            color: var(--muted);
            font-size: 14px;
            margin: 0;
        }

        /* DEUX COLONNES */

        .main-layout {
            display: grid;
            grid-template-columns: 45% 55%;
            gap: 22px;
            align-items: start;
        }

        .left-column,
        .right-column {
            min-width: 0;
        }

        /* GALERIE */

        .photo-card {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 18px;
            padding: 15px;
            overflow: hidden;
        }

        .gallery-title {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 15px;
        }

        .gallery-title h2 {
            font-size: 17px;
            margin: 0;
        }

        .photo-counter {
            color: var(--muted);
            font-size: 13px;
        }

        .carousel {
            position: relative;
            width: 100%;
            height: 520px;
            background: #101012;
            border-radius: 13px;
            overflow: hidden;
        }

        .slide {
            display: none;
            width: 100%;
            height: 100%;
        }

        .slide.active {
            display: block;
        }

        .slide img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            cursor: pointer;
        }

        .carousel-btn {
            position: absolute;
            top: 50%;
            transform: translateY(-50%);
            width: 45px;
            height: 45px;
            border: none;
            border-radius: 50%;
            background: rgba(20,20,24,0.85);
            color: white;
            font-size: 19px;
            cursor: pointer;
            z-index: 5;
            transition: 0.3s;
        }

        .carousel-btn:hover {
            background: var(--orange);
        }

        .prev {
            left: 15px;
        }

        .next {
            right: 15px;
        }

        .photo-counter-overlay {
            position: absolute;
            bottom: 15px;
            right: 15px;
            background: rgba(0,0,0,0.75);
            color: white;
            padding: 8px 13px;
            border-radius: 20px;
            font-size: 13px;
        }

        .no-photo {
            height: 520px;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            background: var(--surface-light);
            border-radius: 13px;
            color: var(--muted);
        }

        .no-photo i {
            font-size: 50px;
            margin-bottom: 15px;
            color: var(--orange);
        }

        .gallery-hint {
            margin: 13px 0 0;
            color: var(--muted);
            font-size: 12px;
            text-align: center;
        }

        /* DETAILS */

        .details-card {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 18px;
            padding: 25px;
            margin-bottom: 22px;
        }

        .details-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            gap: 15px;
        }

        .details-header h2 {
            margin: 0;
            font-size: 20px;
        }

        .status {
            padding: 7px 12px;
            background: rgba(34,197,94,0.12);
            color: var(--green);
            border: 1px solid rgba(34,197,94,0.25);
            border-radius: 20px;
            font-size: 12px;
            white-space: nowrap;
        }

        .price {
            font-size: 30px;
            font-weight: bold;
            color: var(--orange);
            margin: 25px 0;
        }

        .price small {
            color: var(--muted);
            font-size: 14px;
            font-weight: normal;
        }

        .info-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 13px;
        }

        .info-item {
            background: var(--surface-light);
            border: 1px solid var(--border);
            padding: 16px;
            border-radius: 12px;
        }

        .info-item i {
            color: var(--orange);
            margin-right: 8px;
        }

        .info-item span {
            display: block;
            margin-top: 9px;
            font-weight: bold;
            font-size: 17px;
        }

        .description-title {
            margin-top: 25px;
            font-size: 17px;
        }

        .description {
            color: var(--muted);
            line-height: 1.8;
            white-space: pre-line;
            font-size: 14px;
        }

        /* CARTE */

        .map-card {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 18px;
            padding: 20px;
        }

        .map-header {
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 17px;
        }

        .map-header i {
            color: var(--orange);
            font-size: 20px;
        }

        .map-header h2 {
            font-size: 18px;
            margin: 0;
        }

        #map {
            width: 100%;
            height: 310px;
            border-radius: 12px;
            z-index: 1;
        }

        .no-location {
            padding: 35px 20px;
            background: var(--surface-light);
            border-radius: 12px;
            text-align: center;
            color: var(--muted);
        }

        .no-location i {
            display: block;
            font-size: 30px;
            color: var(--orange);
            margin-bottom: 12px;
        }

        .map-address {
            margin-top: 13px;
            color: var(--muted);
            font-size: 13px;
        }

        /* MODAL PHOTO */

        .modal {
            display: none;
            position: fixed;
            z-index: 9999;
            inset: 0;
            background: rgba(0,0,0,0.96);
            justify-content: center;
            align-items: center;
            padding: 20px;
        }

        .modal img {
            max-width: 95%;
            max-height: 90vh;
            object-fit: contain;
        }

        .close {
            position: absolute;
            top: 20px;
            right: 35px;
            color: white;
            font-size: 40px;
            cursor: pointer;
        }

        /* FOOTER */

        .footer {
            text-align: center;
            padding: 30px;
            color: var(--muted);
            font-size: 12px;
            border-top: 1px solid var(--border);
            margin-top: 50px;
        }

        .footer span {
            color: var(--orange);
        }

        /* RESPONSIVE */

        @media(max-width: 950px) {

            .main-layout {
                grid-template-columns: 1fr;
            }

            .carousel {
                height: 450px;
            }

            .no-photo {
                height: 350px;
            }
        }

        @media(max-width: 600px) {

            .container {
                padding: 0 13px;
                margin: 20px auto;
            }

            .topbar {
                padding: 0 15px;
                height: 65px;
            }

            .page-heading h1 {
                font-size: 23px;
            }

            .carousel {
                height: 300px;
            }

            .no-photo {
                height: 300px;
            }

            .details-card {
                padding: 18px;
            }

            .price {
                font-size: 25px;
            }

            .info-grid {
                grid-template-columns: repeat(2, 1fr);
            }

            #map {
                height: 280px;
            }

            .carousel-btn {
                width: 38px;
                height: 38px;
            }
        }
        /* =====================================
   NOUVELLE MISE EN PAGE : 70% / 30%
===================================== */

/* Conteneur principal */
.container {
    width: 100%;
    max-width: 1800px;
    margin: 25px auto;
    padding: 0 20px;
}

/* Deux colonnes : photos 70%, informations 30% */
.main-layout {
    display: grid;
    grid-template-columns: minmax(0, 7fr) minmax(0, 3fr);
    gap: 22px;
    align-items: start;
    width: 100%;
}

.left-column,
.right-column {
    min-width: 0;
}

/* Grande galerie photo */
.carousel {
    position: relative;
    width: 100%;
    height: 75vh;
    min-height: 550px;
    max-height: 850px;
    background: #101012;
    border-radius: 13px;
    overflow: hidden;
}

/* Hauteur lorsqu'il n'y a aucune photo */
.no-photo {
    height: 75vh;
    min-height: 550px;
    max-height: 850px;
}

/* Informations plus compactes */
.details-card {
    background: var(--surface);
    border: 1px solid var(--border);
    border-radius: 15px;
    padding: 18px;
    margin-bottom: 15px;
}

.details-header h2 {
    font-size: 18px;
}

.price {
    font-size: 25px;
    font-weight: bold;
    color: var(--orange);
    margin: 15px 0;
}

.info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
}

.info-item {
    background: var(--surface-light);
    border: 1px solid var(--border);
    padding: 10px;
    border-radius: 10px;
}

.info-item span {
    display: block;
    margin-top: 7px;
    font-weight: bold;
    font-size: 15px;
}

.description-title {
    margin-top: 17px;
    font-size: 16px;
}

.description {
    color: var(--muted);
    line-height: 1.6;
    white-space: pre-line;
    font-size: 13px;
}

/* Carte compacte */
.map-card {
    background: var(--surface);
    border: 1px solid var(--border);
    border-radius: 15px;
    padding: 15px;
}

.map-header {
    margin-bottom: 12px;
}

.map-header h2 {
    font-size: 16px;
}

#map {
    width: 100%;
    height: 220px;
    border-radius: 12px;
    z-index: 1;
}

/* =====================================
   TABLETTES
===================================== */

@media (max-width: 950px) {

    .main-layout {
        grid-template-columns: 1fr;
    }

    .carousel {
        height: 450px;
        min-height: 0;
    }

    .no-photo {
        height: 450px;
        min-height: 0;
    }

    #map {
        height: 280px;
    }
}

/* =====================================
   TELEPHONES
===================================== */

@media (max-width: 600px) {

    .container {
        padding: 0 13px;
        margin: 20px auto;
    }

    .carousel {
        height: 300px;
    }

    .no-photo {
        height: 300px;
    }

    .details-card {
        padding: 15px;
    }

    .map-card {
        padding: 12px;
    }

    #map {
        height: 250px;
    }

    .page-heading h1 {
        font-size: 23px;
    }
}
        

    </style>

</head>

<body>

<!-- HEADER -->

<header class="topbar">

    <a href="<%= ctx %>/accueil" class="logo">
        <i class="fa-solid fa-house"></i>
        Trano <span>Mora</span>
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


    <!-- DEUX COLONNES -->

    <div class="main-layout">


        <!-- COLONNE GAUCHE : PHOTOS -->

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


        <!-- COLONNE DROITE : DETAILS ET CARTE -->

        <section class="right-column">


            <!-- INFORMATIONS -->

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


            <!-- CARTE -->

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

        </section>

    </div>
    
<!-- =====================================
     FORMULAIRE DE RESERVATION
===================================== -->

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

    <form action="<%= ctx %>/reservation/creer"  method="post" class="reservation-form">
         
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

                <option value=""> Choisir un mode de paiement</option>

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
            de votre paiements
        </p>
         <% String messageSucces = (String) session.getAttribute("messageSucces"); %>
         <%  String messageErreur = (String) session.getAttribute("messageErreur"); %>
         <% if ( messageSucces != null){ %>
        	 
          <p class="reservation-note"> <%=messageSucces%> </p>
        
          <% } %> 
           <% if ( messageErreur != null){ %>
          <p class="reservation-note"> <%=messageErreur%> </p>
          <% } %> 
          
          
    </form>

</section>
</main>


<!-- MODAL PHOTO -->

<div class="modal" id="modalPhoto" onclick="fermerPhoto()">

    <span class="close">&times;</span>

    <img id="photoAgrandie" src="" alt="Photo agrandie">

</div>


<!-- LEAFLET -->

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>

    /* ============================
       CAROUSEL DES PHOTOS
    ============================ */

    let indexPhoto = 0;

    const slides = document.querySelectorAll(".slide");

    const totalPhotos = slides.length;


    function afficherPhoto(index) {

        if (totalPhotos === 0) return;

        // Navigation circulaire
        if (index >= totalPhotos) {
            indexPhoto = 0;
        } else if (index < 0) {
            indexPhoto = totalPhotos - 1;
        } else {
            indexPhoto = index;
        }

        // Masquer toutes les photos
        slides.forEach(slide => {
            slide.classList.remove("active");
        });

        // Afficher la photo sélectionnée
        slides[indexPhoto].classList.add("active");

        // Actualiser le compteur
        document.getElementById("currentPhoto").textContent =
            indexPhoto + 1;
    }


    function changerPhoto(direction) {

        afficherPhoto(indexPhoto + direction);

    }


    /* ============================
       AGRANDISSEMENT DES PHOTOS
    ============================ */

    function agrandirPhoto(url) {

        document.getElementById("photoAgrandie").src = url;

        document.getElementById("modalPhoto").style.display = "flex";

    }


    function fermerPhoto() {

        document.getElementById("modalPhoto").style.display = "none";

        document.getElementById("photoAgrandie").src = "";

    }


    // Empêcher la fermeture lorsqu'on clique sur l'image
    document.getElementById("photoAgrandie").addEventListener("click", function(e) {
        e.stopPropagation();
    });


    // Fermer avec la touche Échap
    document.addEventListener("keydown", function(e) {

        if (e.key === "Escape") {
            fermerPhoto();
        }

        // Flèche gauche : photo précédente
        if (e.key === "ArrowLeft") {
            changerPhoto(-1);
        }

        // Flèche droite : photo suivante
        if (e.key === "ArrowRight") {
            changerPhoto(1);
        }

    });


    /* ============================
       CARTE OPENSTREETMAP
    ============================ */

    (function() {

        const mapElement = document.getElementById("map");

        // Si aucune carte n'est présente, arrêter
        if (!mapElement) return;

        const latitude = Number(mapElement.dataset.lat);
        const longitude = Number(mapElement.dataset.lng);

        // Vérifier les coordonnées
        if (!Number.isFinite(latitude) ||
            !Number.isFinite(longitude) ||
            latitude < -90 || latitude > 90 ||
            longitude < -180 || longitude > 180) {

            mapElement.textContent = "Coordonnées GPS invalides.";
            return;
        }

        // Initialisation
        const map = L.map("map").setView(
            [latitude, longitude],
            16
        );

        // Fond OpenStreetMap
        L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {

            maxZoom: 19,

            attribution: "&copy; Mora trano"

        }).addTo(map);


        // Marqueur
        const marker = L.marker([
            latitude,
            longitude
        ]).addTo(map);


        // Popup sécurisée avec le titre affiché dans le H1
        const popup = document.createElement("div");

        const titre = document.querySelector(".page-heading h1");

        const titrePopup = document.createElement("strong");

        titrePopup.textContent = titre ? titre.textContent : "Maison";

        popup.appendChild(titrePopup);

        marker.bindPopup(popup).openPopup();

    })();
    /* =====================================
    VALIDATION DES DATES DE RESERVATION
 ===================================== */

 const dateDebut = document.getElementById("dateDebut");
 const dateFin = document.getElementById("dateFin");

 const aujourdHui = new Date();

 const annee = aujourdHui.getFullYear();
 const mois = String(aujourdHui.getMonth() + 1).padStart(2, "0");
 const jour = String(aujourdHui.getDate()).padStart(2, "0");

 const dateMinimum = `${annee}-${mois}-${jour}`;

 dateDebut.min = dateMinimum;

 dateDebut.addEventListener("change", function() {

     dateFin.min = dateDebut.value;

     if (dateFin.value && dateFin.value <= dateDebut.value) {
         dateFin.value = "";
     }

 });

 document.querySelector(".reservation-form").addEventListener("submit", function(e) {

     if (dateFin.value <= dateDebut.value) {

         e.preventDefault();

         alert("La date de fin doit être après la date de début.");

     }

 });

</script>


<!-- FOOTER -->

<footer class="footer">

    Trano <span>Mora</span> &copy; 2026 -
    Votre maison, votre confort.

</footer>

</body>
</html>