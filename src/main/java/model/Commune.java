package main.java.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class Commune {

    private String id;
    private String nom;

    public Commune() {
    }

    public Commune(String id, String nom) {
        this.setId(id);
        this.setNom(nom);
    }


    public static Batiment[] getBatimentsParCommune(Connection c, String communeId) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans Batiment.getBatimentsParCommune() est null");
        }
        if (communeId == null || communeId.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant de la commune ne peut pas être vide.");
        }

        Vector<Batiment> batiments = new Vector<>();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String sql = "select id, logement, latitude, longitude, commune_id from batiments where commune_id = ? order by id";

        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(communeId.trim()));
            rs = ps.executeQuery();

            Commune commune = Commune.findById(c, communeId.trim());

            while (rs.next()) {
                Batiment bat = new Batiment();
                bat.setId(String.valueOf(rs.getInt("id")));
                bat.setLogement(rs.getString("logement"));
                bat.setLatitude(Double.parseDouble(rs.getString("latitude")));
                bat.setLongitude(Double.parseDouble(rs.getString("longitude")));
                if (commune != null) {
                    bat.setCommune(commune);
                }
                bat.setNiveaux(bat.getAllNiveauCompletsConcerned(c));
                batiments.add(bat);
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la récupération des bâtiments de la commune " + communeId + " : " + e.getMessage(),
                    e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du ResultSet dans Batiment.getBatimentsParCommune() : " + e.getMessage());
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException(
                            "Erreur lors du close du PreparedStatement dans Batiment.getBatimentsParCommune() : " + e.getMessage());
                }
            }
        }

        return batiments.toArray(new Batiment[0]);
    }

    public static Commune findById(Connection c, String id) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans Commune.findById() est null");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant recherché ne peut pas être vide.");
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        Commune commune = null;

        String sql = "select id, nom from communes where id = ?";

        try {
            ps = c.prepareStatement(sql);
            ps.setString(1, id.trim());
            rs = ps.executeQuery();

            if (rs.next()) {
                commune = new Commune();
                commune.setId(String.valueOf(rs.getInt("id")));
                commune.setNom(rs.getString("nom"));
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la recherche de la commune (id=" + id + ") : " + e.getMessage(),
                    e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du ResultSet dans Commune.findById() : " + e.getMessage());
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du PreparedStatement dans Commune.findById() : " + e.getMessage());
                }
            }
        }

        return commune;
    }

    public static Commune[] getCommunes(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans Commune.getCommunes() est null");
        }

        Vector<Commune> communes = new Vector<>();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String sql = "select id, nom from communes order by id";

        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                Commune commune = new Commune();
                commune.setId(String.valueOf(rs.getInt("id")));
                commune.setNom(rs.getString("nom"));
                communes.add(commune);
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la récupération des communes : " + e.getMessage(),
                    e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du ResultSet dans Commune.getCommunes()", e);
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du PreparedStatement dans Commune.getCommunes()", e);
                }
            }
        }

        return communes.toArray(new Commune[0]);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant de la commune ne peut pas être vide.");
        }
        this.id = id.trim();
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la commune ne peut pas être vide.");
        }
        this.nom = nom.trim();
    }
}