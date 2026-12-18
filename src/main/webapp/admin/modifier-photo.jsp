<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Photo" %>
<%@ page import="mg.tranomora.model.Maison" %>

<%
    Photo photo = (Photo) request.getAttribute("photo");
    List<Maison> maisons = (List<Maison>) request.getAttribute("maisons");

    if (photo == null) {
        response.sendError(404, "Photo introuvable");
        return;
    }
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier une photo - Trano Mora</title>
    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/ajouter-photo.css">
</head>
<body>

<header class="header">
    <a href="<%= request.getContextPath() %>/admin/photos" class="logo">
        <span class="logo-trano">Mora</span><span class="logo-mora">Trano</span>
    </a>
</header>

<div class="container">

    <h2>Modifier une photo</h2>

    <form action="<%= request.getContextPath() %>/admin/photo/modifier"
          method="post">

        <input type="hidden"
               name="idPhoto"
               value="<%= photo.getIdPhoto() %>">

        <label>Choisir une maison :</label>

        <select name="idMaison" required>

            <%
                if (maisons != null) {
                    for (Maison maison : maisons) {
            %>

                <option value="<%= maison.getIdMaison() %>"
                    <%= maison.getIdMaison() == photo.getIdMaison()
                        ? "selected" : "" %>>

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
               value="<%= photo.getUrlPhoto() == null ? "" : photo.getUrlPhoto() %>"
               required>

        <label>Public ID Cloudinary :</label>

        <input type="text"
               name="publicId"
               value="<%= photo.getPublicId() == null ? "" : photo.getPublicId() %>"
               placeholder="Exemple : maisons/villa1">

        <label>Ordre de la photo :</label>

        <input type="number"
               name="ordre"
               value="<%= photo.getOrdre() %>"
               min="0"
               required>

        <label>Photo principale :</label>

        <select name="estPrincipale" required>

            <option value="false"
                <%= !photo.getEstPrincipale() ? "selected" : "" %>>
                Non
            </option>

            <option value="true"
                <%= photo.getEstPrincipale() ? "selected" : "" %>>
                Oui
            </option>

        </select>

        <div class="actions">

            <button type="submit" class="btn save">
                Enregistrer les modifications
            </button>

            <a href="<%= request.getContextPath() %>/admin/photos"
               class="btn cancel">
                Annuler
            </a>

        </div>

    </form>

</div>

</body>
</html>