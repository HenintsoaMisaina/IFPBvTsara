package main.java.model;

import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class NiveauComplet extends Niveau {

    private Batiment batiment;
    private Double coeffRevetement;
    private Double prixUnitaire;

    public NiveauComplet() {
        super();
    }

    public NiveauComplet(Batiment batiment, Double coeffRevetement, Double prixUnitaire) {
        this.batiment = batiment;
        this.coeffRevetement = coeffRevetement;
        this.prixUnitaire = prixUnitaire;
    }

    public NiveauComplet(int niveau, double surface, String typeRevetement, String idBatiment, Batiment batiment,
            Double coeffRevetement, Double prixUnitaire) {
        super(niveau, surface, typeRevetement, idBatiment);
        this.batiment = batiment;
        this.coeffRevetement = coeffRevetement;
        this.prixUnitaire = prixUnitaire;
    }

    @Override 
    public Double calculerImpots(Connection c) throws SQLException {
        if (getPrixUnitaire() != null && getCoeffRevetement() != null && getSurface() != null) {
            return getCoeffRevetement() * getPrixUnitaire() * getSurface();
        }
        return null;
    }

    public static NiveauComplet[] getAllNiveauxComplets(Connection c) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion dans NiveauComplet().getAllNiveauxComplet() est nulle");
        }
        List<NiveauComplet> ncs = new ArrayList<>();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String sql = "select * from v_impots_par_niveaux";

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();

            String batId = "";
            int i = 0;

            while (rs.next()) {
                String currentBatId = rs.getString("batiment_id");
                if (!batId.equalsIgnoreCase(currentBatId)) {
                    i = 0;
                    batId = currentBatId;
                }
                NiveauComplet nc = new NiveauComplet();
                nc.setId(String.valueOf(rs.getInt("id")));
                nc.setNiveau(i);
                nc.setSurface(rs.getDouble("surface"));
                nc.setIdBatiment(rs.getString("batiment_id"));
                nc.setTypeRevetement(rs.getString("type_revetement"));

                if (currentBatId != null) {
                    Batiment b = new Batiment();
                    b.setId(rs.getString("batiment_id"));
                    nc.setBatiment(b);
                }

                nc.setCoeffRevetement(rs.getDouble("coefficient"));
                nc.setPrixUnitaire(rs.getDouble("prix_unitaire"));

                i++;

                ncs.add(nc);
            }

        } catch (Exception e) {
            throw new SQLException("Erreur lors de la prise des NiveauComplet dans NC.getAllNC()");
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new SQLException("Erreur lors de la fermeture du ResultSet dans getAllNiveauxComplets()", e);
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new SQLException(
                            "Erreur lors de la fermeture du PreparedStatement dans getAllNiveauxComplets()", e);
                }
            }
        }

        return ncs.toArray(new NiveauComplet[0]);
    }

    public Batiment getBatiment() {
        return batiment;
    }

    public void setBatiment(Batiment batiment) {
        this.batiment = batiment;
    }

    public Double getCoeffRevetement() {
        return coeffRevetement;
    }

    public void setCoeffRevetement(Double coeffRevetement) {
        this.coeffRevetement = coeffRevetement;
    }

    public Double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(Double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

}
