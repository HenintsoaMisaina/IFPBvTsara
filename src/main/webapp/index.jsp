<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ page import="java.sql.Connection"%>

<%@ page import="main.java.model.Commune" %>
<%@ page import="main.java.model.Imposition" %>
<%@ page import="main.java.dao.UtilDB" %>
<%
    Connection c = UtilDB.getConn();
    Commune[] communes = Commune.getCommunes(c);
    
    String message = (String) request.getAttribute("message");
    Imposition[] impositionsEnAttente = (Imposition[]) request.getAttribute("impositionsEnAttente");
%>

<!DOCTYPE html>
<html lang="fr">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Calcul et validation des impôts</title>
    </head>

    <body>
        <h1>Calcul et validation des impôts</h1>
        <form action="traitement.jsp" method="post">
            <div>
                <label>Date de début :</label>
                <select name="debut_mois" id="debut_mois" required>
                    <option value="">Mois</option>
                    <option value="01">Janvier (01)</option>
                    <option value="02">Février (02)</option>
                    <option value="03">Mars (03)</option>
                    <option value="04">Avril (04)</option>
                    <option value="05">Mai (05)</option>
                    <option value="06">Juin (06)</option>
                    <option value="07">Juillet (07)</option>
                    <option value="08">Août (08)</option>
                    <option value="09">Septembre (09)</option>
                    <option value="10">Octobre (10)</option>
                    <option value="11">Novembre (11)</option>
                    <option value="12">Décembre (12)</option>
                </select>

                <select name="debut_annee" id="debut_annee" required>
                    <option value="">Année</option>
                    <option value="2025">2025</option>
                    <option value="2026">2026</option>
                    <option value="2027">2027</option>
                </select>
            </div>

            <div>
                <label>Date de fin (+3 mois) :</label>
                <select name="fin_mois" id="fin_mois" required>
                    <option value="">Mois</option>
                    <option value="01">Janvier (01)</option>
                    <option value="02">Février (02)</option>
                    <option value="03">Mars (03)</option>
                    <option value="04">Avril (04)</option>
                    <option value="05">Mai (05)</option>
                    <option value="06">Juin (06)</option>
                    <option value="07">Juillet (07)</option>
                    <option value="08">Août (08)</option>
                    <option value="09">Septembre (09)</option>
                    <option value="10">Octobre (10)</option>
                    <option value="11">Novembre (11)</option>
                    <option value="12">Décembre (12)</option>
                </select>

                <select name="fin_annee" id="fin_annee" required>
                    <option value="">Année</option>
                    <option value="2025">2025</option>
                    <option value="2026">2026</option>
                    <option value="2027">2027</option>
                    <option value="2028">2028</option>
                </select>
            </div>

            <div>
                <label for="commune">Commune : </label>
                <select name="commune" id="commune">
                    <% for (Commune commune : communes) { %>
                    <option value="<%= commune.getId() %>">
                        <%= commune.getNom() %>
                    </option>
                    <% } %>
                </select>
            </div>

            <button type="submit">Calculer</button>
        </form>

        <p>
            <strong> <%= message %> </strong>
        </p>

        <h2>Impositions en attente</h2>
        <% if (impositionsEnAttente != null && impositionsEnAttente.length > 0) {%>
        <table border="1" >
            <thead>
                <tr>
                    <th>Id</th>
                    <th>Commune</th>
                    <th>Date début</th>
                    <th>Date fin</th>
                    <th>Impot</th>
                </tr>
            </thead>
            <tbody>
                <% for (Imposition item : impositionsEnAttente ) {%>
                <tr>
                    <td><%= item.getId() != null ? item.getId() : "" %></td>
                    <td><%= (item.getCommune() != null && item.getCommune().getNom() != null) ? item.getCommune().getNom() : "" %></td>
                    <td><%= item.getDebut_date() != null ? item.getDebut_date() : "" %></td>
                    <td><%= item.getFin_date() != null ? item.getFin_date() : "" %></td>
                    <td><%= item.getImpot() != null ? item.getImpot() : "" %></td>
                </tr>
                <% } %>
            </tbody>
        </table>


        <a href="traitement2.jsp">Valider</a>

        <% } else {%>
        <p>Aucune imposition en attente à afficher</p>
        <% } %>

        <script>
            const debutMois = document.getElementById("debut_mois");
            const debutAnnee = document.getElementById("debut_annee");
            const finMois = document.getElementById("fin_mois");
            const finAnnee = document.getElementById("fin_annee");
            
            function mettreAJourFin() {
                if (!debutMois.value || !debutAnnee.value) {
                    finMois.value = "";
                    finAnnee.value = "";
                    return;
                }
                
                let annee = parseInt(debutAnnee.value, 10);
                let mois = parseInt(debutMois.value, 10) + 3;
                
                while (mois > 12) {
                    mois -= 12;
                    annee += 1;
                }
                
                finMois.value = String(mois).padStart(2, "0");
                finAnnee.value = String(annee);
            }
            
            debutMois.addEventListener("change", mettreAJourFin);
            debutAnnee.addEventListener("change", mettreAJourFin);
        </script>
    </body>

</html>