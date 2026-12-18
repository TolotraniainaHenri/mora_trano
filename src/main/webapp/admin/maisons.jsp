<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Maison" %>

<%!
public String escapeHtml(String value) {
    if (value == null) return "";

    return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
}

public String formatPrix(java.math.BigDecimal prix, String devise) {
    if (prix == null) return "Prix non défini";
    return String.format("%,.0f", prix) + " " +
           (devise == null ? "MGA" : escapeHtml(devise));
}

%>

<%
// Vérification de sécurité
String email = (String) session.getAttribute("email");
String role = (String) session.getAttribute("role");
String statut = (String) session.getAttribute("statut");

if (email == null || !"ADMIN".equals(role) || !"ACTIF".equals(statut)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
}

List<Maison> maisons = (List<Maison>) request.getAttribute("maisons");

if (maisons == null) {
    maisons = new java.util.ArrayList<>();
}

int totalMaisons = request.getAttribute("totalMaisons") != null
    ? (Integer) request.getAttribute("totalMaisons") : 0;

long maisonsDisponibles = request.getAttribute("maisonsDisponibles") != null
    ? (Long) request.getAttribute("maisonsDisponibles") : 0L;

long maisonsReservees = request.getAttribute("maisonsReservees") != null
    ? (Long) request.getAttribute("maisonsReservees") : 0L;

long maisonsDesactivees = request.getAttribute("maisonsDesactivees") != null
    ? (Long) request.getAttribute("maisonsDesactivees") : 0L;


%>

<!DOCTYPE html>

<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">


<title>Gestion des maisons | Mora Trano Admin</title>

<link rel="stylesheet"
      href="<%= request.getContextPath() %>/assets/css/admin-maisons.css">

<link rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">


</head>

<body>

<div class="admin-container">


<!-- SIDEBAR -->
<aside class="sidebar">

    <div class="brand">
        <div class="brand-icon">
            <i class="fas fa-house"></i>
        </div>
        <span>Mora <strong>Trano</strong></span>
    </div>

    <div class="menu-title">MENU PRINCIPAL</div>

    <nav class="sidebar-menu">

        <a href="<%= request.getContextPath() %>/adminDashboard"
           class="menu-link">
            <i class="fas fa-chart-pie"></i>
            <span>Dashboard</span>
        </a>

        <a href="<%= request.getContextPath() %>/adminUtilisateur"
           class="menu-link">
            <i class="fas fa-users"></i>
            <span>Utilisateurs</span>
        </a>

        <a href="<%= request.getContextPath() %>/admin/proprietaires"
           class="menu-link">
            <i class="fas fa-user-tie"></i>
            <span>Propriétaires</span>
        </a>

        <a href="<%= request.getContextPath() %>/adminMaison"
           class="menu-link active">
            <i class="fas fa-house"></i>
            <span>Gestion des maisons</span>
        </a>

        <a href="<%= request.getContextPath() %>/admin/reservations"
           class="menu-link">
            <i class="fas fa-calendar-check"></i>
            <span>Réservations</span>
        </a>

    </nav>

    <div class="sidebar-bottom">

        <div class="admin-profile">
            <div class="profile-avatar">
                <i class="fas fa-user-shield"></i>
            </div>

            <div class="profile-info">
                <strong>Administrateur</strong>
                <span><%= escapeHtml(email) %></span>
            </div>
        </div>

        <a href="<%= request.getContextPath() %>/logout"
           class="logout-link">
            <i class="fas fa-sign-out-alt"></i>
            Déconnexion
        </a>

    </div>

</aside>


