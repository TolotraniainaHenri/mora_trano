<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="mg.tranomora.model.Photo" %>
<%@ page import="mg.tranomora.model.Maison" %>

<%
    List<Photo> photos = (List<Photo>) request.getAttribute("photos");
    List<Maison> maisons = (List<Maison>) request.getAttribute("maisons");
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Gestion des photos - Trano Mora</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/admin-photos.css">
      
</head>

<body>
<body>

<header class="header">

    <a href="<%= request.getContextPath() %>/admin/dashboard"
       class="logo">
        <span class="logo-trano">Mora </span><span class="logo-mora">Trano</span>
    </a>

    <span class="header-title">
        Administration - Gestion des photos
    </span>

</header>

 <div class="container">
    <div class="top">

        <h1>Gestion des photos</h1>
        <a href="<%= request.getContextPath() %>/admin/photo/ajouter"
           class="btn btn-add">
            + Ajouter une photo
        </a>

    </div>
    <div class="table-responsive">
    <table>

        <thead>
            <tr>
                <th>ID</th>
                <th>Photo</th>
                <th>Maison</th>
                <th>Ordre</th>
                <th>Type</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>

        <%
            if (photos != null && !photos.isEmpty()) {

                for (Photo photo : photos) {
        %>

            <tr>

                <td><%= photo.getIdPhoto() %></td>

                <td>
                    <img src="<%= photo.getUrlPhoto() %>"
                         alt="Photo maison"
                         class="photo">
                </td>

                <td>
                    <%= photo.getTitreMaison() != null
                        ? photo.getTitreMaison()
                        : "Maison inconnue" %>
                </td>

                <td>
                    <%= photo.getOrdre() %>
                </td>

                <td>
                    <% if (photo.getEstPrincipale()) { %>

                        <span class="principale">Principale</span>

                    <% } else { %>

                        <span class="secondaire">Secondaire</span>

                    <% } %>
                </td>

                <td>

                    <div class="actions">

                        <a href="<%= request.getContextPath() %>/admin/photo/modifier?id=<%= photo.getIdPhoto() %>"
                           class="btn btn-edit">
                            Modifier
                        </a>

                        <form action="<%= request.getContextPath() %>/admin/photo/supprimer"
                              method="post"
                              onsubmit="return confirm('Voulez-vous vraiment supprimer cette photo ?');">

                            <input type="hidden"
                                   name="idPhoto"
                                   value="<%= photo.getIdPhoto() %>">

                            <button type="submit"
                                    class="btn btn-delete">
                                Supprimer
                            </button>

                        </form>

                    </div>

                </td>

            </tr>

        <%
                }

            } else {
        %>

            <tr>
                <td colspan="6" class="empty">
                    Aucune photo enregistrée.
                </td>
            </tr>

        <%
            }
        %>

        </tbody>

    </table>

    </div>
</div>

</body>
</html>