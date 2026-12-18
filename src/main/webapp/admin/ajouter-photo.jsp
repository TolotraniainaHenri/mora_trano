<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Maison" %>

<%
List <Maison> maisons = (List<Maison>) request.getAttribute("maisons");
%>

<!DOCTYPE html>
<html lang="fr">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Ajouter une photo - Trano Mora</title>

<link rel="stylesheet"
      href="<%= request.getContextPath() %>/assets/css/ajouter-photo.css">


</head>

<body>

<header class="header"> 
		<a href="<%= request.getContextPath() %>/admin/photos" class="logo">
		<span class="logo-trano">Mora </span><span class="logo-mora">Trano</span>
		</a>
</header>
<div class="container">
<h2>Ajouter une photo</h2>

<form action="<%= request.getContextPath() %>/admin/photo/ajouter" method="post">
    <label>Choisir une maison :</label>
    <select name="idMaison" required>
        <option value="">-- Sélectionner une maison --</option>

        <%
            if (maisons != null) {
                for (Maison maison : maisons) {
        %>
            <option value="<%= maison.getIdMaison() %>">
                <%= maison.getTitre() %> - <%= maison.getVille() %>
            </option>
        <%
                }
            }
        %>
    </select>

    <label>URL de la photo :</label>

    <input type="url"
           name="urlPhoto"
           placeholder="https://res.cloudinary.com/..."
           required>

    <label>Public ID Cloudinary :</label>

    <input type="text"
           name="publicId"
           placeholder="Exemple : maisons/villa1">

    <label>Ordre de la photo :</label>

    <input type="number"
           name="ordre"
           value="1"
           min="0"
           required>

    <label>Photo principale :</label>

    <select name="estPrincipale" required>
        <option value="false">Non</option>
        <option value="true">Oui</option>
    </select>

    <div class="actions">

        <button type="submit" class="btn save">
            Enregistrer
        </button>

        <a href="<%= request.getContextPath() %>/admin/photos"
           class="btn cancel">
            Annuler
        </a>

    </div>

</form>


</div>

</body></html>
