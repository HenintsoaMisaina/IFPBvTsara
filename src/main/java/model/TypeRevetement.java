package main.java.model;

public class TypeRevetement {
    private String id ;
    private String type;
    private Double coeff;

    public TypeRevetement() {
    }
    
    public TypeRevetement(String id, String type, Double coeff) {
        this.id = id;
        this.type = type;
        this.coeff = coeff;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public Double getCoeff() {
        return coeff;
    }
    public void setCoeff(Double coeff) {
        this.coeff = coeff;
    }
}
