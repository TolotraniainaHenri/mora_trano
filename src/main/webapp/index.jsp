<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Maison" %>

<%!
// Protection contre les caractères HTML spéciaux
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
String ctx = request.getContextPath();


@SuppressWarnings("unchecked")       // on abandonne le Warning
List<Maison> maisons = (List<Maison>) request.getAttribute("maisons");


%>

<!DOCTYPE html>

<html lang="fr">

<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Mora Trano | Trouvez votre maison idéale</title>

<meta name="description"
      content="Découvrez Mora Trano, votre plateforme de location de maisons à Madagascar.">

<link rel="stylesheet"
      href="<%= ctx %>/assets/css/index.css">
</head>
<body>

<!-- =========================
     NAVIGATION
========================== -->

<header class="navbar">

    <a href="<%= ctx %>/accueil" class="logo">

        <span class="logo-icon">⌂</span>

        <span>
            Mora <strong>Trano</strong>
        </span>

    </a>

    <nav>

        <a href="<%= ctx %>/accueil" class="active">
            Accueil
        </a>

        <a href="#maisons">
            Maisons
        </a>

        <a href="#apropos">
            À propos
        </a>

        <a href="#contact">
            Contact
        </a>

    </nav>

    <div class="nav-actions">

        <a href="<%= ctx %>/login.jsp"
           class="btn-login">
            Connexion
        </a>

        <a href="<%= ctx %>/inscription.jsp"
           class="btn-register">
            Inscription
        </a>

    </div>

</header>


<main>

    <!-- =========================
         SECTION ACCUEIL
    ========================== -->

    <section class="hero-home"
        style="background-image:
        linear-gradient(
            90deg,
            rgba(17,17,17,0.95),
            rgba(17,17,17,0.45)
        ),
        url('<%= ctx %>/assets/images/accueil.png');">

        <div class="hero-home-content">

            <span class="hero-tag">
                VOTRE PARTENAIRE IMMOBILIER À MADAGASCAR
            </span>

            <h1>
                Trouvez votre maison idéale
                <span>avec Mora Trano.</span>
            </h1>

            <p>
                Découvrez des maisons à louer, explorez
                les possibilités  et trouvez facilement
                votre prochain chez-vous.
            </p>

            <div class="hero-buttons">

                <a href="<%= ctx %>/inscription.jsp"
                   class="btn-register">
                    Créer un compte
                </a>

                <a href="<%= ctx %>/login.jsp"
                   class="btn-login">
                    Se connecter
                </a>

            </div>

        </div>

    </section>


    <!-- =========================
         MAISONS EN VEDETTE
    ========================== -->

    <section class="houses-section" id="maisons">

        <div class="section-heading">

            <div>

                <span class="section-tag">
                    NOS LOGEMENTS
                </span>

                <h2>
                    Découvrez nos maisons
                </h2>

                <p>
                    Des logements pour trouver
                    votre prochain chez-vous.
                </p>

            </div>

            <a href="<%= ctx %>/login.jsp"
               class="see-all">
                Accéder à la plateforme →
            </a>

        </div>


        <div class="houses-grid">

            <%
                if (maisons != null && !maisons.isEmpty()) {

                    for (Maison maison : maisons) {

                        String photo = estVide(maison.getUrlPhoto()) ? ctx + "/assets/images/maison1.jpg"
                        		                                       : maison.getUrlPhoto();
                       
                        String localisation = "";

                        if (!estVide(maison.getQuartier())) {
                            localisation = maison.getQuartier();
                        }

                        if (!estVide(maison.getVille())) {
                            localisation += (localisation.isEmpty() ? "" : ", ")
                                		    + maison.getVille();
                                 }
            %>

            <article class="house-card">

                <div class="house-image">

                    <img
                        src="<%= esc(photo) %>"
                        alt="<%= esc(maison.getTitre()) %>">

                    <span class="badge">
                        Découvrez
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

                        <a href="<%= ctx %>/login.jsp">
                            En savoir plus →
                        </a>

                    </div>

                </div>

            </article>

            <%
                    }

                } else {
            %>

                <p class="empty-message">
                    Nos maisons seront bientôt disponibles.
                    Revenez nous visiter !
                </p>

            <%
                }
            %>

        </div>

    </section>


    <!-- =========================
         À PROPOS
    ========================== -->

    <section class="houses-section" id="apropos">

        <div class="section-heading">

            <div>

                <span class="section-tag">
                    À PROPOS DE NOUS
                </span>

                <h2>
                    Bienvenue chez Mora Trano
                </h2>

                <p>
                    Mora Trano facilite la découverte
                    de logements à louer à Madagascar.
                </p>

            </div>

        </div>

    </section>

</main>


<!-- =========================
     PIED DE PAGE
========================== -->

<footer id="contact">

    <div class="footer-logo">
        Mora <strong>Trano</strong>
    </div>

    <p>
        Trouvez votre maison idéale à Madagascar.
    </p>

    <div class="footer-contact">

        <p>
            Téléphone :
            <a href="tel:+261346046026">
                +261 34 60 460 26
            </a>
        </p>

        <p>
            Email :
            <a href="mailto:henritolotraniaina@gmail.com">
                henritolotraniaina@gmail.com
            </a>
        </p>

        <p>
            Facebook :
            <a href="https://www.facebook.com/moratrano"
               target="_blank"
               rel="noopener noreferrer">
                Mora Trano
            </a>
        </p>

    </div>

    <p>
        © 2026 Mora Trano. Tous droits réservés.
    </p>

</footer>

</body>

</html>
