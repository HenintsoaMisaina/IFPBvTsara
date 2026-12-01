package main.java.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.Vector;

public class Imposition {
    private String id;
    private Date debut_date;
    private Date fin_date;
    private Commune commune;
    private Double impot;

    public Imposition() {
    }

    public Imposition(String id, Date debut_date, Date fin_date, Commune commune, Double impot) {
        this.setId(id);
        this.setDebut_date(debut_date);
        this.setFin_date(fin_date);
        this.setCommune(commune);
        this.setImpot(impot);
    }

    public Double calculerImpotParCommune(Connection c) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion dans Imposition.calculerImpotCommune() est null");
        }

        if (this.getCommune() == null || this.getCommune().getId() == null) {
            throw new IllegalArgumentException("La commune est requise pour calculer l'impôt.");
        }

        Batiment[] batiments = Commune.getBatimentsParCommune(c, this.getCommune().getId());
        Double total = 0.0;
        for (Batiment bat : batiments) {
            try {
                total += bat.calculerImpots(c);
            } catch (Exception e) {
                throw new Exception(
                        "Erreur lors du calcul des impots par batiment dans les communes : " + e.getMessage());
            }
        }

        return total;

    }

    public static void validerImpositionEnAttente(Connection c, Imposition[] enAttente, Imposition[] valides) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion dans Imposition.validerImpositionEnAttente() est nulle");
        }

        try {
            c.setAutoCommit(false);
            for (Imposition imposition : enAttente) {
                imposition.invaliderImpositionValide(c, valides);
                imposition.insererImpositionValide(c);
                imposition.deleteImpositionInvalide(c);
            }
            c.commit();
        } catch (Exception e) {
            c.rollback();
            throw new Exception("Erreur de qlq chose dans Imposition.validerImpositionEnAttente() : " + e.getMessage());
        }
    }

    public void invaliderImpositionValide(Connection c, Imposition[] valides) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion dans Imposition.invaliderImpositionValide() est nulle");
        }

        try {
            c.setAutoCommit(false);
            for (Imposition imposition : valides) {
                if (this.checkImpositionMitovy(imposition)) {
                    imposition.deleteImpositionValide(c);
                    imposition.insererImpositionInvalide(c);
                }
            }
            c.commit();
        } catch (Exception e) {
            c.rollback();
            throw new Exception("Erreur de qlq chose dans Imposition.invaliderImpositionValide() : " + e.getMessage());
        }
    }

    public void invaliderImpositionEnAttente(Connection c, Imposition[] enAttente) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion dans Imposition.invaliderImposition() est nulle");
        }

        try {
            c.setAutoCommit(false);
            for (Imposition imposition : enAttente) {
                if (this.checkImpositionMitovy(imposition)) {
                    imposition.insererImpositionInvalide(c);
                }
            }
            // this.insererImposition(c);
            c.commit();
        } catch (Exception e) {
            c.rollback();
            throw new Exception("erreur lors de qlq chose dans Imposition.invaliderImposition() : " + e.getMessage());
        }

    }

    public boolean checkImpositionMitovy(Imposition other) {
        if (other == null) {
            return false;
        }

        long d1Debut = this.getDebut_date() != null ? this.getDebut_date().getTime() : 0L;
        long d2Debut = other.getDebut_date() != null ? other.getDebut_date().getTime() : 0L;

        long d1Fin = this.getFin_date() != null ? this.getFin_date().getTime() : 0L;
        long d2Fin = other.getFin_date() != null ? other.getFin_date().getTime() : 0L;

        boolean memeDebut = this.getDebut_date() != null && other.getDebut_date() != null && d1Debut == d2Debut;
        boolean memeFin = this.getFin_date() != null && other.getFin_date() != null && d1Fin == d2Fin;

        boolean memeImpot = java.util.Objects.equals(this.getImpot(), other.getImpot());

        String idCom1 = (this.getCommune() != null) ? this.getCommune().getId() : null;
        String idCom2 = (other.getCommune() != null) ? other.getCommune().getId() : null;
        boolean memeCommune = java.util.Objects.equals(idCom1, idCom2);

        return memeDebut && memeFin && memeImpot && memeCommune;
    }

    public static Imposition[] getAllImpositionsEnAttente(Connection c) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion est nulle dans Imposition.getAllImpositionsEnAttente()");
        }

        String sql = "select * from v_imposition_attente";

        Vector<Imposition> toreturn = new Vector<>();

        try (PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                Imposition imp = new Imposition();
                imp.setId(String.valueOf(rs.getInt("id")));
                imp.setDebut_date(rs.getDate("debut_date"));
                imp.setFin_date(rs.getDate("fin_date"));
                imp.setCommune(Commune.findById(c, rs.getString("commune_id")));
                imp.setImpot(rs.getDouble("impot"));
                toreturn.add(imp);
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la prise des impositions en attente dans Imposition.getAllImpositionsEnAttente() : "
                            + e.getMessage());
        }

        return toreturn.toArray(new Imposition[0]);

    }

    public static Imposition[] getAllImpositionsValides(Connection c) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion est nulle dans Imposition.getAllImpositionsValides()");
        }

        String sql = "select imposition_id, debut_date, fin_date, commune_id, impot from v_imp_val";

        Vector<Imposition> toreturn = new Vector<>();

        try (PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                Imposition imp = new Imposition();
                imp.setId(String.valueOf(rs.getInt("imposition_id")));
                imp.setDebut_date(rs.getDate("debut_date"));
                imp.setFin_date(rs.getDate("fin_date"));
                imp.setCommune(Commune.findById(c, rs.getString("commune_id")));
                imp.setImpot(rs.getDouble("impot"));
                toreturn.add(imp);
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la prise des impositions valides dans Imposition.getAllImpositionsValides() : "
                            + e.getMessage());
        }

        return toreturn.toArray(new Imposition[0]);
    }

    public static Imposition[] getAllImpositionsInvalides(Connection c) throws Exception {
        if (c == null) {
            throw new SQLException("La connexion est nulle dans Imposition.getAllImpositionsInvalides()");
        }

        String sql = "select imposition_id, debut_date, fin_date, commune_id, impot from v_imp_inval";

        Vector<Imposition> toreturn = new Vector<>();

        try (PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                Imposition imp = new Imposition();
                imp.setId(String.valueOf(rs.getInt("imposition_id")));
                imp.setDebut_date(rs.getDate("debut_date"));
                imp.setFin_date(rs.getDate("fin_date"));
                imp.setCommune(Commune.findById(c, rs.getString("commune_id")));
                imp.setImpot(rs.getDouble("impot"));
                toreturn.add(imp);
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la prise des impositions invalides dans Imposition.getAllImpositionsInvalides() : "
                            + e.getMessage());
        }

        return toreturn.toArray(new Imposition[0]);
    }

    public void insererImposition(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans imposition.insererImposition() est null");
        }
        if (this.getCommune() == null || this.getCommune().getId() == null) {
            throw new IllegalArgumentException("La commune de l'imposition ne peut pas être nulle.");
        }

        String sql = "insert into impositions (debut_date, fin_date, impot, commune_id) values (?, ?, ?, ?)";
        PreparedStatement ps = null;

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(this.getDebut_date().getTime()));
            ps.setDate(2, new java.sql.Date(this.getFin_date().getTime()));
            ps.setDouble(3, this.getImpot());
            ps.setInt(4, Integer.parseInt(this.getCommune().getId()));
            ps.executeUpdate();
            c.commit();
        } catch (Exception e) {
            if (c != null) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    throw new SQLException("Erreur lors du rollback : " + rollbackEx.getMessage(), e);
                }
            }
            throw new SQLException("Erreur lors de l'insertion de l'imposition : " + e.getMessage(), e);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException(
                            "Erreur lors du close du PreparedStatement dans imposition.insererImposition() : "
                                    + e.getMessage(),
                            e);
                }
            }
        }
    }

    public void insererImpositionValide(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans imposition.insererImpositionValide() est null");
        }

        String sql = "insert into impositions_valide (imposition_id) values (?)";
        PreparedStatement ps = null;

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(this.getId()));
            ps.executeUpdate();
            c.commit();
        } catch (Exception e) {
            if (c != null) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    throw new SQLException("Erreur lors du rollback : " + rollbackEx.getMessage(), e);
                }
            }
            throw new SQLException("Erreur lors de l'insertion de l'impositionValide : " + e.getMessage(), e);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException(
                            "Erreur lors du close du PreparedStatement dans imposition.insererImpositionValide() : "
                                    + e.getMessage(),
                            e);
                }
            }
        }
    }

    public void deleteImpositionValide(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans imposition.deleteImpositionValide() est null");
        }

        String sql = "delete from impositions_valide where imposition_id = ?";
        PreparedStatement ps = null;

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(this.getId()));
            ps.executeUpdate();
            c.commit();
        } catch (Exception e) {
            if (c != null) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    throw new SQLException("Erreur lors du rollback : " + rollbackEx.getMessage(), e);
                }
            }
            throw new SQLException("Erreur lors du delete de l'impositionValide : " + e.getMessage(), e);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException(
                            "Erreur lors du close du PreparedStatement dans imposition.deleteImpositionValide() : "
                                    + e.getMessage(),
                            e);
                }
            }
        }
    }

    public void insererImpositionInvalide(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans imposition.insererImpositionInvalide() est null");
        }

        String sql = "insert into impositions_invalide (imposition_id) values (?)";
        PreparedStatement ps = null;

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(this.getId()));
            ps.executeUpdate();
            c.commit();
        } catch (Exception e) {
            if (c != null) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    throw new SQLException("Erreur lors du rollback : " + rollbackEx.getMessage(), e);
                }
            }
            throw new SQLException("Erreur lors de l'insertion de l'impositionInvalide : " + e.getMessage(), e);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException(
                            "Erreur lors du close du PreparedStatement dans imposition.insererImpositionInvalide() : "
                                    + e.getMessage(),
                            e);
                }
            }
        }
    }

    public void deleteImpositionInvalide(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans imposition.deleteImpositionInvalide() est null");
        }

        String sql = "delete from impositions_invalide where imposition_id = ?";
        PreparedStatement ps = null;

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(this.getId()));
            ps.executeUpdate();
            c.commit();
        } catch (Exception e) {
            if (c != null) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    throw new SQLException("Erreur lors du rollback : " + rollbackEx.getMessage(), e);
                }
            }
            throw new SQLException("Erreur lors du delete de l'impositionInvalide : " + e.getMessage(), e);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException(
                            "Erreur lors du close du PreparedStatement dans imposition.deleteImpositionInvalide() : "
                                    + e.getMessage(),
                            e);
                }
            }
        }
    }

    public static Imposition[] getAllImpositions(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans Imposition.getAllImpositions() est null");
        }

        Vector<Imposition> allImpositions = new Vector<>();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String sql = "select id, debut_date, fin_date, impot, commune_id from impositions order by id";

        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                Imposition imp = new Imposition();
                imp.setId(String.valueOf(rs.getInt("id")));
                imp.setDebut_date(rs.getDate("debut_date"));
                imp.setFin_date(rs.getDate("fin_date"));
                imp.setImpot(rs.getDouble("impot"));

                String communeIdStr = String.valueOf(rs.getInt("commune_id"));
                Commune com = Commune.findById(c, communeIdStr);
                if (com != null) {
                    imp.setCommune(com);
                }

                allImpositions.add(imp);
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la récupération de toutes les impositions : " + e.getMessage(),
                    e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du ResultSet dans Imposition.getAllImpositions()", e);
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException(
                            "Erreur lors du close du PreparedStatement dans Imposition.getAllImpositions()", e);
                }
            }
        }

        return allImpositions.toArray(new Imposition[0]);
    }

    public Imposition getImposition(Connection c) throws SQLException {
        if (c == null) {
            throw new SQLException("La connexion dans imposition.getImposition() est null");
        }

        String sql = "select id, debut_date, fin_date, impot, commune_id from impositions where id = ?";
        PreparedStatement ps = null;
        ResultSet rs = null;
        Imposition imp = new Imposition();

        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(this.getId()));
            rs = ps.executeQuery();

            if (rs.next()) {
                imp.setId(String.valueOf(rs.getInt("id")));
                imp.setDebut_date(rs.getDate("debut_date"));
                imp.setFin_date(rs.getDate("fin_date"));
                imp.setImpot(rs.getDouble("impot"));

                String communeIdStr = String.valueOf(rs.getInt("commune_id"));
                Commune com = Commune.findById(c, communeIdStr);
                if (com != null) {
                    imp.setCommune(com);
                }
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Erreur lors de la récupération de l'imposition " + getId() + " : " + e.getMessage(),
                    e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du ResultSet dans Imposition.getImposition()", e);
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (Exception e) {
                    throw new SQLException("Erreur lors du close du PreparedStatement dans Imposition.getImposition()",
                            e);
                }
            }
        }

        return imp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant de l'imposition ne peut pas être vide.");
        }
        this.id = id.trim();
    }

    public Date getDebut_date() {
        return debut_date;
    }

    public void setDebut_date(Date debut_date) {
        if (debut_date == null) {
            throw new IllegalArgumentException("La date de début ne peut pas être nulle.");
        }
        if (this.fin_date != null && debut_date.after(this.fin_date)) {
            throw new IllegalArgumentException("La date de début ne peut pas être postérieure à la date de fin.");
        }
        this.debut_date = debut_date;
    }

    public Date getFin_date() {
        return fin_date;
    }

    public void setFin_date(Date fin_date) {
        if (fin_date == null) {
            throw new IllegalArgumentException("La date de fin ne peut pas être nulle.");
        }
        if (this.debut_date != null && fin_date.before(this.debut_date)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début.");
        }
        this.fin_date = fin_date;
    }

    public Double getImpot() {
        return impot;
    }

    public void setImpot(Double impot) {
        if (impot == null || impot < 0.0) {
            throw new IllegalArgumentException("Le montant de l'impôt ne peut pas être nul ou négatif.");
        }
        this.impot = impot;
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