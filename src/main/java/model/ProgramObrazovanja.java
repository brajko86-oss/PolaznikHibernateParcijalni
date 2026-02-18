package model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ProgramObrazovanja")
public class ProgramObrazovanja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProgramObrazovanjaID")
    private Integer id;
    @Column(name = "Naziv")
    private String naziv;
    private int CSVET;

    @OneToMany(mappedBy = "programObrazovanja")
    private Set<Upisi> upisi = new HashSet<>();

    public ProgramObrazovanja() {
    }

    public ProgramObrazovanja(String naziv, int CSVET) {
        this.naziv = naziv;
        this.CSVET = CSVET;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public int getCSVET() {
        return CSVET;
    }

    public void setCSVET(int CSVET) {
        this.CSVET = CSVET;
    }

    public Set<Upisi> getUpisi() {
        return upisi;
    }

    public void setUpisi(Set<Upisi> upisi) {
        this.upisi = upisi;
    }
}
