<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="java.sql.Date" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="main.java.model.Commune" %>
<%@ page import="main.java.model.Imposition" %>
<%@ page import="main.java.model.Batiment" %>
<%@ page import="main.java.model.Niveau" %>
<%@ page import="main.java.dao.UtilDB" %>
<%@ page import="javax.servlet.RequestDispatcher" %>

<%
    Connection c = null;
    request.setCharacterEncoding("UTF-8");
    
    String message = "";
    try {
        c = UtilDB.getConn();
        Imposition[] impositionsEnAttente = Imposition.getAllImpositionsEnAttente(c);
        Imposition[] impositionsValides = Imposition.getAllImpositionsValides(c);
        
        Imposition.validerImpositionEnAttente(c, impositionsEnAttente, impositionsValides);
        
        impositionsEnAttente = Imposition.getAllImpositionsEnAttente(c);
        
        message = "Impositions en attentes validées";
        
        request.setAttribute("impositionsEnAttente", impositionsEnAttente);
        request.setAttribute("message", message);
        
        RequestDispatcher dispat = request.getRequestDispatcher("index.jsp");
        dispat.forward(request, response);

        return;
        
    } catch (Exception e) {
        message = e.getMessage();
    } finally {
        if (c != null) {
            try {
                c.close();
            } catch (Exception e) {
                message = (message == null ? "" : message + " | ") + e.getMessage();
            }
        }
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Document</title>
</head>
<body>
    <h1>
        <%= message %>
    </h1>
</body>
</html>