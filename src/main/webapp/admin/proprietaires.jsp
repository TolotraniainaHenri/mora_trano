
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="mg.tranomora.model.Proprietaire" %>

<%!
    // Protection contre les injections HTML (XSS)
    public String escapeHtml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    // Vérification de sécurité
    String roleSession = (String) session.getAttribute("role");
    String statutSession = (String) session.getAttribute("statut");

    if (session.getAttribute("email") == null
            || !"ADMIN".equals(roleSession)
            || !"ACTIF".equals(statutSession)) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    // Récupération des propriétaires
    List<Proprietaire> proprietaires = (List<Proprietaire>) request.getAttribute("proprietaires");

    if (proprietaires == null) {
        proprietaires = new ArrayList<>();
    }

    // Statistiques
    int totalProprietaires = proprietaires.size();
    int proprietairesActifs = 0;
    int proprietairesInactifs = 0;

    for (Proprietaire p : proprietaires) {
        if ("ACTIF".equalsIgnoreCase(p.getStatut())) {
            proprietairesActifs++;
        } else {
            proprietairesInactifs++;
        }
    }
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Gestion des propriétaires | Mora Trano</title>

    <link rel="stylesheet"
        href="<%= request.getContextPath() %>/assets/css/admin-proprietaires.css">
</head>

<body>

