import java.util.*;
import java.time.LocalDate;
import java.util.Scanner;

abstract class Persoana {
    protected String nume;

    public Persoana(String nume) {
        this.nume = nume;
    }

    public String getNume() {
        return nume;
    }
}

class Autor extends Persoana {
    private int id;

    private String nationalitate;
    private int anNastere;

    public Autor(String nume, String nationalitate, int anNastere) {
        super(nume);
        this.nationalitate = nationalitate;
        this.anNastere = anNastere;
        this.id = -1;
    }

    public Autor(int id, String nume, String nationalitate, int anNastere) {
        super(nume);
        this.id = id;
        this.nationalitate = nationalitate;
        this.anNastere = anNastere;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getNationalitate() {
        return nationalitate;
    }
    public int getAnNastere() {
        return anNastere;
    }
}


class Cititor extends Persoana {
    private String email;
    private String nrTelefon;
    private List<Imprumut> imprumuturi = new ArrayList<>();
    private int id;

    public Cititor(String nume, String email, String nrTelefon) {
        super(nume);
        this.email = email;
        this.nrTelefon = nrTelefon;
        this.id = -1;
    }

    public Cititor(int id, String nume, String email, String nrTelefon) {
        super(nume);
        this.id = id;
        this.email = email;
        this.nrTelefon = nrTelefon;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
//    public void imprumutaCarte(Carte carte) {
//        imprumuturi.add(new Imprumut(carte,this));
//    }

    public List<Imprumut> getImprumuturi() {
        return imprumuturi;
    }

    public String getEmail() {
        return email;
    }

    public String getNrTelefon() {
        return nrTelefon;
    }
}

class Bibliotecar extends Persoana {
    private String sectiune;

    public Bibliotecar(String nume, String sectiune) {
        super(nume);
        this.sectiune = sectiune;
    }

    public String getSectiune() {
        return sectiune;
    }
}

class Carte implements Comparable<Carte> {
    private String titlu;
    private Autor autor;
    private int anPublicare;
    private String isbn;
    private int stoc;
    private int id;

    public Carte(String titlu, String numeAutor, int an, String isbn, int stoc) {
        this.titlu = titlu;
        this.anPublicare = an;
        this.isbn = isbn;
        this.stoc = stoc;

        this.autor = AutorDB.getInstance().getAutorDupaNume(numeAutor);
        if (this.autor == null) {
            throw new IllegalArgumentException("Autorul \"" + numeAutor + "\" nu există în baza de date.");
        }
    }

    public Carte(String titlu, Autor autor, int an, String isbn, int stoc) {
        this.titlu = titlu;
        this.autor = autor;
        this.anPublicare = an;
        this.isbn = isbn;
        this.stoc = stoc;
    }
    public Carte(int id,String titlu, Autor autor, int an, String isbn, int stoc) {
        this.titlu = titlu;
        this.autor = autor;
        this.anPublicare = an;
        this.isbn = isbn;
        this.stoc = stoc;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitlu() { return titlu; }
    public Autor getAutor() { return autor; }
    public int getAnPublicare() { return anPublicare; }
    public boolean isDisponibila() { return stoc > 0; }
    public String getIsbn() { return isbn; }
    public int getStoc() {
        return stoc;
    }

    public void scadeStoc() {
        if (stoc > 0) {
            stoc--;
        }
    }

    public void cresteStoc() {
        stoc++;
    }

    @Override
    public int compareTo(Carte o) {
        int cmp = Integer.compare(this.anPublicare, o.anPublicare);
        if (cmp == 0)
            cmp = this.titlu.compareTo(o.titlu);
        return cmp;
    }

    @Override
    public String toString() {
        return titlu + " - " + autor.getNume() + " (" + anPublicare + "), Stoc: " + stoc;
    }
}

class Imprumut {

    private int id;
    private int carteId;
    private int cititorId;
    private LocalDate dataImprumut;
    private LocalDate dataLimita;


    public Imprumut(String titluCarte, String numeCititor) {
        Carte carte = CarteDB.getInstance().getCarteDupaTitlu(titluCarte);
        Cititor cititor = CititorDB.getInstance().getCititorDupaNume(numeCititor);

        if (carte == null || cititor == null) {
            throw new IllegalArgumentException("Cartea sau cititorul nu există în baza de date.");
        }

        this.carteId = carte.getId();
        this.cititorId = cititor.getId();
        this.dataImprumut = LocalDate.now();
        this.dataLimita = dataImprumut.plusDays(30);
    }