<!-- MAIN CONTENT -->
<main class="main-content">

    <header class="topbar">

        <div>
            <h1>Gestion des maisons</h1>
            <p>Gérez et contrôlez toutes les maisons enregistrées.</p>
        </div>

        <div class="topbar-right">
            <div class="admin-badge">
                <i class="fas fa-shield-halved"></i>
                Administrateur
            </div>
        </div>
        <div class="topbar-right">
            <div class="admin-badge">
              <a href="<%= request.getContextPath()%>/admin/maison/ajouter">
                Ajouter Maison
              </a>
            </div>
        </div>

    </header>


    <!-- STATISTIQUES -->
    <section class="stats-grid">

        <div class="stat-card">
            <div class="stat-info">
                <span>Total des maisons</span>
                <h2><%= totalMaisons %></h2>
                <small>Maisons enregistrées</small>
            </div>
            <div class="stat-icon orange">
                <i class="fas fa-house"></i>
            </div>
        </div>

        <div class="stat-card">
            <div class="stat-info">
                <span>Disponibles</span>
                <h2><%= maisonsDisponibles %></h2>
                <small>Prêtes à être louées</small>
            </div>
            <div class="stat-icon green">
                <i class="fas fa-check-circle"></i>
            </div>
        </div>

        <div class="stat-card">
            <div class="stat-info">
                <span>Réservées</span>
                <h2><%= maisonsReservees %></h2>
                <small>Maisons réservées</small>
            </div>
            <div class="stat-icon blue">
                <i class="fas fa-calendar-check"></i>
            </div>
        </div>

        <div class="stat-card">
            <div class="stat-info">
                <span>Désactivées</span>
                <h2><%= maisonsDesactivees %></h2>
                <small>Maisons désactivées</small>
            </div>
            <div class="stat-icon red">
                <i class="fas fa-ban"></i>
            </div>
        </div>

    </section>


    <!-- SECTION MAISONS -->
    <section class="users-section">

        <div class="section-header">
            <div>
                <h2>Liste des maisons</h2>
                <p>Retrouvez toutes les maisons de la plateforme.</p>
            </div>

            <span class="total-badge">
                <%= totalMaisons %> maisons
            </span>
        </div>


        <!-- FILTRES -->
        <div class="filter-bar">

            <div class="search-box">
                <i class="fas fa-search"></i>

                <input type="text"
                       id="searchInput"
                       placeholder="Rechercher une maison, ville, propriétaire...">
            </div>

            <select id="statusFilter">
                <option value="">Tous les statuts</option>
                <option value="DISPONIBLE">Disponible</option>
                <option value="RESERVE">Réservée</option>
                <option value="DESACTIVE">Désactivée</option>
            </select>

            <select id="cityFilter">
                <option value="">Toutes les villes</option>
                <%
                    java.util.Set<String> villes = new java.util.TreeSet<>(
                        String.CASE_INSENSITIVE_ORDER
                    );

                    for (Maison m : maisons) {
                        if (m.getVille() != null && !m.getVille().trim().isEmpty()) {
                            villes.add(m.getVille().trim());
                        }
                    }

                    for (String ville : villes) {
                %>
                    <option value="<%= escapeHtml(ville) %>">
                        <%= escapeHtml(ville) %>
                    </option>
                <%
                    }
                %>
            </select>

        </div>


        <!-- TABLEAU -->
        <div class="table-container">

            <table id="maisonsTable">

                <thead>
                    <tr>
                        <th>MAISON</th>
                        <th>PROPRIÉTAIRE</th>
                        <th>LOCALISATION</th>
                        <th>PRIX</th>
                        <th>STATUT</th>
                        <th>ACTIONS</th>
                    </tr>
                </thead>

                <tbody id="maisonsBody">

                <%
                    if (maisons.isEmpty()) {
                %>

                    <tr>
                        <td colspan="6" class="empty-message">
                            <i class="fas fa-house-circle-xmark"></i>
                            <p>Aucune maison enregistrée.</p>
                        </td>
                    </tr>

                <%
                    } else {
                        for (Maison maison : maisons) {

                            String statusMaison = maison.getStatus() == null
                                ? "" : maison.getStatus().toUpperCase();

                            String classeStatus = "status-other";

                            if (statusMaison.equals("DISPONIBLE")) {
                                classeStatus = "status-active";
                            } else if (statusMaison.contains("RESERV")) {
                                classeStatus = "status-reserved";
                            } else if (statusMaison.contains("DESACTIV")
                                    || statusMaison.equals("INACTIVE")) {
                                classeStatus = "status-inactive";
                            }

                            String villeMaison = maison.getVille() == null
                                ? "" : maison.getVille();

                            String nomProprietaire = maison.getNomProprietaire() == null
                                ? "Non renseigné" : maison.getNomProprietaire();

                            String adresse = maison.getAdresse() == null
                                ? "" : maison.getAdresse();

                            String photo = maison.getUrlPhoto();

                            String photoSrc = (photo == null || photo.trim().isEmpty())
                                ? request.getContextPath() + "/assets/images/maison-default.jpg"
                                : request.getContextPath() + "/" + photo;
                %>

                    <tr class="maison-row"
                        data-search="<%= escapeHtml(
                            (maison.getTitre() == null ? "" : maison.getTitre())
                            + " " + nomProprietaire
                            + " " + villeMaison
                            + " " + maison.getQuartier()
                            + " " + adresse
                        ).toLowerCase() %>"
                        data-status="<%= escapeHtml(statusMaison) %>"
                        data-city="<%= escapeHtml(villeMaison) %>">

                        <td>
                            <div class="maison-info">
                                   <% if (maison.getUrlPhoto() != null && !maison.getUrlPhoto().isEmpty()) { %>
        									<img src="<%= maison.getUrlPhoto() %>"
       											      alt="Photo de la maison"
       												  class="maison-photo">
  									<% } else { %>
    								     <div class="no-photo">Aucune photo</div>
  								    <% } %>
                                <div>
                                    <strong>
                                        <%= escapeHtml(maison.getTitre()) %>
                                    </strong>

                                    <span>
                                        ID #<%= maison.getIdMaison() %>
                                    </span>
                                </div>

                            </div>
                        </td>

                        <td>
                            <div class="owner-info">
                                <strong>
                                    <%= escapeHtml(nomProprietaire) %>
                                </strong>

                                <span>
                                    <%= escapeHtml(maison.getEmailProprietaire()) %>
                                </span>
                            </div>
                        </td>

                        <td>
                            <div class="location-info">
                                <strong>
                                    <%= escapeHtml(villeMaison) %>
                                </strong>

                                <span>
                                    <%= escapeHtml(maison.getQuartier()) %>
                                </span>
                            </div>
                        </td>

                        <td>
                            <strong class="price">
                                <%= formatPrix(maison.getPrix(), maison.getDevise()) %>
                            </strong>
                        </td>

                        <td>
                            <span class="status-badge <%= classeStatus %>">
                                <span class="status-circle"></span>
                                <%= escapeHtml(statusMaison.isEmpty()
                                    ? "NON DÉFINI" : statusMaison) %>
                            </span>
                        </td>

                        <td>
                            <div class="action-buttons">

                                <a href="<%= request.getContextPath() %>/detail-maison?id=<%= maison.getIdMaison() %>"
                                   class="action-btn detail-btn"
                                   title="Voir les détails">
                                    <i class="fas fa-eye"></i>
                                </a>

                                <a href="<%= request.getContextPath() %>/admin/maison/modifier?id=<%= maison.getIdMaison() %>"
                                   class="action-btn edit-btn"
                                   title="Modifier">
                                    <i class="fas fa-pen"></i>
                                </a>

                            </div>
                        </td>

                    </tr>

                <%
                        }
                    }
                %>

                </tbody>

            </table>

            <div id="noResult" class="no-result" style="display:none;">
                <i class="fas fa-search"></i>
                <p>Aucune maison ne correspond à votre recherche.</p>
            </div>

        </div>


        <div class="table-footer">
            <span id="resultCount">
                <%= maisons.size() %> maison(s) affichée(s)
            </span>
        </div>

    </section>

