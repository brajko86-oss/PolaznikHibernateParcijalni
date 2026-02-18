package model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Polaznik")
public class Polaznik {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PolaznikID")
    private Integer id;
    @Column(name = "Ime")
    private String ime;
    @Column(name = "Prezime")
    private String prezime;

    @OneToMany(mappedBy = "polaznik")
    private Set<Upisi> upisi = new HashSet<>();

    public Polaznik() {
    }

    public Polaznik(String ime, String prezime) {
        this.ime = ime;
        this.prezime = prezime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public Set<Upisi> getUpisi() {
        return upisi;
    }

    public void setUpisi(Set<Upisi> upisi) {
        this.upisi = upisi;
    }
}