<div class="admin-container">

    <!-- SIDEBAR -->
    <aside class="sidebar">

        <div class="brand">
            <div class="brand-icon">M</div>

            <div>
                <h2>MORA TRANO</h2>
                <span>Administration</span>
            </div>
        </div>

        <div class="sidebar-menu">

            <p class="menu-title">MENU PRINCIPAL</p>

            <a href="<%= request.getContextPath() %>/adminDashboard"
                class="menu-link">
                <span>▦</span>
                Tableau de bord
            </a>

            <a href="<%= request.getContextPath() %>/adminUtilisateur"
                class="menu-link">
                <span>♙</span>
                Utilisateurs
            </a>

            <a href="<%= request.getContextPath() %>/admin/proprietaires"
                class="menu-link active">
                <span>⌂</span>
                Propriétaires
            </a>

            <a href="<%= request.getContextPath() %>/adminMaison"
                class="menu-link">
                <span>⌂</span>
                Maisons
            </a>

            <a href="<%= request.getContextPath() %>/admin/reservations"
                class="menu-link">
                <span>▤</span>
                Réservations
            </a>

        </div>

        <!-- PROFIL ADMINISTRATEUR -->
        <div class="sidebar-bottom">

            <div class="admin-profile">

                <div class="profile-avatar">A</div>

                <div>
                    <strong>Administrateur</strong>
                    <small>Compte ADMIN</small>
                </div>

            </div>

            <a href="<%= request.getContextPath() %>/logout"
                class="logout-link">
                ↪ Déconnexion
            </a>

        </div>

    </aside>


    <!-- CONTENU PRINCIPAL -->
    <main class="main-content">

        <!-- HEADER -->
        <header class="topbar">

            <div>
                <h1>Gestion des propriétaires</h1>
                <p>Consultez et gérez les propriétaires de votre plateforme.</p>
            </div>

            <div class="topbar-right">
                <span class="admin-badge">ADMIN</span>
            </div>

        </header>


        <!-- STATISTIQUES -->
        <section class="stats-grid">

            <div class="stat-card">

                <div class="stat-icon orange">♙</div>

                <div>
                    <p>Total propriétaires</p>
                    <h2><%= totalProprietaires %></h2>
                    <small>Propriétaires enregistrés</small>
                </div>

            </div>


            <div class="stat-card">

                <div class="stat-icon green">✓</div>

                <div>
                    <p>Propriétaires actifs</p>
                    <h2><%= proprietairesActifs %></h2>
                    <small>Comptes actifs</small>
                </div>

            </div>


            <div class="stat-card">

                <div class="stat-icon red">●</div>

                <div>
                    <p>Propriétaires inactifs</p>
                    <h2><%= proprietairesInactifs %></h2>
                    <small>Comptes non actifs</small>
                </div>

            </div>

        </section>


        <!-- TABLEAU DES PROPRIETAIRES -->
        <section class="users-section">

            <div class="section-header">

                <div>
                    <h2>Liste des propriétaires</h2>
                    <p>Consultez et recherchez les propriétaires enregistrés.</p>
                </div>

                <span class="total-badge">
                    <%= totalProprietaires %> propriétaires
                </span>

            </div>


            <!-- FILTRES -->
            <div class="filter-bar">

                <div class="search-box">

                    <span>⌕</span>

                    <input type="text"
                        id="searchInput"
                        placeholder="Rechercher un nom, email ou téléphone...">

                </div>


                <select id="statusFilter">

                    <option value="">Tous les statuts</option>
                    <option value="ACTIF">Actif</option>
                    <option value="INACTIF">Inactif</option>

                </select>

            </div>


            <!-- TABLE -->
            <div class="table-container">

                <table id="ownersTable">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>PROPRIÉTAIRE</th>
                            <th>TÉLÉPHONE</th>
                            <th>ADRESSE</th>
                            <th>STATUT</th>
                        </tr>
                    </thead>


                    <tbody id="ownersBody">

                    <%
                        if (proprietaires.isEmpty()) {
                    %>

                        <tr>
                            <td colspan="5" class="empty-message">
                                Aucun propriétaire enregistré.
                            </td>
                        </tr>

                    <%
                        } else {

                            for (Proprietaire p : proprietaires) {

                                String nom = p.getNom() == null
                                    ? "" : p.getNom();

                                String email = p.getEmail() == null
                                    ? "" : p.getEmail();

                                String tel = p.getTel() == null
                                    ? "" : p.getTel();

                                String adresse = p.getAdresse() == null
                                    ? "" : p.getAdresse();

                                String statut = p.getStatut() == null
                                    ? "" : p.getStatut().toUpperCase();

                                String statusClass = "ACTIF".equals(statut)
                                    ? "status-active"
                                    : "status-inactive";

                                String texteRecherche =
                                    p.getIdProprietaire() + " "
                                    + nom + " "
                                    + email + " "
                                    + tel + " "
                                    + adresse;
                    %>

                        <tr class="owner-row"
                            data-search="<%= escapeHtml(texteRecherche) %>"
                            data-status="<%= escapeHtml(statut) %>">

                            <td>
                                <span class="user-id">
                                    #<%= p.getIdProprietaire() %>
                                </span>
                            </td>

                            <td>

                                <div class="user-info">

                                    <div class="user-avatar">
                                        <%= nom.isEmpty()
                                            ? "P"
                                            : escapeHtml(nom.substring(0, 1).toUpperCase()) %>
                                    </div>

                                    <div>
                                        <strong><%= escapeHtml(nom) %></strong>
                                        <small><%= escapeHtml(email) %></small>
                                    </div>

                                </div>

                            </td>

                            <td>
                                <span class="phone">
                                    <%= escapeHtml(tel.isEmpty() ? "-" : tel) %>
                                </span>
                            </td>

                            <td>
                                <span class="date">
                                    <%= escapeHtml(adresse.isEmpty() ? "-" : adresse) %>
                                </span>
                            </td>

                            <td>

                                <span class="status-badge <%= statusClass %>">

                                    <span class="status-circle"></span>

                                    <%= escapeHtml(statut.isEmpty()
                                        ? "INCONNU" : statut) %>

                                </span>

                            </td>

                        </tr>

                    <%
                            }
                        }
                    %>

                    </tbody>

                </table>


                <div id="noResult" class="no-result" style="display:none;">
                    Aucun propriétaire ne correspond à votre recherche.
                </div>

            </div>


            <!-- FOOTER TABLEAU -->
            <div class="table-footer">

                <span id="resultCount">
                    <%= totalProprietaires %> propriétaire(s) affiché(s)
                </span>

            </div>

        </section>

    </main>

</div>


<!-- RECHERCHE ET FILTRAGE -->
<script>

    const searchInput = document.getElementById("searchInput");
    const statusFilter = document.getElementById("statusFilter");

    const rows = document.querySelectorAll(".owner-row");

    const noResult = document.getElementById("noResult");
    const resultCount = document.getElementById("resultCount");


    function normaliser(texte) {

        return (texte || "")
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .trim();

    }


    function filterOwners() {

        const search = normaliser(searchInput.value);
        const selectedStatus = statusFilter.value;

        let visibleCount = 0;

        rows.forEach(row => {

            const text = normaliser(row.dataset.search);
            const status = row.dataset.status;

            const matchesSearch = text.includes(search);

            const matchesStatus =
                selectedStatus === "" || status === selectedStatus;

            if (matchesSearch && matchesStatus) {

                row.style.display = "";
                visibleCount++;

            } else {

                row.style.display = "none";

            }

        });


        noResult.style.display =
            visibleCount === 0 && rows.length > 0 ? "block" : "none";

        resultCount.textContent =
            visibleCount + " propriétaire(s) affiché(s)";

    }


    searchInput.addEventListener("input", filterOwners);
    statusFilter.addEventListener("change", filterOwners);

    filterOwners();

</script>

</body>
</html>