<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Maison" %>
<%

//if (session.getAttribute("email") == null) {
 //response.sendRedirect("login.jsp");
 //return;
//}

%>
<%!
 


    // Protège l'affichage contre les caractères spéciaux (<, >, ", ', &)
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
%>

<%
    String ctx = request.getContextPath();      // Le lien pass vers le chemin de projet ex: moratrano/
                                               // esc()  : si le texte contient un sripte il excecute automatique ,au lieu d'afficher le texte
    @SuppressWarnings("unchecked")             // Suppression de l'avertissement .
    
    List<Maison> maisons = (List<Maison>) request.getAttribute("maisons");
%>






<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mora Trano | Trouvez votre maison idéale</title>

    <!-- CSS du projet -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <!-- CSS de Leaflet -->
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">

     
</head>
<body>

    <!-- NAVIGATION -->
    <header class="navbar">
        <a href="<%= ctx %>/accueil" class="logo">
            <span class="logo-icon">⌂</span>
            <span>Mora <strong>Trano</strong></span>
        </a>

        <nav>
            <a href="<%= ctx %>/accueil" class="active">Accueil</a>
           <% if ("ADMIN".equals(session.getAttribute("role"))) { %>

            <a href="<%= request.getContextPath() %>/admin.jsp">
              Administration
             </a>

           <% } %>
            <a href="#maisons">Maisons</a>
            <a href="#carte">Carte</a>
            <a href="#apropos">À propos</a>
            <a href="#contact">Contact</a>
        </nav>

        <div class="nav-actions">
            <a href="<%= ctx %>/login.jsp" class="btn-login">Connexion</a>
            <a href="<%= ctx %>/inscription.jsp" class="btn-register">Inscription</a>
        </div>
    </header>

    <main>

        <!-- SECTION PRINCIPALE -->
        <section class="hero">
            <div class="hero-content">
                <span class="hero-tag">VOTRE PARTENAIRE IMMOBILIER À MADAGASCAR</span>
                <h1>
                    Trouvez votre maison idéale
                    <span>avec Mora Trano.</span>
                </h1>
                <p>
                    Découvrez des maisons à louer, explorez leur
                    emplacement et trouvez votre prochain chez-vous.
                </p>
                <a href="#maisons" class="btn-primary">Découvrir les maisons</a>
            </div>
        </section>

       <!-- SECTION CARTE -->
<section class="map-section" id="carte">

    <div class="section-heading">
        <div>
            <span class="section-tag">EXPLOREZ</span>
            <h2>Les maisons à louer</h2>
            <p>Retrouvez les logements disponibles sur notre carte interactive.</p>
        </div>
    </div>

    <div class="map-layout">

        <!-- CARTE : 90% -->
        <div class="map-container">

            <div id="map"></div>

            <!-- LÉGENDE À L'INTÉRIEUR DE LA CARTE -->
            <div class="map-legend">
                <span><i class="green"></i> Disponible</span>
                <span><i class="orange"></i> Réservée</span>
            </div>

        </div>

        <!-- RECHERCHE VERTICALE : 10% -->
        <aside class="map-search">

            <h3>Recherche</h3>

            <form class="search-form">

                <label>Ville ou quartier</label>
                <input type="text" placeholder="Localisation">

                <label>Type de logement</label>
                <select>
                    <option value="">Tous les types</option>
                    <option>Maison</option>
                    <option>Villa</option>
                    <option>Appartement</option>
                </select>

                <label>Prix maximum</label>
                <input type="number" placeholder="Prix en Ar">

                <button type="button">Rechercher</button>

            </form>

        </aside>

    </div>

</section>
        <section class="houses-section" id="maisons">
            <div class="section-heading">
                <div>
                    <span class="section-tag">NOS LOGEMENTS</span>
                    <h2>Découvrez nos maisons</h2>
                    <p>Des logements sélectionnés pour votre confort.</p>
                </div>
                <a href="<%= ctx %>/maisons.jsp" class="see-all">Voir toutes les maisons →</a>
            </div>

            <div class="houses-grid">
<%
    if (maisons != null && !maisons.isEmpty()) {
        for (Maison maison : maisons) {

            // Photo
            String photo = estVide(maison.getUrlPhoto())
                    ? ctx + "/assets/images/maison1.jpg"
                    : maison.getUrlPhoto();

            // Localisation : "Quartier, Ville"
            String localisation = "";
            if (!estVide(maison.getQuartier())) {
                localisation = maison.getQuartier();
            }
            if (!estVide(maison.getVille())) {
                localisation += (localisation.isEmpty() ? "" : ", ") + maison.getVille();
            }
%>
                <article class="house-card">
                    <div class="house-image">
                        <img src="<%= esc(photo) %>" alt="<%= esc(maison.getTitre()) %>">       
                        <span class="badge">Disponible</span>
                    </div>

                    <div class="house-info">
                        <span class="house-location"><%= esc(localisation) %></span>

                        <h3><%= esc(maison.getTitre()) %></h3>

                        <p><%= esc(maison.getDescription()) %></p>

                        <div class="house-details">
                            <span><%= esc(maison.getNbChambres()) %> chambres</span>
                            <span><%= esc(maison.getSuperficie()) %> m²</span>
                        </div>

                        <div class="house-footer">
                            <strong>
                                <%= esc(maison.getPrix()) %> <%= esc(maison.getDevise()) %>
                                <small>/ mois</small>
                            </strong>
                            <a href="<%= ctx %>/detail-maison?id=<%= maison.getIdMaison() %>">Voir détails</a>
                        </div>
                    </div>
                </article>
<%
        }
    } else {
%>
                <p class="empty-message">Aucune maison disponible pour le moment.</p>
<%
    }
%>
            </div>
        </section>

    </main>
    
    
    
    
    
    
    
    
    <!-- DONNÉES DES MAISONS POUR LA CARTE -->
<script>
    window.maisons = [
        <%
            if (maisons != null) {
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
            prix: "<%= maison.getPrix() %>",
            devise: "<%= esc(maison.getDevise()) %>",
            latitude: <%= maison.getLatitude().toPlainString() %>,
            longitude: <%= maison.getLongitude().toPlainString() %>,
            status: "<%= esc(maison.getStatus()) %>"
        }
        <%
                    }
                }
            }
        %>
    ];
</script>
    
    
    
    
    
    
    
    
    
    

    <!-- PIED DE PAGE -->
    <footer id="contact">
        <div class="footer-logo">Mora <strong>Trano</strong></div>
        <p>Trouvez votre maison idéale à Madagascar.</p>
        <p>© 2026 Mora Trano. Tous droits réservés.</p>
    </footer>

    <!-- JavaScript Leaflet -->
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>

    <!-- JavaScript du projet -->
    <script src="<%= ctx %>/assets/js/map.js"></script>
    <script>
    window.contextPath = "<%= ctx %>";
    
   </script>
   <script>
    console.log("Maisons reçues :", window.maisons);
    console.log("Nombre de maisons :", window.maisons.length);
</script>

</body>
</html>
