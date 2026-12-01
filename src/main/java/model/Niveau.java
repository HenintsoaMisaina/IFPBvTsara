package main.java.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Niveau {

    private String id;
    private int niveau;
    private Double surface;
    private String typeRevetement;
    private String idBatiment;

    public Niveau() {
    }

    public Niveau(int niveau, Double surface, String typeRevetement, String idBatiment) {
        this.setNiveau(niveau);
        this.setSurface(surface);
        this.setTypeRevetement(typeRevetement);
        this.setIdBatiment(idBatiment);
    }

    public Double calculerImpots(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion JDBC dans Niveau.calculerImpots() est nulle.");
        }

        NiveauComplet nc = new NiveauComplet();

        String sql = "select surface, coefficient, prix_unitaire from v_impots_par_niveaux where id = ?";
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(this.getId()));
            rs = ps.executeQuery();

            if (rs.next()) {
                nc.setSurface(rs.getDouble("surface"));
                nc.setCoeffRevetement(rs.getDouble("coefficient"));
                nc.setPrixUnitaire(rs.getDouble("prix_unitaire"));
            }
        } catch (Exception e) {
            throw new SQLException("Erreur lors du calcul des impôts par niveau : " + e.getMessage());
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du Resultset dans Niveau.calculerImpots()", e);
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du PreparedStatement dans Niveau.calculerImpots()", e);
                }
            }
        }
        return nc.getSurface() * nc.getCoeffRevetement() * nc.getPrixUnitaire();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getNiveau() {
        return niveau;
    }

    public void setNiveau(int niveau) {
        this.niveau = niveau;
    }

    public Double getSurface() {
        return surface;
    }

    public void setSurface(Double surface) {
        this.surface = surface;
    }

    public String getTypeRevetement() {
        return typeRevetement;
    }

    public void setTypeRevetement(String typeRevetement) {
        this.typeRevetement = typeRevetement;
    }

    public String getIdBatiment() {
        return idBatiment;
    }

    public void setIdBatiment(String idBatiment) {
        this.idBatiment = idBatiment;
    }

}
