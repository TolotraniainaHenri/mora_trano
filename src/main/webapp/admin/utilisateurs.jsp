<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Utilisateur" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.text.SimpleDateFormat" %>


<%!
    // Protection contre l'injection HTML (XSS)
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
    String roleSession = (String) session.getAttribute("role");
    String statutSession = (String) session.getAttribute("statut");

    // on verifie la stattus et role  de session
    
    if (session.getAttribute("email") == null || !"ADMIN".equals(roleSession) 
    		                                  || !"ACTIF".equals(statutSession)) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Utilisateur> utilisateurs =   (List<Utilisateur>) request.getAttribute("utilisateurs");

    if (utilisateurs == null) {
        utilisateurs = new  ArrayList<>();
    }

    //unitialisation de tous le variable a utiliser
    int totalUtilisateurs = utilisateurs.size();
    int totalAdmins = 0;
    int totalProprietaires = 0;
    int totalClients = 0;
    int totalActifs = 0;
    int totalInactifs = 0;

    for (Utilisateur u : utilisateurs) {

    	// Ignorer  la sesible
        if ("ADMIN".equalsIgnoreCase(u.getRole())) {
            totalAdmins++;
        } else if ("PROPRIETAIRE".equalsIgnoreCase(u.getRole())) {
            totalProprietaires++;
        } else if ("UTILISATEUR".equalsIgnoreCase(u.getRole())) {
            totalClients++;
        }

        if ("ACTIF".equalsIgnoreCase(u.getStatut())) {
            totalActifs++;
        } else {
            totalInactifs++;
        }
    }
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Gestion des utilisateurs | Mora Trano</title>

    <link rel="stylesheet"
        href="<%= request.getContextPath() %>/assets/css/admin-utilisateurs.css">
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

            <a href="<%= request.getContextPath() %>/admin/dashboard"
                class="menu-link">
                <span>▦</span>
                Tableau de bord
            </a>

            <a href="<%= request.getContextPath() %>/admin/utilisateurs"
                class="menu-link active">
                <span>♙</span>
                Utilisateurs
            </a>

            <a href="<%= request.getContextPath() %>/admin/proprietaires"
                class="menu-link">
                <span>⌂</span>
                Propriétaires
            </a>

            <a href="<%= request.getContextPath() %>/admin/maisons"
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
                <h1>Gestion des utilisateurs</h1>
                <p>Gérez les comptes et les accès de votre plateforme.</p>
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
                    <p>Total utilisateurs</p>
                    <h2><%= totalUtilisateurs %></h2>
                    <small>Comptes enregistrés</small>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon green">✓</div>

                <div>
                    <p>Comptes actifs</p>
                    <h2><%= totalActifs %></h2>
                    <small>Utilisateurs autorisés</small>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon red">●</div>

                <div>
                    <p>Comptes inactifs</p>
                    <h2><%= totalInactifs %></h2>
                    <small>Utilisateurs désactivés</small>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon blue">♧</div>

                <div>
                    <p>Propriétaires</p>
                    <h2><%= totalProprietaires %></h2>
                    <small>Comptes propriétaires</small>
                </div>
            </div>

        </section>


        <!-- REPARTITION -->
        <section class="role-summary">

            <div class="summary-item">
                <span class="summary-dot orange-dot"></span>
                Administrateurs
                <strong><%= totalAdmins %></strong>
            </div>

            <div class="summary-item">
                <span class="summary-dot blue-dot"></span>
                Propriétaires
                <strong><%= totalProprietaires %></strong>
            </div>

            <div class="summary-item">
                <span class="summary-dot green-dot"></span>
                Utilisateurs
                <strong><%= totalClients %></strong>
            </div>

        </section>


        <!-- TABLEAU -->
        <section class="users-section">

            <div class="section-header">

                <div>
                    <h2>Liste des utilisateurs</h2>
                    <p>Consultez et recherchez les comptes enregistrés.</p>
                </div>

                <span class="total-badge">
                    <%= totalUtilisateurs %> comptes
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

                <select id="roleFilter">
                    <option value="">Tous les rôles</option>
                    <option value="ADMIN">Administrateur</option>
                    <option value="PROPRIETAIRE">Propriétaire</option>
                    <option value="UTILISATEUR">Utilisateur</option>
                </select>

                <select id="statusFilter">
                    <option value="">Tous les statuts</option>
                    <option value="ACTIF">Actif</option>
                    <option value="INACTIF">Inactif</option>
                </select>

            </div>


            <!-- TABLE -->
            <div class="table-container">

                <table id="usersTable">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>UTILISATEUR</th>
                            <th>CONTACT</th>
                            <th>RÔLE</th>
                            <th>STATUT</th>
                            <th>DATE DE CRÉATION</th>
                        </tr>
                    </thead>

                    <tbody id="usersBody">

                    <%
                        if (utilisateurs.isEmpty()) {
                    %>

                        <tr>
                            <td colspan="6" class="empty-message">
                                Aucun utilisateur enregistré.
                            </td>
                        </tr>

                    <%
                        } else {
                        	
                        	SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

                        	for (Utilisateur u : utilisateurs) {

                        	    String role = u.getRole() == null
                        	        ? "" : u.getRole().toUpperCase();

                        	    String statut = u.getStatut() == null
                        	        ? "" : u.getStatut().toUpperCase();

                        	    String nom = u.getNom() == null
                        	        ? "" : u.getNom();

                        	    String email = u.getEmail() == null
                        	        ? "" : u.getEmail();

                        	    String tel = u.getTel() == null
                        	        ? "" : u.getTel();

                        	    // on vérifie d'abord si la date est null
                        	    String date = (u.getDateCreation() == null)
                        	        ? "-" : formatter.format(u.getDateCreation());

                        	    String roleClass = "role-user";

                        	    if ("ADMIN".equals(role)) {
                        	        roleClass = "role-admin";
                        	    } else if ("PROPRIETAIRE".equals(role)) {
                        	        roleClass = "role-owner";
                        	    }

                        	    String statusClass = "ACTIF".equals(statut)
                        	        ? "status-active"
                        	        : "status-inactive";
                        	%>


                        <tr class="user-row"
                            data-role="<%= escapeHtml(role) %>"
                            data-status="<%= escapeHtml(statut) %>">

                            <td>
                                <span class="user-id">
                                    #<%= u.getIdUtilisateur() %>
                                </span>
                            </td>

                            <td>
                                <div class="user-info">

                                    <div class="user-avatar">
                                        <%= nom.isEmpty()
                                            ? "U"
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
                                <span class="role-badge <%= roleClass %>">
                                    <%= escapeHtml(role) %>
                                </span>
                            </td>

                            <td>
                                <span class="status-badge <%= statusClass %>">
                                    <span class="status-circle"></span>
                                    <%= escapeHtml(statut.isEmpty() ? "INCONNU" : statut) %>
                                </span>
                            </td>

                            <td>
                                <span class="date">
                                    <%= escapeHtml(date) %>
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
                    Aucun utilisateur ne correspond à votre recherche.
                </div>

            </div>

            <div class="table-footer">
                <span id="resultCount">
                    <%= totalUtilisateurs %> utilisateur(s) affiché(s)
                </span>
            </div>

        </section>

    </main>

</div>


<!-- RECHERCHE ET FILTRAGE -->
<script>
    // Ceci c'est un juste un javascript  pour la recherche
    const searchInput = document.getElementById("searchInput");
    const roleFilter = document.getElementById("roleFilter");
    const statusFilter = document.getElementById("statusFilter");

    const rows = document.querySelectorAll(".user-row");

    const noResult = document.getElementById("noResult");
    const resultCount = document.getElementById("resultCount");

    function filterUsers() {

        const search = searchInput.value.toLowerCase().trim();
        const selectedRole = roleFilter.value;
        const selectedStatus = statusFilter.value;

        let visibleCount = 0;

        rows.forEach(row => {

            const text = row.textContent.toLowerCase();

            const role = row.dataset.role;
            const status = row.dataset.status;

            const matchesSearch = text.includes(search);

            const matchesRole =
                selectedRole === "" || role === selectedRole;

            const matchesStatus =
                selectedStatus === "" || status === selectedStatus;

            if (matchesSearch && matchesRole && matchesStatus) {

                row.style.display = "";
                visibleCount++;

            } else {

                row.style.display = "none";

            }

        });

        noResult.style.display =
            visibleCount === 0 ? "block" : "none";

        resultCount.textContent =
            visibleCount + " utilisateur(s) affiché(s)";
    }

    searchInput.addEventListener("input", filterUsers);
    roleFilter.addEventListener("change", filterUsers);
    statusFilter.addEventListener("change", filterUsers);

</script>

</body>
</html>