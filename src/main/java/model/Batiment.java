package main.java.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class Batiment {
    private String id;
    private String logement;
    private Double latitude;
    private Double longitude;
    private NiveauComplet[] niveaux;
    private Commune commune;

    public Batiment() {
    }

    public Batiment(String id, String logement, Double latitude, Double longitude, NiveauComplet[] niveaux,
            Commune commune) {
        setId(id);
        setLogement(logement);
        setLatitude(latitude);
        setLongitude(longitude);
        setNiveaux(niveaux);
        setCommune(commune);
    }

    public Double calculerImpots(Connection c) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion est nulle dans Batiment.calculerImpots()");
        }
        Double impots = 0.0;

        if (getNiveaux() != null) {
            for (NiveauComplet niveauComplet : getNiveaux()) {
                impots += niveauComplet.calculerImpots(c);
            }
        }
        return impots;
    }

    public NiveauComplet[] getAllNiveauCompletsConcerned(Connection c) throws Exception {

        if (c == null) {
            throw new SQLException("La connexion est nulle dans Batiment.getAllNiveauCompletsConcerned()");
        }

        if (this.getId() == null || this.getId().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "L'identifiant du bâtiment est requis dans getAllNiveauCompletsConcerned().");
        }

        NiveauComplet[] allNiveauComplets = null;
        try {
            allNiveauComplets = NiveauComplet.getAllNiveauxComplets(c);
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la prise de tous les niveaux complets dans Batiment.getAllNiveauCompletsConcerned()");
        }

        Vector<NiveauComplet> concernedNC = new Vector<>();

        String thisBatId = this.getId().trim();

        if (allNiveauComplets != null) {
            for (NiveauComplet nc : allNiveauComplets) {
                if ((nc != null) && (nc.getIdBatiment() != null) && (nc.getIdBatiment()).equals(thisBatId)) {
                    concernedNC.add(nc);
                }
            }
        }
        this.setNiveaux(concernedNC.toArray(new NiveauComplet[0]));
        return concernedNC.toArray(new NiveauComplet[0]);
    }

    public Batiment findById(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion JDBC dans Batiment.findById() est nulle.");
        }

        if (this.getId() == null || this.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant du bâtiment est requis pour findById().");
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        Batiment batiment = null;

        String sql = "select id, logement, latitude, longitude, commune_id from batiments where id = ?";

        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(this.getId().trim()));
            rs = ps.executeQuery();

            if (rs.next()) {
                batiment = new Batiment();
                batiment.setId(String.valueOf(rs.getInt("id")));
                batiment.setLogement(rs.getString("logement"));
                batiment.setLatitude(Double.parseDouble(rs.getString("latitude")));
                batiment.setLongitude(Double.parseDouble(rs.getString("longitude")));

                int communeId = rs.getInt("commune_id");
                if (!rs.wasNull()) {
                    Commune commune = new Commune();
                    commune.setId(String.valueOf(communeId));
                    batiment.setCommune(commune);
                }

                batiment.setNiveaux(batiment.getAllNiveauCompletsConcerned(c));
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la recherche du Batiment d'id " + this.getId() + " : " + e.getMessage(), e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du ResultSet dans Batiment.findById()", e);
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du PreparedStatement dans Batiment.findById()", e);
                }
            }
        }

        return batiment;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant du bâtiment ne peut pas être vide.");
        }
        this.id = id.trim();
    }

    public String getLogement() {
        return logement;
    }

    public void setLogement(String logement) {
        if (logement == null || logement.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du logement ne peut pas être vide.");
        }
        this.logement = logement.trim();
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        if (latitude == null || latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("La latitude doit être comprise entre -90 et 90.");
        }
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        if (longitude == null || longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("La longitude doit être comprise entre -180 et 180.");
        }
        this.longitude = longitude;
    }

    public NiveauComplet[] getNiveaux() {
        return niveaux;
    }

    public void setNiveaux(NiveauComplet[] niveaux) {
        if (niveaux == null) {
            throw new IllegalArgumentException("Le tableau des niveaux ne peut pas être nul.");
        }
        this.niveaux = niveaux;
    }

    public Commune getCommune() {
        return commune;
    }

    public void setCommune(Commune commune) {
        if (commune == null) {
            throw new IllegalArgumentException("La commune ne peut pas être nulle.");
        }
        this.commune = commune;
    }
}