</main>


</div>

<!-- JAVASCRIPT : RECHERCHE ET FILTRES -->

<script>

const searchInput = document.getElementById("searchInput");
const statusFilter = document.getElementById("statusFilter");
const cityFilter = document.getElementById("cityFilter");

const rows = document.querySelectorAll(".maison-row");

const noResult = document.getElementById("noResult");
const resultCount = document.getElementById("resultCount");


// Normalisation : minuscules, suppression des accents
function normaliser(texte) {

    return (texte || "")
        .toString()
        .toLowerCase()
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .trim();

}


// Fonction principale de filtrage
function filtrerMaisons() {

    const recherche = normaliser(searchInput.value);
    const statut = normaliser(statusFilter.value);
    const ville = normaliser(cityFilter.value);

    let compteur = 0;

    rows.forEach(row => {

        const texte = normaliser(row.dataset.search);
        const status = normaliser(row.dataset.status);
        const city = normaliser(row.dataset.city);


        // Recherche textuelle
        const correspondRecherche =
            texte.includes(recherche);


        // Filtrage par statut
        let correspondStatut = true;

        if (statut === "reserve") {

            correspondStatut = status.includes("reserv");

        } else if (statut === "desactive") {

            correspondStatut =
                status.includes("desactiv") ||
                status === "inactive";

        } else if (statut !== "") {

            correspondStatut = status === statut;

        }


        // Filtrage par ville
        const correspondVille =
            ville === "" || city === ville;


        // Combinaison des filtres
        const visible =
            correspondRecherche &&
            correspondStatut &&
            correspondVille;


        // Affichage ou masquage de la ligne
        row.style.display = visible ? "" : "none";


        if (visible) {
            compteur++;
        }

    });


    // Message si aucun résultat
    if (noResult) {

        noResult.style.display =
            rows.length > 0 && compteur === 0
                ? "block"
                : "none";

    }


    // Mise à jour du compteur
    if (resultCount) {

        resultCount.textContent =
            compteur + " maison(s) affichée(s)";

    }

}


// Événements
searchInput.addEventListener("input", filtrerMaisons);

statusFilter.addEventListener("change", filtrerMaisons);

cityFilter.addEventListener("change", filtrerMaisons);


// Initialisation
filtrerMaisons();

</script>
</body> 
</html>
