package view;

import dao.AnggotaDAO;
import dao.AnggotaDAO.PaketItem;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AnggotaForm extends JFrame {
    private final AnggotaDAO anggotaDAO = new AnggotaDAO();

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNoHp = new JTextField(15);
    private final JComboBox<PaketItem> cmbPaket = new JComboBox<>();
    private final JButton btnBersihkan = new JButton("Bersihkan Form");
    private final JButton btnSimpan = new JButton("Simpan Anggota");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "Nama Anggota", "No. HP", "Paket Arisan/Iuran", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tblAnggota = new JTable(tableModel);

    public AnggotaForm() {
        setTitle("Data & Tambah Anggota - Thread Keepers");
        setSize(720, 460);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadPaket();
        muatTabelAnggota();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Tambah Anggota Baru"));

        formPanel.add(new JLabel("Nama Anggota:"));
        formPanel.add(txtNama);

        formPanel.add(new JLabel("No. HP:"));
        formPanel.add(txtNoHp);

        formPanel.add(new JLabel("Pilih Paket:"));
        formPanel.add(cmbPaket);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnPanel.add(btnBersihkan);
        btnPanel.add(btnSimpan);
        topPanel.add(btnPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(tblAnggota), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanAnggota());
        btnBersihkan.addActionListener(e -> bersihkanForm());
    }

    private void loadPaket() {
        cmbPaket.removeAllItems();
        try {
            for (PaketItem item : anggotaDAO.getDaftarPaket()) {
                cmbPaket.addItem(item);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat paket: " + ex.getMessage());
        }
    }

    private void simpanAnggota() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        PaketItem paket = (PaketItem) cmbPaket.getSelectedItem();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama anggota wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (paket == null) {
            JOptionPane.showMessageDialog(this, "Paket belum dipilih.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int jumlahSaatIni = anggotaDAO.hitungAnggotaAktifByPaket(paket.idJenis);
            if (jumlahSaatIni >= paket.maksAnggota) {
                JOptionPane.showMessageDialog(
                    this,
                    "Kuota paket " + paket.namaPaket + " sudah penuh (" + jumlahSaatIni + "/" + paket.maksAnggota + " anggota).",
                    "Kuota Penuh",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            anggotaDAO.tambahAnggota(nama, noHp, paket.idJenis);
            JOptionPane.showMessageDialog(this, "Anggota baru berhasil ditambahkan!");
            bersihkanForm();
            muatTabelAnggota();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan anggota: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtNoHp.setText("");
        if (cmbPaket.getItemCount() > 0) {
            cmbPaket.setSelectedIndex(0);
        }
        tblAnggota.clearSelection();
        txtNama.requestFocus();
    }

    private void muatTabelAnggota() {
        tableModel.setRowCount(0);
        try {
            for (Object[] row : anggotaDAO.getSemuaAnggota()) {
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar anggota: " + ex.getMessage());
        }
    }
}