<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="mg.tranomora.model.Proprietaire" %>
<%@  page import="java.util.List" %>

<!DOCTYPE html>
<html>
<head>
   <meta charset="UTF-8">
   <title>Ajouter de maison</title>
   <link rel="stylesheet" href="<%= request.getContextPath() %> /assests/css/ajouter-maison.css>" >
   </head>
<body>

<header class="header"> 
		<a href="<%= request.getContextPath() %>/admin/photos" class="logo">
		<span class="logo-mora">Mora </span><span class="logo-trano">Trano</span>
		</a>
</header>
<h2>Ajouter une photo</h2>

<form action="<%= request.getContextPath() %>/admin/maison/ajouter" method="post">

    <!-- Propriétaire -->
    <label for="id_proprietaire">Propriétaire</label>
    <select name="id_proprietaire" id="id_proprietaire" required>
        <option value="">-- Choisir un propriétaire --</option>
         
       <% List<Proprietaire> proprietaires= (List<Proprietaire>) request.getAttribute("proprietaires"); 
           
         if (proprietaires != null){
        	 for(Proprietaire proprietaire : proprietaires){
        %>
          <option value="<%= proprietaire.getIdProprietaire() %>" >
                 <%= proprietaire.getNom()%> - <%= proprietaire.getEmail()%>>
           </option> 
        <% 
          }
        	 }
       %>
          
    </select>

    <!-- Informations générales -->
    <label for="titre">Titre de la maison</label>
    <input type="text" name="titre" id="titre" required maxlength="150">

    <label for="adress">Adresse</label>
    <input type="text" name="adress" id="adress" required>

    <label for="ville">Ville</label>
    <input type="text" name="ville" id="ville" required>

    <label for="quartier">Quartier</label>
    <input type="text" name="quartier" id="quartier">

    <!-- Prix -->
    <label for="prix">Prix mensuel</label>
    <input type="number" name="prix" id="prix" min="0" step="0.01" required>

    <label for="frais_reservation">Frais de réservation</label>
    <input type="number" name="frais_reservation" id="frais_reservation" min="0" step="0.01" required>

    <label for="devise">Devise</label>
    <select name="devise" id="devise" required>
        <option value="MGA">Ariary (MGA)</option>
        <option value="EUR">Euro (EUR)</option>
        <option value="USD">Dollar (USD)</option>
    </select>

    <!-- Caractéristiques -->
    <label for="superficie">Superficie (m²)</label>
    <input type="number" name="superficie" id="superficie" min="0" step="0.01" required>

    <label for="nb_chambres">Nombre de chambres</label>
    <input type="number" name="nb_chambres" id="nb_chambres" min="1" required>


    <label for="nb_salles_bain">Nombre de salles de bain</label>
    <input type="number" name="nb_salles_bain" id="nb_salles_bain" min="0" required>

    <!-- Description -->
    <label for="description">Description</label>
    <textarea name="description" id="description" rows="5"></textarea>

    <!-- Géolocalisation -->
    <label for="latitude">Latitude</label>
    <input type="number" name="latitude" id="latitude" step="any">

    <label for="longitude">Longitude</label>
    <input type="number" name="longitude" id="longitude" step="any">

    <!-- Statut -->
    <label for="status">Statut</label>
    <select name="status" id="status" required>
        <option value="DISPONIBLE">Disponible</option>
        <option value="INDISPONIBLE">Indisponible</option>
    </select>

    <button type="submit">Ajouter la maison</button>

</form>
</body>
</html>