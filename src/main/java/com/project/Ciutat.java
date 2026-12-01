package com.project;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "ciutat")
public class Ciutat implements Serializable {

    // Clau primària autoincremental de la taula ciutat
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ciutatId", unique = true, nullable = false)
    private long ciutatId;

    @Column(name = "nom")
    private String nom;

    @Column(name = "pais")
    private String pais;

    @Column(name = "poblacio")
    private int poblacio;

    // Relació 1:N amb Ciutada. FetchType.EAGER carrega els ciutadans automàticament amb la ciutat
    @OneToMany(mappedBy = "ciutat", fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Ciutada> ciutadans = new HashSet<>();

    // Constructor buit obligatori per a Hibernate/JPA
    public Ciutat() {}

    public Ciutat(String nom, String pais, int poblacio) {
        this.nom = nom;
        this.pais = pais;
        this.poblacio = poblacio;
    }

    // Getters i Setters
    public long getCiutatId() { return ciutatId; }
    public void setCiutatId(long ciutatId) { this.ciutatId = ciutatId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    public int getPoblacio() { return poblacio; }
    public void setPoblacio(int poblacio) { this.poblacio = poblacio; }

    public Set<Ciutada> getCiutadans() { return ciutadans; }
    public void setCiutadans(Set<Ciutada> ciutadans) { this.ciutadans = ciutadans; }

    @Override
    public String toString() {
        String llistatCiutadans = "[]";
        if (ciutadans != null && !ciutadans.isEmpty()) {
            // Ordenem els ciutadans per ID i els formatem separats per '|'
            llistatCiutadans = "[" + ciutadans.stream()
                .sorted(Comparator.comparingLong(Ciutada::getCiutadaId))
                .map(c -> c.getNom() + " " + c.getCognom())
                .collect(Collectors.joining(" | ")) + "]";
        }
        return this.ciutatId + ": " + this.nom + " (" + this.pais + "), Població: " + this.poblacio + ", Ciutadans: " + llistatCiutadans;
    }
}