    public Imprumut(int id, int carteId, int cititorId, LocalDate dataImprumut, LocalDate dataLimita) {
        this.id = id;
        this.carteId = carteId;
        this.cititorId = cititorId;
        this.dataImprumut = dataImprumut;
        this.dataLimita = dataLimita;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // --- CARTE ID ---
    public int getCarteId() {
        return carteId;
    }

    public void setCarteId(int carteId) {
        this.carteId = carteId;
    }


    public int getCititorId() {
        return cititorId;
    }

    public void setCititorId(int cititorId) {
        this.cititorId = cititorId;
    }


    public LocalDate getDataImprumut() {
        return dataImprumut;
    }

    public LocalDate getDataLimita() {
        return dataLimita;
    }
}


class Sectiune {
    private String nume;
    private List<Carte> carti = new ArrayList<>();

    public Sectiune(String nume) {
        this.nume = nume;
    }

    public void adaugaCarte(Carte c) {
        carti.add(c);
    }

    public List<Carte> getCartiDisponibile() {
        return carti.stream().filter(Carte::isDisponibila).toList();
    }

    public String getNume() {
        return nume;
    }

    public List<Carte> getToateCartile() {
        return carti;
    }
}

class BibliotecaService {
    private Map<String, Sectiune> sectiuni = new HashMap<>();
    private List<Carte> toateCartile = new ArrayList<>();

    public void adaugaSectiune(String nume) {
        sectiuni.putIfAbsent(nume, new Sectiune(nume));
    }

    public void adaugaCarte(String titlu, Autor autor, int an, String isbn, int stoc, String numeSectiune) {
        adaugaSectiune(numeSectiune);
        Carte c = new Carte(titlu, autor, an, isbn, stoc);
        toateCartile.add(c);
        sectiuni.get(numeSectiune).adaugaCarte(c);
    }

    public void adaugaCarte(String titlu, Autor autor, int an, String isbn, String numeSectiune) {
        adaugaCarte(titlu, autor, an, isbn, 1, numeSectiune);
    }

//    public void imprumutaCarte(String titlu, Cititor cititor) {
//        for (Carte c : toateCartile) {
//            if (c.getTitlu().equals(titlu) && c.isDisponibila()) {
//                c.scadeStoc();
//                cititor.imprumutaCarte(c);
//                System.out.println("Carte imprumutata: " + titlu);
//                return;
//            }
//        }
//        System.out.println("Carte indisponibila: " + titlu);
//    }

//    public void returneazaCarte(String titlu, Cititor cititor) {
//        Iterator<Imprumut> it = cititor.getImprumuturi().iterator();
//        while (it.hasNext()) {
//            Imprumut imprumut = it.next();
//            if (imprumut.getCarte().getTitlu().equals(titlu)) {
//                imprumut.getCarte().cresteStoc();
//                it.remove();
//                System.out.println("Carte returnata: " + titlu);
//                return;
//            }
//        }
//        System.out.println("Cartea nu a fost gasita in lista cititorului.");
//    }

    public void afiseazaCartiSectiune(String nume) {
        Sectiune s = sectiuni.get(nume);
        if (s != null) {
            System.out.println("Carti disponibile in sectiunea " + nume + ":");
            for (Carte c : s.getCartiDisponibile()) {
                System.out.println(c);
            }
        } else {
            System.out.println("Sectiunea nu exista.");
        }
    }

    public void afiseazaCartiDupaAutor(String numeAutor) {
        System.out.println("Carti scrise de " + numeAutor + ":");
        for (Carte c : toateCartile) {
            if (c.getAutor().getNume().equals(numeAutor)) {
                System.out.println(c);
            }
        }
    }

    public void afiseazaCartiCititor(Cititor cititor) {
        System.out.println("Carti imprumutate de " + cititor.getNume() + ":");
        for (Imprumut i : cititor.getImprumuturi()) {
            System.out.println(i);
        }
    }

