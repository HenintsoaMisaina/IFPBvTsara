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

    String debutMois  = request.getParameter("debut_mois");
    String debutAnnee = request.getParameter("debut_annee");
    String finMois    = request.getParameter("fin_mois");
    String finAnnee   = request.getParameter("fin_annee");
    String communeId  = request.getParameter("commune");
    

    String message = null;

    try {
        c = UtilDB.getConn();
            
        if (debutMois == null || debutMois.isEmpty()
                || debutAnnee == null || debutAnnee.isEmpty()
                || finMois == null || finMois.isEmpty()
                || finAnnee == null || finAnnee.isEmpty()) {
            throw new IllegalArgumentException("Veuillez choisir les dates de début et de fin.");
        }

        if (communeId == null || communeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Veuillez choisir une commune.");
        }

        Date debutSqlDate = Date.valueOf(LocalDate.parse(debutAnnee + "-" + debutMois + "-01"));
        Date finSqlDate   = Date.valueOf(LocalDate.parse(finAnnee + "-" + finMois + "-01"));

        Commune commune = Commune.findById(c, communeId.trim());
        if (commune == null) {
            throw new IllegalArgumentException("Commune introuvable (traitement.jsp) : " + communeId );
        }

        Imposition imp = new Imposition();
        imp.setCommune(commune);
        imp.setDebut_date(debutSqlDate);
        imp.setFin_date(finSqlDate);
        
        Double impots = imp.calculerImpotParCommune(c);
        imp.setImpot(impots);


        Imposition[] impositionsAttente = Imposition.getAllImpositionsEnAttente(c);
        imp.invaliderImpositionEnAttente(c, impositionsAttente);
        imp.insererImposition(c);
        impositionsAttente = Imposition.getAllImpositionsEnAttente(c);

        message = "Imposition enregistrée pour " + commune.getNom() + " : " + imp.getImpot();
        
        request.setAttribute("impositionsEnAttente", impositionsAttente);
        request.setAttribute("message", message);

        RequestDispatcher dispat = request.getRequestDispatcher("index.jsp");
        dispat.forward(request, response);

        return;
        // Imposition[] impositionValides = Imposition.getAllImpositionsValides(c);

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