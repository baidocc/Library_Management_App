import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ImprumutDB {
    private static ImprumutDB instance;
    private final Connection connection;

    private ImprumutDB() {
        this.connection = DatabaseConnection.getConnection();
    }

    public static ImprumutDB getInstance() {
        if (instance == null) {
            instance = new ImprumutDB();
        }
        return instance;
    }

    public void adaugaImprumut(Imprumut imprumut) {
        String sql = "INSERT INTO imprumut(carte_id, cititor_id, data_imprumut, data_limita) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement ste = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ste.setInt(1, imprumut.getCarteId());
            ste.setInt(2, imprumut.getCititorId());
            ste.setDate(3, Date.valueOf(imprumut.getDataImprumut()));
            ste.setDate(4, Date.valueOf(imprumut.getDataLimita()));
            ste.executeUpdate();

            ResultSet tabel = ste.getGeneratedKeys();
            if (tabel.next()) {
                imprumut.setId(tabel.getInt(1));
                System.out.println("Imprumut adaugat cu ID: " + imprumut.getId());
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la adaugare imprumut: " + e.getMessage());
        }
    }

    public List<Imprumut> getToateImprumuturile() {
        List<Imprumut> lista = new ArrayList<>();
        String sql = "SELECT * FROM imprumut";
        try {
            Statement ste = connection.createStatement();
            ResultSet tabel = ste.executeQuery(sql);

            while (tabel.next()) {
                int id = tabel.getInt("id");
                int carteId = tabel.getInt("carte_id");
                int cititorId = tabel.getInt("cititor_id");
                LocalDate dataImprumut = tabel.getDate("data_imprumut").toLocalDate();
                LocalDate dataLimita = tabel.getDate("data_limita").toLocalDate();

                lista.add(new Imprumut(id, carteId, cititorId, dataImprumut, dataLimita));
            }

            tabel.close();
            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la citire imprumuturi: " + e.getMessage());
        }
        return lista;
    }

    public void stergeImprumut(String numeCititor, String titluCarte) {
        try {
            Cititor cititor = CititorDB.getInstance().getCititorDupaNume(numeCititor);
            Carte carte = CarteDB.getInstance().getCarteDupaTitlu(titluCarte);

            if (cititor == null || carte == null) {
                System.out.println("Cititorul sau cartea nu exista.");
                return;
            }

            String sql = "DELETE FROM imprumut WHERE carte_id = ? AND cititor_id = ?";
            PreparedStatement ste = connection.prepareStatement(sql);
            ste.setInt(1, carte.getId());
            ste.setInt(2, cititor.getId());

            int rows = ste.executeUpdate();
            System.out.println(rows > 0 ? "Imprumut sters." : "Nu s-a gasit imprumutul.");

            ste.close();
        } catch (SQLException e) {
            System.out.println("Eroare la stergere: " + e.getMessage());
        }
    }
}
