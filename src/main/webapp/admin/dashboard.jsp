
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Maison" %>

<%!
    private String esc(Object valeur) {
        if (valeur == null) return "";

        return String.valueOf(valeur)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
%>

<%
    String ctx = request.getContextPath();

    String email = (String) session.getAttribute("email");
    String role = (String) session.getAttribute("role");
    String statut = (String) session.getAttribute("statut");

    // Protection supplémentaire de la page
    if (email == null || !"ADMIN".equals(role)
            || !"ACTIF".equals(statut)) {

        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    Integer totalMaisons =
        (Integer) request.getAttribute("totalMaisons");

    Integer maisonsDisponibles =
        (Integer) request.getAttribute("maisonsDisponibles");

    Integer maisonsReservees =
        (Integer) request.getAttribute("maisonsReservees");

    Integer totalUtilisateurs =
        (Integer) request.getAttribute("totalUtilisateurs");

    Integer totalProprietaires =
        (Integer) request.getAttribute("totalProprietaires");

    Integer totalAdmins =
        (Integer) request.getAttribute("totalAdmins");

    List<Maison> dernieresMaisons =
        (List<Maison>) request.getAttribute("dernieresMaisons");

    List<Maison> maisonsCarte =
        (List<Maison>) request.getAttribute("maisonsCarte");
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Administration | Mora Trano</title>

    <link rel="stylesheet"
          href="<%= ctx %>/assets/css/admin-dashboard.css">

    <!-- Leaflet   pour le map--> 
    <link rel="stylesheet"
          href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">

</head>

<body>

<div class="dashboard-container">

    <!-- SIDEBAR -->
    <aside class="sidebar">

        <a href="<%= ctx %>/adminDashboard" class="brand">
            <span class="brand-icon">⌂</span>
            <span>Mora <strong>Trano</strong></span>
        </a>

        <div class="sidebar-label">
            MENU PRINCIPAL
        </div>

        <nav class="sidebar-menu">

            <a href="<%= ctx %>/admin/dashboard"
               class="menu-link active">
                <span>▦</span>
                Tableau de bord
            </a>
             <a href="<%= request.getContextPath() %>/adminMaison"
  		          class="menu-link">
  	             <i class="fas fa-house"></i>
  			    <span>Gestion des maisons</span>
			</a>
            <a href="<%= request.getContextPath() %>/admin/photos"
  		          class="menu-link">
  	             <i class="fas fa-house"></i>
  			    <span>Gestion des Photos</span>
			</a>
            <a href="<%= ctx %>/adminUtilisateur"
               class="menu-link">
                <span>♙</span>
                Gestion des Utilisateurs
            </a>

            <a href="<%= ctx %>/adminProprietaire"
               class="menu-link">
                <span>♧</span>
                Propriétaires
            </a>

            <a href="<%= ctx %>/admin/reservations"
               class="menu-link">
                <span>▤</span>
                Réservations
            </a>

        </nav>

        <div class="sidebar-bottom">

            <div class="admin-card">
                <div class="admin-avatar">A</div>

                <div>
                    <strong>Administrateur</strong>
                    <small>ADMIN</small>
                </div>
            </div>

       <a href="<%= ctx %>/logout.jsp" class="logout-link">
          ↪ Déconnexion
       </a>


        </div>

    </aside>


    <!-- CONTENU -->
    <main class="main-content">

        <!-- HEADER -->
        <header class="topbar">

            <div>
                <h1>Tableau de bord</h1>
                <p>Bienvenue dans votre espace d'administration.</p>
            </div>

            <div class="topbar-profile">

                <div class="profile-avatar">A</div>

                <div>
                    <strong>Administrateur</strong>
                    <small><%= esc(email) %></small>
                </div>

            </div>

        </header>


        <!-- STATISTIQUES -->
        <section class="stats-grid">

            <article class="stat-card">

                <div class="stat-icon orange">⌂</div>

                <div>
                    <p>Total des maisons</p>
                    <h2><%= totalMaisons != null ? totalMaisons : 0 %></h2>
                    <small>Maisons enregistrées</small>
                </div>

            </article>


            <article class="stat-card">

                <div class="stat-icon green">✓</div>

                <div>
                    <p>Maisons disponibles</p>
                    <h2><%= maisonsDisponibles != null ? maisonsDisponibles : 0 %></h2>
                    <small>Logements disponibles</small>
                </div>

            </article>


            <article class="stat-card">

                <div class="stat-icon red">▣</div>

                <div>
                    <p>Maisons réservées</p>
                    <h2><%= maisonsReservees != null ? maisonsReservees : 0 %></h2>
                    <small>Logements réservés</small>
                </div>

            </article>


            <article class="stat-card">

                <div class="stat-icon blue">♙</div>

                <div>
                    <p>Utilisateurs</p>
                    <h2><%= totalUtilisateurs != null ? totalUtilisateurs : 0 %></h2>
                    <small>Comptes enregistrés</small>
                </div>

            </article>

        </section>


        <!-- UTILISATEURS -->
        <section class="user-summary">

            <div>
                <span class="summary-icon">♧</span>

                <div>
                    <small>Propriétaires</small>
                    <h3><%= totalProprietaires != null ? totalProprietaires : 0 %></h3>
                </div>
            </div>

            <div>
                <span class="summary-icon">♙</span>

                <div>
                    <small>Administrateurs</small>
                    <h3><%= totalAdmins != null ? totalAdmins : 0 %></h3>
                </div>
            </div>

        </section>


        <!-- CARTE -->
        <section class="content-card map-card">

            <div class="section-header">

                <div>
                    <h2>Localisation des maisons</h2>
                    <p>Emplacement géographique des logements enregistrés.</p>
                </div>

                <span class="map-badge">CARTE INTERACTIVE</span>

            </div>

            <div id="map"></div>

            <!-- Données des maisons pour JavaScript -->
            <div id="maisons-data" hidden>

                <%
                    if (maisonsCarte != null) {
                        for (Maison maison : maisonsCarte) {
                %>

                    <div class="map-house"
                         data-lat="<%= maison.getLatitude() %>"
                         data-lng="<%= maison.getLongitude() %>"
                         data-title="<%= esc(maison.getTitre()) %>"
                         data-ville="<%= esc(maison.getVille()) %>"
                         data-quartier="<%= esc(maison.getQuartier()) %>"
                         data-status="<%= esc(maison.getStatus()) %>">
                    </div>

                <%
                        }
                    }
                %>

            </div>

        </section>


        <!-- DERNIÈRES MAISONS -->
        <section class="content-card houses-card">

            <div class="section-header">

                <div>
                    <h2>Dernières maisons ajoutées</h2>
                    <p>Les cinq dernières maisons enregistrées.</p>
                </div>

                <a href="<%= ctx %>/adminMaison"
                   class="view-all">
                    Voir tout →
                </a>

            </div>


            <div class="table-responsive">

                <table>

                    <thead>
                        <tr>
                            <th>Maison</th>
                            <th>Localisation</th>
                            <th>Prix</th>
                            <th>Statut</th>
                        </tr>
                    </thead>

                    <tbody>

                    <%
                        if (dernieresMaisons != null
                                && !dernieresMaisons.isEmpty()) {

                            for (Maison maison : dernieresMaisons) {

                                String localisation =
                                    maison.getQuartier() == null
                                    ? ""
                                    : maison.getQuartier();

                                if (maison.getVille() != null) {
                                    localisation +=
                                        (localisation.isEmpty() ? "" : ", ")
                                        + maison.getVille();
                                }

                                String status =
                                    maison.getStatus() == null
                                    ? ""
                                    : maison.getStatus();

                                String classeStatus = "";

                                if ("DISPONIBLE".equalsIgnoreCase(status)) {
                                    classeStatus = "available";
                                } else if (status.toUpperCase().contains("RESERV")) {
                                    classeStatus = "reserved";
                                } else {
                                    classeStatus = "other";
                                }
                    %>

                        <tr>

                            <td>
                                <strong><%= esc(maison.getTitre()) %></strong>
                                <small>#<%= maison.getIdMaison() %></small>
                            </td>

                            <td><%= esc(localisation) %></td>

                            <td>
                                <strong><%= esc(maison.getPrix()) %></strong>
                                <small><%= esc(maison.getDevise()) %></small>
                            </td>

                            <td>
                                <span class="status-badge <%= classeStatus %>">
                                    <%= esc(status) %>
                                </span>
                            </td>

                        </tr>

                    <%
                            }

                        } else {
                    %>

                        <tr>
                            <td colspan="4" class="empty-row">
                                Aucune maison enregistrée.
                            </td>
                        </tr>

                    <%
                        }
                    %>

                    </tbody>

                </table>

            </div>

        </section>


        <footer class="dashboard-footer">
            © 2026 Mora Trano — Administration
        </footer>

    </main>

</div>


<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>

<script>
    window.MORA_TRANO_CONTEXT = "<%= ctx %>";
</script>

<script src="<%= ctx %>/assets/js/admin-dashboard.js"></script>

</body>
</html>