    public void afiseazaCartiSortate() {
        TreeSet<Carte> sortate = new TreeSet<>(toateCartile);
        System.out.println("Carti sortate dupa an:");
        for (Carte c : sortate) {
            System.out.println(c);
        }
    }
}


//        Autor autor = new Autor("Mihai Eminescu", "Romania", 1849);
//        autorDB.adaugaAutor(autor);
////
//        System.out.println("Lista autorilor:");
//        for (Autor a : autorDB.getTotiAutorii()) {
//            System.out.println(a.getNume() + " - " + a.getNationalitate() + " (" + a.getAnNastere() + ")");
//        }
//        CarteDB carteDB = CarteDB.getInstance();
//        Carte carte=new Carte("Aoleu2", "Ion Creanga", 1850, "2282", 203);
//        carteDB.adaugaCarte(carte);
//
//        Carte carte1=new Carte("DAA", "Mihai Eminescu", 1850, "2282", 203);
//        carteDB.adaugaCarte(carte1);
//
//        Carte carte2=new Carte("DAA2", "Mihai Eminescu", 1850, "2282", 203);
//        carteDB.adaugaCarte(carte2);
//        System.out.println("Lista carti:");
//        for(Carte c: carteDB.getToateCartile()){
//            System.out.println(c);
//        }
//        autorDB.actualizeazaNationalitate("Ion Creanga", "Moldova");
//        autorDB.stergeAutor("Ion Creanga");
//    CititorDB cititorDB= CititorDB.getInstance();
//        Cititor cititor=new Cititor("Robert","robert@gmail.com","07245");
//        cititorDB.adaugaCititor(cititor);
//        cititorDB.stergeCititor("Andrei");
//        ImprumutDB imprumutDB = ImprumutDB.getInstance();
//Imprumut imprumut1=new Imprumut("DAA","Robert");
//imprumutDB.adaugaImprumut(imprumut1);
//
//        List<Imprumut> imprumuturi = ImprumutDB.getInstance().getToateImprumuturile();
//
//        for (Imprumut i : imprumuturi) {
//            String numeCititor = CititorDB.getInstance().getNumeCititorDupaId(i.getCititorId());
//            String titluCarte = CarteDB.getInstance().getTitluCarteDupaId(i.getCarteId());
//
//            System.out.println(numeCititor + ", " + titluCarte + ", " +
//                    i.getDataImprumut() + ", " + i.getDataLimita());
//        }
//


public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean ruleaza = true;

        while (ruleaza) {
            System.out.println("1. Autor");
            System.out.println("2. Carte");
            System.out.println("3. Cititor");
            System.out.println("4. Imprumut");
            System.out.println("5. Exit");

            int optiune = scanner.nextInt();
            scanner.nextLine();

            switch (optiune) {
                case 1 -> meniuAutor(scanner);
                case 2 -> meniuCarte(scanner);
                case 3 -> meniuCititor(scanner);
                case 4 -> meniuImprumut(scanner);
                case 5 -> ruleaza = false;
                default -> System.out.println("Optiune invalida.");
            }
        }
    }

    private static void meniuAutor(Scanner scanner) {
        boolean inapoi = false;
        while (!inapoi) {
            System.out.println("1. Adauga autor");
            System.out.println("2. Sterge autor");
            System.out.println("3. Modifica nationalitate autor");
            System.out.println("4. Afiseaza autori");
            System.out.println("5. Inapoi");

            int opt = scanner.nextInt();
            scanner.nextLine();

            AutorDB autorDB = AutorDB.getInstance();
            switch (opt) {
                case 1 -> {
                    System.out.print("Nume: ");
                    String nume = scanner.nextLine();
                    System.out.print("Nationalitate: ");
                    String nat = scanner.nextLine();
                    System.out.print("An nastere: ");
                    int an = scanner.nextInt();
                    scanner.nextLine();
                    autorDB.adaugaAutor(new Autor(nume, nat, an));
                    AuditService.getInstance().logAction("Adauga autor");
                }
                case 2 -> {
                    System.out.print("Nume autor de sters: ");
                    String nume = scanner.nextLine();
                    autorDB.stergeAutor(nume);
                    AuditService.getInstance().logAction("Sterge autor");
                }
                case 3 -> {
                    System.out.print("Nume autor: ");
                    String nume = scanner.nextLine();
                    System.out.print("Noua nationalitate: ");
                    String noua = scanner.nextLine();
                    autorDB.actualizeazaNationalitate(nume, noua);
                    AuditService.getInstance().logAction("Modifica nationalitate autor");
                }
                case 4 -> {
                    autorDB.getTotiAutorii().forEach(a ->
                            System.out.println(a.getNume() + " - " + a.getNationalitate() + " (" + a.getAnNastere() + ")"));
                    AuditService.getInstance().logAction("Afiseaza autori");
                }
                case 5 -> inapoi = true;
                default -> System.out.println("Optiune invalida.");
            }
        }
    }

