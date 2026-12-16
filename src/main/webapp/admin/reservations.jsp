<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Reservation" %>

<%!
    // Protection contre l'injection HTML
    public String echapper(String texte) {
        if (texte == null) return "";

        return texte.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    String role = (String) session.getAttribute("role");
    String statut = (String) session.getAttribute("statut");

    if (session.getAttribute("email") == null
            || !"ADMIN".equals(role)
            || !"ACTIF".equals(statut)) {

        response.sendRedirect(
            request.getContextPath() + "/login.jsp"
        );
        return;
    }

    List<Reservation> reservations =
        (List<Reservation>) request.getAttribute("reservations");

    String messageSucces =
        (String) session.getAttribute("messageSucces");

    String messageErreur =
        (String) session.getAttribute("messageErreur");

    session.removeAttribute("messageSucces");
    session.removeAttribute("messageErreur");

    int total = reservations == null ? 0 : reservations.size();
    int enAttente = 0;
    int acceptees = 0;
    int refusees = 0;

    if (reservations != null) {
        for (Reservation r : reservations) {
            if ("EN_ATTENTE".equals(r.getStatut())) enAttente++;
            if ("ACCEPTEE".equals(r.getStatut())) acceptees++;
            if ("REFUSEE".equals(r.getStatut())) refusees++;
        }
    }
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Gestion des réservations | Mora Trano</title>

    <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/admin-reservations.css">
</head>

<body>

<div class="admin-layout">

    <!-- SIDEBAR -->
    <aside class="sidebar">

        <div class="logo">
            <div class="logo-icon">M</div>
            <div>
                <h2>Mora Trano</h2>
                <span>Administration</span>
            </div>
        </div>

        <div class="sidebar-menu">

            <p class="menu-title">MENU PRINCIPAL</p>

            <a href="${pageContext.request.contextPath}/adminDashboard"
               class="menu-link">
                <span>▦</span>
                Tableau de bord
            </a>

            <a href="${pageContext.request.contextPath}/adminMaison"
               class="menu-link">
                <span>⌂</span>
                Maisons
            </a>

            <a href="${pageContext.request.contextPath}/adminUtilisateur"
               class="menu-link">
                <span>♙</span>
                Utilisateurs
            </a>

            <a href="${pageContext.request.contextPath}/adminProprietaire"
               class="menu-link">
                <span>♧</span>
                Propriétaires
            </a>

            <a href="${pageContext.request.contextPath}/admin/reservations"
               class="menu-link active">
                <span>▤</span>
                Réservations
            </a>

        </div>

        <div class="sidebar-bottom">

            <div class="admin-profile">
                <div class="profile-avatar">A</div>

                <div>
                    <strong>Administrateur</strong>
                    <small>Compte actif</small>
                </div>
            </div>

            <a href="${pageContext.request.contextPath}/logout"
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
                <h1>Gestion des réservations</h1>
                <p>Consultez et gérez les demandes de réservation.</p>
            </div>

            <div class="admin-info">
                <div class="notification-icon">♧</div>
                <div class="admin-avatar">A</div>
            </div>

        </header>


        <!-- MESSAGES -->
        <% if (messageSucces != null) { %>

            <div class="alert alert-success">
                <span>✓</span>
                <%= echapper(messageSucces) %>
            </div>

        <% } %>

        <% if (messageErreur != null) { %>

            <div class="alert alert-error">
                <span>!</span>
                <%= echapper(messageErreur) %>
            </div>

        <% } %>


        <!-- STATISTIQUES -->
        <section class="stats-grid">

            <div class="stat-card">
                <div class="stat-icon blue">▤</div>
                <div>
                    <p>Total réservations</p>
                    <h2><%= total %></h2>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon orange">◷</div>
                <div>
                    <p>En attente</p>
                    <h2><%= enAttente %></h2>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon green">✓</div>
                <div>
                    <p>Acceptées</p>
                    <h2><%= acceptees %></h2>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon red">✕</div>
                <div>
                    <p>Refusées</p>
                    <h2><%= refusees %></h2>
                </div>
            </div>

        </section>


        <!-- TABLEAU -->
        <section class="reservation-section">

            <div class="section-header">

                <div>
                    <h2>Liste des réservations</h2>
                    <p>Suivi des demandes et vérification des paiements.</p>
                </div>

                <span class="total-badge">
                    <%= total %> réservation(s)
                </span>

            </div>


            <!-- RECHERCHE ET FILTRES -->
            <div class="toolbar">

                <div class="search-box">
                    <span>⌕</span>
                    <input type="text"
                           id="searchInput"
                           placeholder="Rechercher un client, une maison...">
                </div>

                <select id="statusFilter">
                    <option value="">Tous les statuts</option>
                    <option value="EN_ATTENTE">En attente</option>
                    <option value="ACCEPTEE">Acceptées</option>
                    <option value="REFUSEE">Refusées</option>
                    <option value="ANNULEE">Annulées</option>
                    <option value="TERMINEE">Terminées</option>
                </select>

                <select id="paymentFilter">
                    <option value="">Tous les paiements</option>
                    <option value="NON_PAYE">Non payé</option>
                    <option value="EN_ATTENTE">En attente</option>
                    <option value="PAYE">Payé</option>
                    <option value="ECHEC">Échec</option>
                </select>

            </div>


            <!-- TABLE -->
            <div class="table-container">

                <table id="reservationTable">

                    <thead>
                        <tr>
                            <th>N°</th>
                            <th>CLIENT</th>
                            <th>MAISON</th>
                            <th>PÉRIODE</th>
                            <th>MONTANT</th>
                            <th>PAIEMENT</th>
                            <th>STATUT</th>
                            <th>ACTIONS</th>
                        </tr>
                    </thead>

                    <tbody>

                    <% if (reservations != null && !reservations.isEmpty()) { %>

                        <% for (Reservation r : reservations) { %>

                            <%
                                String statutReservation =
                                    r.getStatut() == null ? "" : r.getStatut();

                                String statutPaiement =
                                    r.getStatutPaiement() == null
                                    ? "" : r.getStatutPaiement();

                                String nomClient =
                                    r.getNomClient() == null
                                    ? "Client" : r.getNomClient();

                                String titreMaison =
                                    r.getTitreMaison() == null
                                    ? "Maison" : r.getTitreMaison();

                                String modePaiement =
                                    r.getModePaiement() == null
                                    ? "Non renseigné" : r.getModePaiement();
                            %>

                            <tr class="reservation-row"
                                data-status="<%= echapper(statutReservation) %>"
                                data-payment="<%= echapper(statutPaiement) %>">

                                <!-- IDENTIFIANT -->
                                <td>
                                    <span class="reservation-id">
                                        #<%= r.getIdReservation() %>
                                    </span>
                                </td>


                                <!-- CLIENT -->
                                <td>
                                    <div class="client-cell">

                                        <div class="client-avatar">
                                            <%= echapper(nomClient.substring(0, 1).toUpperCase()) %>
                                        </div>

                                        <div class="client-details">
                                            <strong>
                                                <%= echapper(nomClient) %>
                                            </strong>

                                            <small>
                                                <%= echapper(r.getEmailClient()) %>
                                            </small>

                                            <small>
                                                <%= echapper(r.getTelClient()) %>
                                            </small>
                                        </div>

                                    </div>
                                </td>


                                <!-- MAISON -->
                                <td>
                                    <div class="house-cell">
                                        <strong>
                                            <%= echapper(titreMaison) %>
                                        </strong>

                                        <small>
                                            <%= r.getNbPersonnes() %> personne(s)
                                        </small>
                                    </div>
                                </td>


                                <!-- DATES -->
                                <td>
                                    <div class="date-cell">

                                        <strong>
                                            <%= r.getDateDebut() %>
                                        </strong>

                                        <span>au</span>

                                        <strong>
                                            <%= r.getDateFin() %>
                                        </strong>

                                    </div>
                                </td>


                                <!-- MONTANT -->
                                <td>
                                    <div class="amount-cell">

                                        <strong>
                                            <%= r.getMontant() == null
                                                ? "0"
                                                : r.getMontant().toPlainString() %>
                                        </strong>

                                        <small>MGA</small>

                                    </div>
                                </td>


                                <!-- PAIEMENT -->
                                <td>
                                    <div class="payment-cell">

                                        <span class="payment-method">
                                            <%= echapper(modePaiement) %>
                                        </span>

                                        <span class="badge
                                            <% if ("PAYE".equals(statutPaiement)) { %>
                                                badge-success
                                            <% } else if ("ECHEC".equals(statutPaiement)) { %>
                                                badge-danger
                                            <% } else { %>
                                                badge-warning
                                            <% } %>">

                                            <%= echapper(statutPaiement) %>

                                        </span>

                                        <% if (r.getReferencePaiement() != null) { %>
                                            <small>
                                                Réf. :
                                                <%= echapper(r.getReferencePaiement()) %>
                                            </small>
                                        <% } %>

                                    </div>
                                </td>


                                <!-- STATUT -->
                                <td>
                                    <span class="badge
                                        <% if ("ACCEPTEE".equals(statutReservation)) { %>
                                            badge-success
                                        <% } else if ("REFUSEE".equals(statutReservation)) { %>
                                            badge-danger
                                        <% } else { %>
                                            badge-warning
                                        <% } %>">

                                        <%= echapper(statutReservation) %>

                                    </span>
                                </td>


                                <!-- ACTIONS -->
                                <td>

                                    <div class="action-buttons">

                                        <% if ("EN_ATTENTE".equals(statutReservation)
                                                && !"PAYE".equals(statutPaiement)) { %>

                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/reservations"
                                                  onsubmit="return confirmerPaiement();">

                                                <input type="hidden"
                                                       name="idReservation"
                                                       value="<%= r.getIdReservation() %>">

                                                <input type="hidden"
                                                       name="action"
                                                       value="confirmer">

                                                <button type="submit"
                                                        class="btn-confirm">

                                                    ✓ Confirmer

                                                </button>

                                            </form>


                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/reservations"
                                                  onsubmit="return confirmerRefus();">

                                                <input type="hidden"
                                                       name="idReservation"
                                                       value="<%= r.getIdReservation() %>">

                                                <input type="hidden"
                                                       name="action"
                                                       value="refuser">

                                                <button type="submit"
                                                        class="btn-refuse">

                                                    ✕ Refuser

                                                </button>

                                            </form>

                                        <% } else { %>

                                            <span class="no-action">
                                                Aucune action
                                            </span>

                                        <% } %>

                                    </div>

                                </td>

                            </tr>

                        <% } %>

                    <% } else { %>

                        <tr>
                            <td colspan="8">

                                <div class="empty-state">

                                    <div class="empty-icon">▤</div>

                                    <h3>Aucune réservation</h3>

                                    <p>
                                        Aucune réservation n'est disponible pour le moment.
                                    </p>

                                </div>

                            </td>
                        </tr>

                    <% } %>

                    </tbody>

                </table>

                <div id="noResult" class="no-result" style="display:none;">
                    Aucune réservation ne correspond à votre recherche.
                </div>

            </div>

        </section>


        <footer class="footer">
            © 2026 Mora Trano - Administration
        </footer>

    </main>

</div>


<script src="${pageContext.request.contextPath}/assets/js/admin-reservations.js"></script>

</body>
</html>