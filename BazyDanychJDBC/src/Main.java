import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Main extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/biblioteka";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private JTable tabela;
    private DefaultTableModel model;

    private JTextField poleTytul;
    private JTextField poleAutor;
    private JTextField poleRok;

    public Main() {
        setTitle("Księgozbiór - Aplikacja CRUD");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        model = new DefaultTableModel(new String[]{"ID", "Tytuł", "Autor", "Rok"}, 0);
        tabela = new JTable(model);

        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel panelForm = new JPanel(new GridLayout(4, 2));
        panelForm.setBorder(BorderFactory.createTitledBorder("Dane książki"));

        panelForm.add(new JLabel("Tytuł:"));
        poleTytul = new JTextField();
        panelForm.add(poleTytul);

        panelForm.add(new JLabel("Autor:"));
        poleAutor = new JTextField();
        panelForm.add(poleAutor);

        panelForm.add(new JLabel("Rok wydania:"));
        poleRok = new JTextField();
        panelForm.add(poleRok);

        add(panelForm, BorderLayout.NORTH);

        JPanel panelBtns = new JPanel();

        JButton btnDodaj = new JButton("Dodaj");
        JButton btnUsun = new JButton("Usuń");
        JButton btnAktualizuj = new JButton("Aktualizuj");

        panelBtns.add(btnDodaj);
        panelBtns.add(btnUsun);
        panelBtns.add(btnAktualizuj);

        add(panelBtns, BorderLayout.SOUTH);

        btnDodaj.addActionListener(e -> dodajKsiazke());
        btnUsun.addActionListener(e -> usunKsiazke());
        btnAktualizuj.addActionListener(e -> aktualizujKsiazke());

        odswiezTabele();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void dodajKsiazke() {
        String tytul = poleTytul.getText();
        String autor = poleAutor.getText();
        int rok;

        try {
            rok = Integer.parseInt(poleRok.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Rok musi być liczbą!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tytul);
            ps.setString(2, autor);
            ps.setInt(3, rok);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Dodano książkę!");
            odswiezTabele();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void usunKsiazke() {
        int row = tabela.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Zaznacz książkę do usunięcia!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = "DELETE FROM ksiazki WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Usunięto książkę!");
            odswiezTabele();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void aktualizujKsiazke() {
        int row = tabela.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Zaznacz książkę do aktualizacji!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String tytul = poleTytul.getText();
        String autor = poleAutor.getText();
        int rok;

        try {
            rok = Integer.parseInt(poleRok.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Rok musi być liczbą!");
            return;
        }

        String sql = "UPDATE ksiazki SET tytul = ?, autor = ?, rok_wydania = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tytul);
            ps.setString(2, autor);
            ps.setInt(3, rok);
            ps.setInt(4, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Zaktualizowano książkę!");
            odswiezTabele();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void odswiezTabele() {
        model.setRowCount(0);

        String sql = "SELECT * FROM ksiazki";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tytul"),
                        rs.getString("autor"),
                        rs.getInt("rok_wydania")
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
