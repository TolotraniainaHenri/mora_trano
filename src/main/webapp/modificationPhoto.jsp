<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="mg.tranomora.model.Photo"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
    <h1>Modification du  Photo</h1>
    <form action="<%=request.getContextPath()%>/photoUpdateServlet" method="post">
     <%  Photo p = (Photo) request.getAttribute("photo"); %>
        <label>id_photo</label><br>
        <input type name="id_photo" value="<%= p.getIdPhoto()%>"><br>
        <label>id_maison</label><br>
        <input type="number" name="id_maison" required value="<%= p.getIdMaison() %>"><br>
        <label>public_id</label><br>
        <input type="text" name="public_id" value="<%= p.getPublicId() %>" ><br>
        <label>url_photo</label><br>
        <input type="url" name="url_photo" value="<%= p.getUrlPhoto() %>" ><br>
        <label>ordre</label><br>
        <input type="number" name="ordre" value="<%= p.getOrdre() %>" required ><br>
        <label>est_pricipale</label><br>
        <input type="number" name="est_pricipale" value=" <%= p.getEstPrincipale() %>"  placeholder="zero ou un"required ><br>
        <input type="submit" value="Engistrer et modifier">
    </form>
    <a href="modificationPhoto.jsp"> Retour</a>
</body>
</html>