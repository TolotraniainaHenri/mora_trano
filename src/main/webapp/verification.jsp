<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nouveau mot de passe</title>
</head>

<body>

    <h2>Nouveau mot de passe</h2>

    <p class="subtitle">
        Saisissez le code reçu par email, puis choisissez votre nouveau mot de passe.
    </p>
    <!-- Message de succès -->
    <% 
        String message = (String) request.getAttribute("message");
        if (message != null && !message.isEmpty()) { 
    %>
        <div class="success-message">
            <i class="fa-solid fa-circle-check"></i>
            <span><%= message %></span>
        </div>
    <% } %>

    <!-- Message d'erreur -->
    <% 
        String erreur = (String) request.getAttribute("erreur");
        if (erreur != null && !erreur.isEmpty()) { 
    %>
        <div class="error-message">
            <i class="fa-solid fa-circle-exclamation"></i>
            <span><%= erreur %></span>
        </div>
    <% } %>


    <form action="ResetPasswordServlet" method="post">

            <input 
                type="text" 
                name="code" 
                placeholder="Code à 4 chiffres"
                required >

            <input 
                type="password" 
                name="newPassword"
                placeholder="Nouveau mot de passe (8car. min)" 
                required>
       
             <input 
                type="password" 
                name="confirmPassword"
                placeholder="Confirmer le mot de passe" 
                required>
                
             <button type="submit" >
               Changer le mot de passe
              </button>
    </form>
    <a href="mot-de-passe-oublier.jsp">Renvoyer un code</a> • 
    <a href="login.jsp">Connexion</a>
  
</body>
</html>