<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Reservation" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>

<%
    String ctx = request.getContextPath();

    List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
        

    if (reservations == null) {
        reservations = new java.util.ArrayList<>();
    }

    NumberFormat formatPrix =
        NumberFormat.getNumberInstance(Locale.FRANCE);
%>

<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Mes réservations - Trano Mora</title>

<style>

:root {
    --bg: #111113;
    --surface: #1c1c20;
    --surface-light: #25252b;
    --border: #34343d;
    --text: #f5f5f7;
    --muted: #a1a1aa;
    --orange: #fb542b;
    --green: #22c55e;
    --red: #e94343;
    --yellow: #eab308;
}

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    font-family: Arial, sans-serif;
    background: var(--bg);
    color: var(--text);
    min-height: 100vh;
}

/* HEADER */

.header {
    height: 70px;
    padding: 0 6%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: var(--surface);
    border-bottom: 1px solid var(--border);
}

.logo {
    font-size: 23px;
    font-weight: bold;
    color: var(--orange);
}

.header a {
    text-decoration: none;
    color: var(--text);
}

/* CONTENU */

.container {
    width: 90%;
    max-width: 1250px;
    margin: 35px auto;
}

.page-title {
    margin-bottom: 8px;
    font-size: 27px;
}

.page-description {
    color: var(--muted);
    margin-bottom: 25px;
    font-size: 14px;
}

/* MESSAGE */

.alert {
    padding: 13px 16px;
    border-radius: 8px;
    margin-bottom: 20px;
}

.success {
    background: rgba(34,197,94,.12);
    color: var(--green);
}

.error {
    background: rgba(233,67,67,.12);
    color: var(--red);
}

/* TABLEAU */

.table-container {
    background: var(--surface);
    border: 1px solid var(--border);
    border-radius: 12px;
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
    min-width: 900px;
}

thead {
    background: var(--surface-light);
}

th {
    text-align: left;
    padding: 17px 15px;
    font-size: 12px;
    color: var(--muted);
    text-transform: uppercase;
}

td {
    padding: 17px 15px;
    border-top: 1px solid var(--border);
    font-size: 13px;
}

tbody tr:hover {
    background: var(--surface-light);
}

/* BADGES */

.badge {
    display: inline-block;
    padding: 6px 10px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: bold;
}

.attente {
    background: rgba(234,179,8,.13);
    color: var(--yellow);
}

.acceptee {
    background: rgba(34,197,94,.13);
    color: var(--green);
}

.refusee, .annulee {
    background: rgba(233,67,67,.13);
    color: var(--red);
}

.terminee, .paye {
    background: rgba(34,197,94,.13);
    color: var(--green);
}

.non-paye {
    background: rgba(234,179,8,.13);
    color: var(--yellow);
}

.echec {
    background: rgba(233,67,67,.13);
    color: var(--red);
}

/* AUCUNE RESERVATION */

.empty {
    text-align: center;
    padding: 60px 20px;
    background: var(--surface);
    border: 1px solid var(--border);
    border-radius: 12px;
}

.empty h3 {
    margin-bottom: 12px;
}

.empty p {
    color: var(--muted);
    margin-bottom: 20px;
}

.btn {
    display: inline-block;
    padding: 11px 20px;
    background: var(--orange);
    color: white;
    text-decoration: none;
    border-radius: 7px;
    font-size: 13px;
}

.btn:hover {
    background: #e94720;
}

/* FOOTER */

footer {
    text-align: center;
    padding: 25px;
    color: var(--muted);
    font-size: 12px;
    margin-top: 50px;
}

@media(max-width: 600px) {
    .container {
        width: 94%;
    }

    .page-title {
        font-size: 22px;
    }

    .header {
        padding: 0 4%;
    }
}

</style>
</head>

<body>

<!-- HEADER -->

<header class="header">

    <a href="<%= ctx %>/accueil.jsp" class="logo">
        TRANO MORA
    </a>

    <a href="<%= ctx %>/utilisateurDashboard">
        ← Mon tableau de bord
    </a>

</header>


<main class="container">

    <h1 class="page-title">Mes réservations</h1>

    <p class="page-description">
        Consultez et suivez toutes vos demandes de réservation.
    </p>


    <% if (session.getAttribute("messageSucces") != null) { %>

        <div class="alert success">
            <%= session.getAttribute("messageSucces") %>
        </div>

        <% session.removeAttribute("messageSucces"); %>

    <% } %>


    <% if (session.getAttribute("messageErreur") != null) { %>

        <div class="alert error">
            <%= session.getAttribute("messageErreur") %>
        </div>

        <% session.removeAttribute("messageErreur"); %>

    <% } %>


    <% if (reservations.isEmpty()) { %>

        <div class="empty">

            <h3>Aucune réservation pour le moment</h3>

            <p>
                Vous n'avez pas encore effectué de demande de réservation.
            </p>

            <a href="<%= ctx %>/accueil.jsp" class="btn">
                Découvrir les maisons
            </a>

        </div>

    <% } else { %>

        <div class="table-container">

            <table>

                <thead>

                    <tr>
                        <th>N°</th>
                        <th>Maison</th>
                        <th>Date début</th>
                        <th>Date fin</th>
                        <th>Personnes</th>
                        <th>Montant</th>
                        <th>Paiement</th>
                        <th>Réservation</th>
                    </tr>

                </thead>

                <tbody>

                <% for (Reservation r : reservations) { %>

                    <tr>

                        <td>
                            #<%= r.getIdReservation() %>
                        </td>

                        <td>
                            Maison #<%= r.getIdMaison() %>
                        </td>

                        <td>
                            <%= r.getDateDebut() %>
                        </td>

                        <td>
                            <%= r.getDateFin() %>
                        </td>

                        <td>
                            <%= r.getNbPersonnes() %>
                        </td>

                        <td>
                            <%= formatPrix.format(r.getMontant()) %> Ar
                        </td>

                        <td>

                            <% if ("PAYE".equals(r.getStatutPaiement())) { %>

                                <span class="badge paye">PAYÉ</span>

                            <% } else if ("ECHEC".equals(r.getStatutPaiement())) { %>

                                <span class="badge echec">ÉCHEC</span>

                            <% } else { %>

                                <span class="badge non-paye">
                                    <%= r.getStatutPaiement() %>
                                </span>

                            <% } %>

                        </td>

                        <td>

                            <% if ("ACCEPTEE".equals(r.getStatut())) { %>

                                <span class="badge acceptee">ACCEPTÉE</span>

                            <% } else if ("REFUSEE".equals(r.getStatut())) { %>

                                <span class="badge refusee">REFUSÉE</span>

                            <% } else if ("ANNULEE".equals(r.getStatut())) { %>

                                <span class="badge annulee">ANNULÉE</span>

                            <% } else if ("TERMINEE".equals(r.getStatut())) { %>

                                <span class="badge terminee">TERMINÉE</span>

                            <% } else { %>

                                <span class="badge attente">EN ATTENTE</span>

                            <% } %>

                        </td>

                    </tr>

                <% } %>

                </tbody>

            </table>

        </div>

    <% } %>

</main>


<footer>
    © 2026 Trano Mora - Tous droits réservés.
</footer>

</body>
</html>