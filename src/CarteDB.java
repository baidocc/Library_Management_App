import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarteDB {
    private static CarteDB instance;
    private final Connection connection;

    private CarteDB() {
        this.connection = DatabaseConnection.getConnection();
    }

    public static CarteDB getInstance() {
        if (instance == null) {
            instance = new CarteDB();
        }
        return instance;
    }

    public void adaugaCarte(Carte carte) {
        String sql = "INSERT INTO carte(titlu, autor_id, an_publicare, isbn, stoc) VALUES (?, ?, ?, ?, ?)";
        try {
            int autorId = AutorDB.getInstance().getIdAutorDupaNume(carte.getAutor().getNume());
            if (autorId == -1) {
                System.out.println("Autorul nu exista in baza de date.");
                return;
            }

            PreparedStatement ste = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ste.setString(1, carte.getTitlu());
            ste.setInt(2, autorId);
            ste.setInt(3, carte.getAnPublicare());
            ste.setString(4, carte.getIsbn());
            ste.setInt(5, carte.getStoc());
            ste.executeUpdate();

            ResultSet tabel = ste.getGeneratedKeys();
            if (tabel.next()) {
                int id = tabel.getInt(1);
                carte.setId(id);
                System.out.println("Carte adaugata cu ID: " + id);
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la adaugare carte: " + e.getMessage());
        }
    }

    public List<Carte> getToateCartile() {
        List<Carte> carti = new ArrayList<>();
        String sql = "SELECT * FROM carte";
        try {
            Statement ste = connection.createStatement();
            ResultSet tabel = ste.executeQuery(sql);

            while (tabel.next()) {
                int id = tabel.getInt("id");
                String titlu = tabel.getString("titlu");
                int autorId = tabel.getInt("autor_id");
                int an = tabel.getInt("an_publicare");
                String isbn = tabel.getString("isbn");
                int stoc = tabel.getInt("stoc");

                Autor autor = AutorDB.getInstance().getAutorDupaId(autorId);
                if (autor != null) {
                    carti.add(new Carte(id, titlu, autor, an, isbn, stoc));
                }
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la citire carti: " + e.getMessage());
        }
        return carti;
    }

    public Carte getCarteDupaTitlu(String titlu) {
        String sql = "SELECT * FROM carte WHERE titlu = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, titlu.trim());
            ResultSet tabel = ste.executeQuery();


            if (tabel.next()) {
                int id = tabel.getInt("id");
                int autorId = tabel.getInt("autor_id");
                int an = tabel.getInt("an_publicare");
                String isbn = tabel.getString("isbn");
                int stoc = tabel.getInt("stoc");

                Autor autor = AutorDB.getInstance().getAutorDupaId(autorId);
                tabel.close();
                ste.close();

                if (autor != null) {
                    return new Carte(id, titlu, autor, an, isbn, stoc);
                }
            } else {
                tabel.close();
                ste.close();
            }
        } catch (SQLException e) {
            System.out.println("Eroare la cautare carte dupa titlu: " + e.getMessage());
        }
        return null;
    }

    public void actualizeazaStoc(String titluCarte, int nouStoc) {
        String sql = "UPDATE carte SET stoc = ? WHERE titlu = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setInt(1, nouStoc);
            ste.setString(2, titluCarte);
            int rows = ste.executeUpdate();
            System.out.println(rows > 0 ? "Stoc actualizat." : "Cartea nu a fost gasita.");
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la actualizare stoc: " + e.getMessage());
        }
    }

    public void stergeCarte(String titluCarte) {
        String sql = "DELETE FROM carte WHERE titlu = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, titluCarte);
            int rows = ste.executeUpdate();
            System.out.println(rows > 0 ? "Carte stearsa." : "Cartea nu a fost gasita.");
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la stergere carte: " + e.getMessage());
        }
    }

    public String getTitluCarteDupaId(int id) {
        String sql = "SELECT titlu FROM carte WHERE id = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setInt(1, id);
            ResultSet tabel = ste.executeQuery();
            if (tabel.next()) {
                String titlu = tabel.getString("titlu");
                tabel.close();
                ste.close();
                return titlu;
            }
            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la cautare titlu carte dupa ID: " + e.getMessage());
        }
        return null;
    }
}
