package view;

import controller.IuranController;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.Date;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import model.PembayaranIuran;

public class LaporanForm extends JFrame {
    private final IuranController controller = new IuranController();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private final JTextField txtTglAwal = new JTextField("2026-12-01", 10);
    private final JTextField txtTglAkhir = new JTextField("2026-12-31", 10);
    private final JButton btnTampilkan = new JButton("Tampilkan Laporan");
    private final JButton btnCetakPdf = new JButton("Cetak / Simpan PDF");
    private final JEditorPane editorLaporan = new JEditorPane();

    public LaporanForm() {
        setTitle("Laporan Pembayaran Iuran - Thread Keepers");
        setSize(760, 560);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        muatLaporan();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filterPanel.add(new JLabel("Tanggal Awal (YYYY-MM-DD):"));
        filterPanel.add(txtTglAwal);
        filterPanel.add(new JLabel("Tanggal Akhir (YYYY-MM-DD):"));
        filterPanel.add(txtTglAkhir);
        filterPanel.add(btnTampilkan);
        filterPanel.add(btnCetakPdf);

        editorLaporan.setContentType("text/html");
        editorLaporan.setEditable(false);

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(editorLaporan), BorderLayout.CENTER);

        btnTampilkan.addActionListener(e -> muatLaporan());
        btnCetakPdf.addActionListener(e -> cetakLaporan());
    }

    private void muatLaporan() {
        Date awal;
        Date akhir;
        try {
            awal = Date.valueOf(txtTglAwal.getText().trim());
            akhir = Date.valueOf(txtTglAkhir.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<PembayaranIuran> data = controller.laporan(awal, akhir);
            double totalNominal = 0;
            StringBuilder rows = new StringBuilder();

            int no = 1;
            for (PembayaranIuran p : data) {
                totalNominal += p.getNominal();
                rows.append("<tr>")
                    .append("<td>").append(no++).append("</td>")
                    .append("<td>").append(p.getTanggalBayar()).append("</td>")
                    .append("<td>").append(p.getNamaAnggota()).append("</td>")
                    .append("<td>").append(p.getNamaPaket()).append("</td>")
                    .append("<td>").append(p.getBulanIuran()).append(" ").append(p.getTahunIuran()).append("</td>")
                    .append("<td align='right'>").append(rupiah.format(p.getNominal())).append("</td>")
                    .append("</tr>");
            }

            String html = "<html><body style='font-family:SansSerif;padding:12px;'>"
                + "<h2 style='margin-bottom:2px;'>LAPORAN PEMBAYARAN IURAN ANGGOTA</h2>"
                + "<p style='margin-top:0;color:#444;'>Kelompok Thread Keepers | Periode: <b>" + awal + "</b> s/d <b>" + akhir + "</b></p>"
                + "<table border='1' cellpadding='6' cellspacing='0' width='100%' style='border-collapse:collapse;'>"
                + "<tr style='background-color:#f0f0f0;'>"
                + "<th>No</th><th>Tanggal Bayar</th><th>Nama Anggota</th><th>Paket</th><th>Periode Iuran</th><th>Nominal</th>"
                + "</tr>"
                + (rows.length() > 0 ? rows.toString() : "<tr><td colspan='6' align='center'>Tidak ada pembayaran pada rentang tanggal ini.</td></tr>")
                + "</table>"
                + "<br>"
                + "<p><b>Jumlah Catatan Pembayaran:</b> " + data.size() + "<br>"
                + "<b>Total Nominal Iuran Diterima:</b> " + rupiah.format(totalNominal) + "</p>"
                + "</body></html>";

            editorLaporan.setText(html);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakLaporan() {
        try {
            boolean selesai = editorLaporan.print();
            if (selesai) {
                JOptionPane.showMessageDialog(this, "Laporan berhasil dikirim ke printer / disimpan sebagai PDF.");
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage(), "Error Cetak", JOptionPane.ERROR_MESSAGE);
        }
    }
}