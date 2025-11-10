import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AutorDB {
    private static AutorDB instance;
    private final Connection connection;

    private AutorDB() {
        this.connection = DatabaseConnection.getConnection();
    }

    public static AutorDB getInstance() {
        if (instance == null) {
            instance = new AutorDB();
        }
        return instance;
    }

    public void adaugaAutor(Autor autor) {
        String sql = "INSERT INTO autor(nume, nationalitate, an_nastere) VALUES (?, ?, ?)";
        try {
            PreparedStatement ste = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ste.setString(1, autor.getNume());
            ste.setString(2, autor.getNationalitate());
            ste.setInt(3, autor.getAnNastere());
            ste.executeUpdate();

            ResultSet tabel = ste.getGeneratedKeys();
            if (tabel.next()) {
                autor.setId(tabel.getInt(1));
                System.out.println("Autor adaugat cu ID: " + autor.getId());
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la adaugare autor: " + e.getMessage());
        }
    }

    public List<Autor> getTotiAutorii() {
        List<Autor> lista = new ArrayList<>();
        String sql = "SELECT * FROM autor";
        try {
            Statement ste = connection.createStatement();
            ResultSet tabel = ste.executeQuery(sql);

            while (tabel.next()) {
                int id = tabel.getInt("id");
                String nume = tabel.getString("nume");
                String nat = tabel.getString("nationalitate");
                int an = tabel.getInt("an_nastere");
                lista.add(new Autor(id, nume, nat, an));
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la citire autori: " + e.getMessage());
        }
        return lista;
    }

    public void actualizeazaNationalitate(String nume, String nouaNationalitate) {
        String sql = "UPDATE autor SET nationalitate = ? WHERE nume = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, nouaNationalitate);
            ste.setString(2, nume);
            int rows = ste.executeUpdate();

            if (rows > 0)
                System.out.println("Nationalitate actualizata.");
            else
                System.out.println("Autorul nu a fost gasit.");

            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la actualizare: " + e.getMessage());
        }
    }

    public void stergeAutor(String nume) {
        String sql = "DELETE FROM autor WHERE nume = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, nume);
            int rows = ste.executeUpdate();

            if (rows > 0)
                System.out.println("Autor sters.");
            else
                System.out.println("Autorul nu a fost gasit.");

            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la stergere: " + e.getMessage());
        }
    }

    public int getIdAutorDupaNume(String nume) {
        String sql = "SELECT id FROM autor WHERE nume = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, nume);
            ResultSet rs = ste.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                rs.close();
                ste.close();
                return id;
            }
            rs.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la cautare autor: " + e.getMessage());
        }
        return -1;
    }

    public Autor getAutorDupaNume(String nume) {
        String sql = "SELECT * FROM autor WHERE nume = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, nume);
            ResultSet rs = ste.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String nationalitate = rs.getString("nationalitate");
                int anNastere = rs.getInt("an_nastere");
                rs.close();
                ste.close();
                return new Autor(id, nume, nationalitate, anNastere);
            }
            rs.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la cautare autor: " + e.getMessage());
        }
        return null;
    }

    public Autor getAutorDupaId(int id) {
        String sql = "SELECT * FROM autor WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String nume = rs.getString("nume");
                String nationalitate = rs.getString("nationalitate");
                int an = rs.getInt("an_nastere");
                rs.close();
                stmt.close();
                return new Autor(id, nume, nationalitate, an);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Eroare la cautare autor dupa ID: " + e.getMessage());
        }
        return null;
    }

}
