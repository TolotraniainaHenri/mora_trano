<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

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
    Maison maison = (Maison) request.getAttribute("maison");

    if (maison == null) {
        response.sendRedirect(request.getContextPath() + "/adminMaison");
        return;
    }

    String contextPath = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Modifier une maison | Mora Trano</title>

    <link rel="stylesheet"
          href="<%= contextPath %>/assets/css/admin-modifier-maison.css">

    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
</head>

<body>

<div class="edit-container">

    <!-- EN-TÊTE -->
    <header class="edit-header">

        <div>
            <h1>
                <i class="fas fa-house"></i>
                Modifier une maison
            </h1>

            <p>Modifiez les informations de cette propriété.</p>
        </div>

        <a href="<%= contextPath %>/adminMaison" class="btn-back">
            <i class="fas fa-arrow-left"></i>
            Retour
        </a>

    </header>


    <!-- FORMULAIRE -->
    <form action="<%= contextPath %>/admin/maison/modifier"
          method="POST"
          class="edit-form"
          enctype="multipart/form-data">

        <input type="hidden" name="idMaison"
               value="<%= maison.getIdMaison() %>">

        <input type="hidden" name="idProprietaire"
               value="<%= esc(maison.getIdProprietaire()) %>">


        <!-- COLONNES PRINCIPALES -->
        <div class="form-layout">


            <!-- COLONNE GAUCHE -->
            <div class="form-column">


                <!-- INFORMATIONS GENERALES -->
                <section class="form-section">

                    <h2>
                        <i class="fas fa-house"></i>
                        Informations générales
                    </h2>

                    <div class="form-group">
                        <label for="titre">Titre de la maison *</label>

                        <input type="text"
                               id="titre"
                               name="titre"
                               value="<%= esc(maison.getTitre()) %>"
                               maxlength="150"
                               required>
                    </div>


                    <div class="form-row">

                        <div class="form-group">
                            <label for="prix">Prix *</label>

                            <input type="number"
                                   id="prix"
                                   name="prix"
                                   value="<%= esc(maison.getPrix()) %>"
                                   min="1"
                                   step="0.01"
                                   required>
                        </div>

                        <div class="form-group">
                            <label for="devise">Devise</label>

                            <select id="devise" name="devise">

                                <option value="Ar"
                                    <%= "Ar".equals(maison.getDevise()) ? "selected" : "" %>>
                                    Ar
                                </option>

                                <option value="EUR"
                                    <%= "EUR".equals(maison.getDevise()) ? "selected" : "" %>>
                                    EUR
                                </option>

                                <option value="USD"
                                    <%= "USD".equals(maison.getDevise()) ? "selected" : "" %>>
                                    USD
                                </option>

                            </select>
                        </div>

                    </div>


                    <div class="form-group">
                        <label for="fraisReservation">
                            Frais de réservation (Ar) *
                        </label>

                        <input type="number"
                               id="fraisReservation"
                               name="fraisReservation"
                               value="<%= esc(maison.getFraisReservation()) %>"
                               min="0"
                               step="0.01"
                               required>

                        <small>
                            Montant payé à Mora Trano pour réserver cette maison.
                        </small>
                    </div>


                    <div class="form-group">
                        <label for="description">Description</label>

                        <textarea id="description"
                                  name="description"
                                  rows="3"><%= esc(maison.getDescription()) %></textarea>
                    </div>

                </section>


                <!-- CARACTERISTIQUES -->
                <section class="form-section">

                    <h2>
                        <i class="fas fa-list-check"></i>
                        Caractéristiques
                    </h2>

                    <div class="form-row">

                        <div class="form-group">
                            <label for="superficie">Superficie (m²)</label>

                            <input type="number"
                                   id="superficie"
                                   name="superficie"
                                   value="<%= esc(maison.getSuperficie()) %>"
                                   min="0.01"
                                   step="0.01">
                        </div>

                        <div class="form-group">
                            <label for="nbChambres">Nombre de chambres</label>

                            <input type="number"
                                   id="nbChambres"
                                   name="nbChambres"
                                   value="<%= esc(maison.getNbChambres()) %>"
                                   min="0"
                                   step="1">
                        </div>

                    </div>


                    <div class="form-group">
                        <label for="status">Statut de la maison</label>

                        <select id="status" name="status" required>

                            <option value="DISPONIBLE"
                                <%= "DISPONIBLE".equals(maison.getStatus()) ? "selected" : "" %>>
                                Disponible
                            </option>

                            <option value="RESERVEE"
                                <%= "RESERVEE".equals(maison.getStatus()) ? "selected" : "" %>>
                                Réservée
                            </option>

                            <option value="INDISPONIBLE"
                                <%= "INDISPONIBLE".equals(maison.getStatus()) ? "selected" : "" %>>
                                Indisponible
                            </option>

                        </select>
                    </div>

                </section>

            </div>


            <!-- COLONNE DROITE -->
            <div class="form-column">


                <!-- LOCALISATION -->
                <section class="form-section">

                    <h2>
                        <i class="fas fa-location-dot"></i>
                        Localisation
                    </h2>

                    <div class="form-group">
                        <label for="adresse">Adresse</label>

                        <input type="text"
                               id="adresse"
                               name="adresse"
                               value="<%= esc(maison.getAdresse()) %>"
                               maxlength="255">
                    </div>


                    <div class="form-row">

                        <div class="form-group">
                            <label for="ville">Ville</label>

                            <input type="text"
                                   id="ville"
                                   name="ville"
                                   value="<%= esc(maison.getVille()) %>">
                        </div>

                        <div class="form-group">
                            <label for="quartier">Quartier</label>

                            <input type="text"
                                   id="quartier"
                                   name="quartier"
                                   value="<%= esc(maison.getQuartier()) %>">
                        </div>

                    </div>


                    <div class="form-row">

                        <div class="form-group">
                            <label for="latitude">Latitude</label>

                            <input type="number"
                                   id="latitude"
                                   name="latitude"
                                   value="<%= esc(maison.getLatitude()) %>"
                                   step="any">
                        </div>

                        <div class="form-group">
                            <label for="longitude">Longitude</label>

                            <input type="number"
                                   id="longitude"
                                   name="longitude"
                                   value="<%= esc(maison.getLongitude()) %>"
                                   step="any">
                        </div>

                    </div>

                </section>


                <!-- PHOTO -->
                <section class="form-section photo-section">

                    <h2>
                        <i class="fas fa-image"></i>
                        Photo de la maison
                    </h2>

                    <% if (maison.getUrlPhoto() != null
                           && !maison.getUrlPhoto().isBlank()) { %>

                        <div class="current-photo">
                            <img src="<%= esc(maison.getUrlPhoto()) %>"
                                 alt="Photo de la maison">
                        </div>

                    <% } else { %>

                        <p class="no-photo">
                            Aucune photo disponible pour cette maison.
                        </p>

                    <% } %>

                    <p class="photo-info">
                        La photo actuelle sera conservée si vous ne choisissez
                        pas une nouvelle image.
                    </p>


                    <div class="form-group">
                        <label for="photo">Changer la photo</label>

                        <input type="file"
                               id="photo"
                               name="photo"
                               accept="image/jpeg,image/png,image/webp">

                        <small>
                            Formats acceptés : JPG, PNG et WEBP.
                        </small>
                    </div>

                </section>

            </div>

        </div>


        <!-- BOUTONS FIXES EN BAS -->
        <div class="form-actions">

            <a href="<%= contextPath %>/adminMaison"
               class="btn-cancel">
                <i class="fas fa-times"></i>
                Annuler
            </a>

            <button type="submit" class="btn-save">
                <i class="fas fa-save"></i>
                Enregistrer les modifications
            </button>

        </div>

    </form>

</div>

</body>
</html>