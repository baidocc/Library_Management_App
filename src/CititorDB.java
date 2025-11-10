import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CititorDB {
    private static CititorDB instance;
    private final Connection connection;

    private CititorDB() {
        this.connection = DatabaseConnection.getConnection();
    }

    public static CititorDB getInstance() {
        if (instance == null) {
            instance = new CititorDB();
        }
        return instance;
    }

    public void adaugaCititor(Cititor cititor) {
        String sql = "INSERT INTO cititor(nume, email, nr_telefon) VALUES (?, ?, ?)";
        try {
            PreparedStatement ste = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ste.setString(1, cititor.getNume());
            ste.setString(2, cititor.getEmail());
            ste.setString(3, cititor.getNrTelefon());
            ste.executeUpdate();

            ResultSet tabel = ste.getGeneratedKeys();
            if (tabel.next()) {
                cititor.setId(tabel.getInt(1));
                System.out.println("Cititor adaugat cu ID: " + cititor.getId());
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la adaugare cititor: " + e.getMessage());
        }
    }

    public List<Cititor> getTotiCititorii() {
        List<Cititor> lista = new ArrayList<>();
        String sql = "SELECT * FROM cititor";
        try {
            Statement ste = connection.createStatement();
            ResultSet tabel = ste.executeQuery(sql);

            while (tabel.next()) {
                String nume = tabel.getString("nume");
                String email = tabel.getString("email");
                String telefon = tabel.getString("nr_telefon");
                lista.add(new Cititor(nume, email, telefon));
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la citire cititori: " + e.getMessage());
        }
        return lista;
    }

    public void actualizeazaEmail(String nume, String emailNou) {
        String sql = "UPDATE cititor SET email = ? WHERE nume = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, emailNou);
            ste.setString(2, nume);
            int rows = ste.executeUpdate();
            System.out.println(rows > 0 ? "Email actualizat." : "Cititorul nu a fost gasit.");
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la actualizare email: " + e.getMessage());
        }
    }

    public void stergeCititor(String nume) {
        String sql = "DELETE FROM cititor WHERE nume = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, nume);
            int rows = ste.executeUpdate();
            System.out.println(rows > 0 ? "Cititor sters." : "Cititorul nu a fost gasit.");
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la stergere cititor: " + e.getMessage());
        }
    }

    public Cititor getCititorDupaNume(String nume) {
        String sql = "SELECT * FROM cititor WHERE nume = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setString(1, nume.trim());
            ResultSet tabel = ste.executeQuery();
            

            if (tabel.next()) {
                int id = tabel.getInt("id");
                String email = tabel.getString("email");
                String telefon = tabel.getString("nr_telefon");
                tabel.close();
                ste.close();
                return new Cititor(id, nume, email, telefon);
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la cautare cititor dupa nume: " + e.getMessage());
        }
        return null;
    }

    public String getNumeCititorDupaId(int id) {
        String sql = "SELECT nume FROM cititor WHERE id = ?";
        try {
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setInt(1, id);
            ResultSet tabel = ste.executeQuery();
            if (tabel.next()) {
                String nume = tabel.getString("nume");
                tabel.close();
                ste.close();
                return nume;
            }
            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la cautare nume cititor dupa ID: " + e.getMessage());
        }
        return null;
    }
}
