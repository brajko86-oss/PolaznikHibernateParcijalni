package org.example;
import model.Upisi;
import java.util.List;

import model.Polaznik;
import model.ProgramObrazovanja;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.Scanner;

public class Main {

    private static SessionFactory sessionFactory;

    public static void main(String[] args) {
        sessionFactory = new Configuration().configure().buildSessionFactory();
        Scanner sc = new Scanner(System.in);
        boolean enough = true;

        while (enough) {
            System.out.println("1. Unos novog polaznika");
            System.out.println("2. Unos novog programa obrazovanja");
            System.out.println("3. Upis polaznika na program obrazovanja");
            System.out.println("4. Prebacivanje polaznika na drugi program obrazovanja");
            System.out.println("5. Dohvat podataka o programu obrazovanja");
            System.out.println("6. Izlaz");
            System.out.print("Odaberite opciju: ");

            int action = sc.nextInt();
            sc.nextLine();

            switch (action) {
                case 1:
                    addPolaznik(sc);
                    break;
                case 2:
                    addProgramObrazovanja(sc);
                    break;
                case 3:
                    addPolaznikToProgramObrazovanja(sc);
                    break;
                case 4:
                    switchPolaznikToProgramObrazovanja(sc);
                    break;
                case 5:
                    getProgramObrazovanjaInfo(sc);
                    break;
                case 6:
                    enough = false;
                    System.out.println("HVALA!");
                    break;
                default:
                    System.out.println("Nepoznata opcija, pokušajte ponovno.");
            }
        }
        sessionFactory.close();
        sc.close();
    }

    private static void addPolaznik(Scanner sc) {
        System.out.print("Unesite ime polaznika: ");
        String ime = sc.nextLine();
        System.out.print("Unesite prezime polaznika: ");
        String prezime = sc.nextLine();

        Polaznik p = new Polaznik(ime, prezime);

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(p);
            tx.commit();
            System.out.println("Polaznik dodan!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void addProgramObrazovanja(Scanner sc) {
        System.out.print("Unesite naziv programa: ");
        String naziv = sc.nextLine();
        System.out.print("Unesite broj CSVET bodova: ");
        int csvet = sc.nextInt();
        sc.nextLine();

        ProgramObrazovanja program = new ProgramObrazovanja(naziv, csvet);

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(program);
            tx.commit();
            System.out.println("Program dodan!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void addPolaznikToProgramObrazovanja(Scanner sc) {
        System.out.print("Unesite ID polaznika: ");
        Long idPolaznik = sc.nextLong();
        System.out.print("Unesite ID programa: ");
        Long idProgram = sc.nextLong();
        sc.nextLine();

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            Polaznik p = session.get(Polaznik.class, idPolaznik);
            ProgramObrazovanja program = session.get(ProgramObrazovanja.class, idProgram);

            if (p == null) {
                System.out.println("Polaznik s tim ID-em ne postoji.");
                tx.rollback();
                return;
            }
            if (program == null) {
                System.out.println("Program s tim ID-em ne postoji.");
                tx.rollback();
                return;
            }

            List<Upisi> existing = session.createQuery(
                            "from Upisi where polaznik.id = :pid and programObrazovanja.id = :poid", Upisi.class)
                    .setParameter("pid", idPolaznik)
                    .setParameter("poid", idProgram)
                    .list();

            if (!existing.isEmpty()) {
                System.out.println("Polaznik je već upisan u taj program.");
                tx.rollback();
                return;
            }

            Upisi upis = new Upisi(p, program);
            session.persist(upis);
            tx.commit();
            System.out.println("Polaznik upisan na program!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void switchPolaznikToProgramObrazovanja(Scanner sc) {
        System.out.print("Unesite ID polaznika: ");
        Long idPolaznik = sc.nextLong();
        System.out.print("Unesite ID novog programa: ");
        Long idProgram = sc.nextLong();
        sc.nextLine();

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            Polaznik p = session.get(Polaznik.class, idPolaznik);
            ProgramObrazovanja newProgram = session.get(ProgramObrazovanja.class, idProgram);

            if (p == null) {
                System.out.println("Polaznik s tim ID-em ne postoji.");
                tx.rollback();
                return;
            }
            if (newProgram == null) {
                System.out.println("Program s tim ID-em ne postoji.");
                tx.rollback();
                return;
            }

            List<Upisi> upisi = session.createQuery(
                            "from Upisi where polaznik.id = :pid", Upisi.class)
                    .setParameter("pid", idPolaznik)
                    .list();

            if (upisi.isEmpty()) {
                System.out.println("Polaznik još nije upisan ni u jedan program.");
                tx.rollback();
                return;
            }

            for (Upisi u : upisi) {
                u.setProgramObrazovanja(newProgram);
            }

            tx.commit();
            System.out.println("Polaznik prebačen na novi program!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void getProgramObrazovanjaInfo(Scanner sc) {
        System.out.print("Unesite ID programa: ");
        Long idProgram = sc.nextLong();
        sc.nextLine();

        try (Session session = sessionFactory.openSession()) {
            ProgramObrazovanja program = session.get(ProgramObrazovanja.class, idProgram);
            if (program == null) {
                System.out.println("Program s tim ID-em ne postoji.");
                return;
            }

            List<Upisi> upisi = session.createQuery(
                            "from Upisi where programObrazovanja.id = :poid", Upisi.class)
                    .setParameter("poid", idProgram)
                    .list();

            System.out.println("Polaznici u programu " + program.getNaziv() + ":");
            for (Upisi u : upisi) {
                System.out.printf("- %s %s%n", u.getPolaznik().getIme(), u.getPolaznik().getPrezime());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}