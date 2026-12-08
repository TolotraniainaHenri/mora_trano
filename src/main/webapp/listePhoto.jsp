<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import= "java.util.List" %>
<%@ page import = "mg.tranomora.model.Photo"%>
<%@ page import = "mg.tranomora.dao.PhotoDAO" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
     <h1>Admin</h1>
     <table border="1" cellpadding="10"  >
      		<thead>
      		        <tr>
      		       		<th>id_photo</th> 
      		        	<th>id_maison</th>
						<th> public_id</th> 
						<th> url_photo</th>
                    	<th> ordre</th> 
                   		<th> est_principal</th> 
                   		<th> action </th> 
                   		 
                   	</tr>
      		</thead>
      		<tbody>
        <%  List<Photo> photos = (List<Photo>) request.getAttribute("photos"); 
             if(photos!= null ){
            	 for(Photo photo : photos){ 
            	 %>  
                    <tr>
                         <td><%= photo.getIdPhoto()%></td>
                         <td><%= photo.getIdMaison()%></td>
                         <td><%= photo.getPublicId()%></td>
                          <td><%= photo.getUrlPhoto()%></td>
                          <td><%= photo.getOrdre() %></td>
                           <td><%= photo.getEstPrincipale()%></td>
                           <th>
                               <a href="DeletePhotoServlet?id=<%=photo.getIdPhoto()%>" onclick="return confirm('Voulez vous vraiment supprimer?')" >Supprimer</a>
                               <a href="PhotoModifierServlet?id=<%=photo.getIdPhoto()%>">Modifier</a>
                           </th> 
                   		 
                   </tr>
             
             <% 
               }
            	 } %>
      		       <tr></tr>
      		</tbody>
     </table>
</body>
</html>