    private static void meniuCarte(Scanner scanner) {
        boolean inapoi = false;
        while (!inapoi) {
            System.out.println("1. Adauga carte");
            System.out.println("2. Sterge carte");
            System.out.println("3. Afiseaza carti");
            System.out.println("4. Inapoi");

            int opt = scanner.nextInt();
            scanner.nextLine();

            CarteDB carteDB = CarteDB.getInstance();
            switch (opt) {
                case 1 -> {
                    System.out.print("Titlu: ");
                    String titlu = scanner.nextLine();
                    System.out.print("Nume autor: ");
                    String autor = scanner.nextLine();
                    System.out.print("An publicare: ");
                    int an = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("ISBN: ");
                    String isbn = scanner.nextLine();
                    System.out.print("Stoc: ");
                    int stoc = scanner.nextInt();
                    scanner.nextLine();
                    carteDB.adaugaCarte(new Carte(titlu, autor, an, isbn, stoc));
                    AuditService.getInstance().logAction("Adauga carte");
                }
                case 2 -> {
                    System.out.print("Titlu carte de sters: ");
                    String titlu = scanner.nextLine();
                    carteDB.stergeCarte(titlu);
                    AuditService.getInstance().logAction("Sterge carte");
                }
                case 3 -> {
                    carteDB.getToateCartile().forEach(System.out::println);
                    AuditService.getInstance().logAction("Afiseaza carti");
                }
                case 4 -> inapoi = true;
                default -> System.out.println("Optiune invalida.");
            }
        }
    }

    private static void meniuCititor(Scanner scanner) {
        boolean inapoi = false;
        while (!inapoi) {
            System.out.println("1. Adauga cititor");
            System.out.println("2. Sterge cititor");
            System.out.println("3. Afiseaza cititori");
            System.out.println("4. Inapoi");

            int opt = scanner.nextInt();
            scanner.nextLine();

            CititorDB cititorDB = CititorDB.getInstance();
            switch (opt) {
                case 1 -> {
                    System.out.print("Nume: ");
                    String nume = scanner.nextLine();
                    System.out.print("Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Telefon: ");
                    String telefon = scanner.nextLine();
                    cititorDB.adaugaCititor(new Cititor(nume, email, telefon));
                    AuditService.getInstance().logAction("Adauga cititor");
                }
                case 2 -> {
                    System.out.print("Nume cititor de sters: ");
                    String nume = scanner.nextLine();
                    cititorDB.stergeCititor(nume);
                    AuditService.getInstance().logAction("Sterge cititor");
                }
                case 3 -> {
                    cititorDB.getTotiCititorii().forEach(c ->
                            System.out.println(c.getId() + " - " + c.getNume() + ", " + c.getEmail() + ", " + c.getNrTelefon()));
                    AuditService.getInstance().logAction("Afiseaza cititori");
                }
                case 4 -> inapoi = true;
                default -> System.out.println("Optiune invalida.");
            }
        }
    }

    private static void meniuImprumut(Scanner scanner) {
        boolean inapoi = false;
        while (!inapoi) {
            System.out.println("1. Adauga imprumut");
            System.out.println("2. Sterge imprumut");
            System.out.println("3. Afiseaza imprumuturi");
            System.out.println("4. Inapoi");

            int opt = scanner.nextInt();
            scanner.nextLine();

            ImprumutDB imprumutDB = ImprumutDB.getInstance();
            switch (opt) {
                case 1 -> {
                    System.out.print("Nume cititor: ");
                    String nume = scanner.nextLine();
                    System.out.print("Titlu carte: ");
                    String titlu = scanner.nextLine();
                    Imprumut i = new Imprumut(titlu, nume);
                    imprumutDB.adaugaImprumut(i);
                    AuditService.getInstance().logAction("Adauga imprumut");
                }
                case 2 -> {
                    System.out.print("Nume cititor: ");
                    String nume = scanner.nextLine();
                    System.out.print("Titlu carte: ");
                    String titlu = scanner.nextLine();
                    imprumutDB.stergeImprumut(nume, titlu);
                    AuditService.getInstance().logAction("Sterge imprumut");
                }
                case 3 -> {
                    for (Imprumut i : imprumutDB.getToateImprumuturile()) {
                        String nume = CititorDB.getInstance().getNumeCititorDupaId(i.getCititorId());
                        String titlu = CarteDB.getInstance().getTitluCarteDupaId(i.getCarteId());
                        System.out.println(nume + ", " + titlu + ", " + i.getDataImprumut() + ", " + i.getDataLimita());
                    }
                    AuditService.getInstance().logAction("Afiseaza imprumuturi");
                }
                case 4 -> inapoi = true;
                default -> System.out.println("Optiune invalida.");
            }
        }
    }
}


