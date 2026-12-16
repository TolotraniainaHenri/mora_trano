
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Maison" %>






<%response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
  response.setHeader("Pragma", "no-cache");
  response.setDateHeader("Expires", 0); %>
<%!
    // Protection contre les caractères HTML dangereux
    private String esc(Object valeur) {
        if (valeur == null) return "";

        String s = String.valueOf(valeur);

        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }





    private boolean estVide(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String statutClasse(String statut) {
        if (statut == null) return "other";

        String s = statut.toUpperCase();

        if (s.equals("DISPONIBLE")) return "available";
        if (s.contains("RESERV")) return "reserved";

        return "other";
    }

    private String statutLibelle(String statut) {
        if (statut == null || statut.trim().isEmpty()) return "Inconnu";

        String s = statut.toUpperCase();

        if (s.equals("DISPONIBLE")) return "Disponible";
        if (s.contains("RESERV")) return "Réservée";

        return statut;
    }
%>



<%
    String ctx = request.getContextPath();

    // Vérification de la session
    String email = (String) session.getAttribute("email");
    String role = (String) session.getAttribute("role");
    String statutUtilisateur = (String) session.getAttribute("statut");

    if (email == null || !"UTILISATEUR".equals(role)
            || !"ACTIF".equalsIgnoreCase(statutUtilisateur)) {

        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    // Récupération des maisons transmises par le Servlet
    @SuppressWarnings("unchecked")
    List<Maison> maisons =  (List<Maison>) request.getAttribute("maisons");

    if (maisons == null) {
        maisons = java.util.Collections.emptyList();
    }

    // Statistiques transmises par le Servlet
    Integer totalMaisons = (Integer) request.getAttribute("totalMaisons");
    Integer maisonsDisponibles = (Integer) request.getAttribute("maisonsDisponibles");
    Integer maisonsReservees = (Integer) request.getAttribute("maisonsReservees");

    int total = totalMaisons != null ? totalMaisons : 0;
    int disponibles = maisonsDisponibles != null ? maisonsDisponibles : 0;
    int reservees = maisonsReservees != null ? maisonsReservees : 0;
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Mora Trano | Espace utilisateur</title>

    <!-- Leaflet CSS -->
    <link rel="stylesheet"
        href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">

    <!-- CSS du dashboard -->
    <link rel="stylesheet"
        href="<%= ctx %>/utilisateur/utilisateur.css">
</head>

<body>

<!-- =====================================
     NAVIGATION
===================================== -->

<header class="navbar">

    <a href="<%= ctx %>/utilisateur/dashboard" class="logo">
        <span class="logo-icon">⌂</span>
        <span>Mora <strong>Trano</strong></span>
    </a>

    <nav>
        <a href="<%= ctx %>/utilisateur/dashboard" class="active">
            Accueil
        </a>

        <a href="#maisons">Maisons</a>

        <a href="#carte">Carte</a>

       <a href="${pageContext.request.contextPath}/MesReservationsServlet">
          Mes réservations
       </a>

        <a href="#contact">Contact</a>
    </nav>

    <div class="nav-actions">

        <a href="<%= ctx %>/utilisateur/profil"
            class="btn-login">
            Mon profil
        </a>

        <a href="<%= ctx %>/logout.jsp"
            class="btn-register">
            Déconnexion
        </a>

    </div>

</header>


<main>

    <!-- =====================================
         HERO
    ====================================== -->

    <section class="hero">

        <div class="hero-content">

            <span class="hero-tag">
                BIENVENUE CHEZ MORA TRANO
            </span>

            <h1>
                Trouvez votre maison idéale
                <span>avec Mora Trano.</span>
            </h1>

            <p>
                Découvrez nos logements, explorez leurs emplacements
                et trouvez votre prochain chez-vous à Madagascar.
            </p>

            <a href="#maisons" class="btn-primary">
                Découvrir les maisons
            </a>

        </div>

    </section>


    <!-- =====================================
         STATISTIQUES
    ====================================== -->

    <section class="user-stats">

        <div class="stats-heading">

            <span class="section-tag">NOS LOGEMENTS</span>

            <h2>Vue d'ensemble des maisons</h2>

            <p>
                Découvrez les logements enregistrés sur Mora Trano.
            </p>

        </div>

        <div class="stats-grid">

            <!-- TOTAL -->

            <div class="stat-card stat-total">

                <div class="stat-icon">⌂</div>

                <div class="stat-info">

                    <h3 class="stat-number"
                        data-count="<%= total %>">0</h3>

                    <p>Total des maisons</p>

                </div>

            </div>


            <!-- DISPONIBLES -->

            <div class="stat-card stat-available">

                <div class="stat-icon">✓</div>

                <div class="stat-info">

                    <h3 class="stat-number"
                        data-count="<%= disponibles %>">0</h3>

                    <p>Maisons disponibles</p>

                </div>

            </div>


            <!-- RESERVEES -->

            <div class="stat-card stat-reserved">

                <div class="stat-icon">⌕</div>

                <div class="stat-info">

                    <h3 class="stat-number"
                        data-count="<%= reservees %>">0</h3>

                    <p>Maisons déjà réservées</p>

                </div>

            </div>

        </div>

    </section>


    <!-- =====================================
         CARTE ET RECHERCHE
    ====================================== -->

    <section class="map-section" id="carte">

        <div class="section-heading">

            <div>

                <span class="section-tag">EXPLOREZ</span>

                <h2>Localisez nos maisons</h2>

                <p>
                    Retrouvez les logements disponibles et réservés
                    sur notre carte interactive.
                </p>

            </div>

        </div>


        <div class="map-layout">

            <!-- CARTE -->

            <div class="map-container">

                <div id="map"></div>

                <div class="map-legend">

                    <span>
                        <i class="green"></i>
                        Disponible
                    </span>

                    <span>
                        <i class="orange"></i>
                        Réservée
                    </span>

                    <span>
                        <i class="gray"></i>
                        Autre statut
                    </span>

                </div>

            </div>


            <!-- RECHERCHE -->

            <aside class="map-search">

                <h3>Recherche</h3>

                <form class="search-form">

                    <label for="localisation">
                        Ville ou quartier
                    </label>

                    <input
                        type="text"
                        id="localisation"
                        placeholder="Ex : Antananarivo">


                    <label for="typeMaison">
                        Type de logement
                    </label>

                    <select id="typeMaison">

                        <option value="">Tous les types</option>

                        <option value="Maison">Maison</option>

                        <option value="Villa">Villa</option>

                        <option value="Appartement">Appartement</option>

                    </select>


                    <label for="prixMaximum">
                        Prix maximum
                    </label>

                    <input
                        type="number"
                        id="prixMaximum"
                        placeholder="Prix en Ariary"
                        min="0">


                    <button type="submit">
                        Rechercher
                    </button>

                </form>

            </aside>

        </div>

    </section>


    <!-- =====================================
         LISTE DES MAISONS
    ====================================== -->

    <section class="houses-section" id="maisons">

        <div class="section-heading">

            <div>

                <span class="section-tag">NOS LOGEMENTS</span>

                <h2>Découvrez nos maisons</h2>

                <p>
                    Des logements sélectionnés pour votre confort.
                </p>

            </div>

        </div>
        

        <div class="houses-grid">

<%
    if (!maisons.isEmpty()) {

        for (Maison maison : maisons) {

            // Photo
            String photo = estVide(maison.getUrlPhoto())
                ? ctx + "/assets/image/accueil.png"
                : maison.getUrlPhoto();

            // Localisation
            String localisation = "";

            if (!estVide(maison.getQuartier())) {
                localisation = maison.getQuartier();
            }

            if (!estVide(maison.getVille())) {
                localisation += (localisation.isEmpty() ? "" : ", ")
                        + maison.getVille();
            }

            // Statut
            String classe = statutClasse(maison.getStatus());
            String libelle = statutLibelle(maison.getStatus());
%>

            <article class="house-card">

                <div class="house-image">

                    <img
                        src="<%= esc(photo) %>"
                        alt="<%= esc(maison.getTitre()) %>">

                    <span class="badge <%= classe %>">
                        <%= esc(libelle) %>
                    </span>

                </div>


                <div class="house-info">

                    <span class="house-location">
                        <%= esc(localisation) %>
                    </span>

                    <h3>
                        <%= esc(maison.getTitre()) %>
                    </h3>

                    <p>
                        <%= esc(maison.getDescription()) %>
                    </p>


                    <div class="house-details">

                        <span>
                            <%= esc(maison.getNbChambres()) %>
                            chambres
                        </span>

                        <span>
                            <%= esc(maison.getSuperficie()) %>
                            m²
                        </span>

                    </div>


                    <div class="house-footer">

                        <strong>

                            <%= esc(maison.getPrix()) %>
                            <%= esc(maison.getDevise()) %>

                            <small>/ mois</small>

                        </strong>


                        <a href="<%= ctx %>/detail-maison?id=<%= maison.getIdMaison() %>">

                            Voir détails

                        </a>

                    </div>

                </div>

            </article>

<%
        }

    } else {
%>

            <p class="empty-message">
                Aucune maison enregistrée pour le moment.
            </p>

<%
    }
%>

        </div>

    </section>

</main>


<!-- =====================================
     DONNEES DES MAISONS POUR JAVASCRIPT
===================================== -->

<script>
    window.contextPath = "<%= ctx %>";

    window.maisons = [

<%
    boolean premier = true;

    for (Maison maison : maisons) {

        if (maison.getLatitude() != null
                && maison.getLongitude() != null) {

            if (!premier) {
                out.print(",");
            }

            premier = false;
%>

        {
            id: <%= maison.getIdMaison() %>,

            titre: "<%= esc(maison.getTitre()) %>",

            ville: "<%= esc(maison.getVille()) %>",

            quartier: "<%= esc(maison.getQuartier()) %>",

            prix: "<%= maison.getPrix() != null
                    ? maison.getPrix().toPlainString() : "0" %>",

            devise: "<%= esc(maison.getDevise()) %>",

            latitude: <%= maison.getLatitude().toPlainString() %>,

            longitude: <%= maison.getLongitude().toPlainString() %>,

            status: "<%= esc(maison.getStatus()) %>"
        }

<%
        }
    }
%>

    ];
</script>


<!-- =====================================
     FOOTER
===================================== -->

<footer id="contact">

    <div class="footer-logo">
        Mora <strong>Trano</strong>
    </div>

    <p>
        Trouvez votre maison idéale à Madagascar.
    </p>

    <p>
        © 2026 Mora Trano. Tous droits réservés.
    </p>

</footer>


<!-- =====================================
     JAVASCRIPT
===================================== -->

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>

<script src="<%= ctx %>/utilisateur/utilisateur.js"></script>

</body>
</html>