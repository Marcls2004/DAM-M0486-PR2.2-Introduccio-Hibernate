package com.project;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "ciutada")
public class Ciutada implements Serializable {

    // Clau primària autoincremental de la taula ciutada
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ciutadaId", unique = true, nullable = false)
    private long ciutadaId;

    @Column(name = "nom")
    private String nom;

    @Column(name = "cognom")
    private String cognom;

    @Column(name = "edat")
    private int edat;

    // Clau forana que vincula cada ciutadà amb la seva ciutat (relació N:1)
    @ManyToOne
    @JoinColumn(name = "ciutatId")
    private Ciutat ciutat;

    // Constructor buit obligatori per a Hibernate/JPA
    public Ciutada() {}

    public Ciutada(String nom, String cognom, int edat) {
        this.nom = nom;
        this.cognom = cognom;
        this.edat = edat;
    }

    // Getters i Setters
    public long getCiutadaId() { return ciutadaId; }
    public void setCiutadaId(long ciutadaId) { this.ciutadaId = ciutadaId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCognom() { return cognom; }
    public void setCognom(String cognom) { this.cognom = cognom; }

    public int getEdat() { return edat; }
    public void setEdat(int edat) { this.edat = edat; }

    public Ciutat getCiutat() { return ciutat; }
    public void setCiutat(Ciutat ciutat) { this.ciutat = ciutat; }

    @Override
    public String toString() {
        return this.ciutadaId + ": " + this.nom + " " + this.cognom + " (" + this.edat + " anys)";
    }
}
