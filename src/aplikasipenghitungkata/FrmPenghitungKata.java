import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FrmPenghitungKata extends JFrame {

    private JTextArea txtAreaInput;
    private JLabel lblKata, lblKarakter, lblKalimat, lblParagraf;
    private JTextField txtCari;
    private JButton btnHitung, btnCari, btnSimpan, btnReset;

    public FrmPenghitungKata() {
        setTitle("Aplikasi Penghitung Kata");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 520);
        setLocationRelativeTo(null);

        // ===== Panel Utama =====
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: judul + panel cari
        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel lblJudul = new JLabel("Aplikasi Penghitung Kata", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        top.add(lblJudul, BorderLayout.NORTH);

        JPanel panelCari = new JPanel(new BorderLayout(5,5));
        panelCari.add(new JLabel("Cari Kata: "), BorderLayout.WEST);
        txtCari = new JTextField();
        txtCari.setToolTipText("Masukkan kata yang ingin dicari, lalu klik 'Cari Kata'");
        panelCari.add(txtCari, BorderLayout.CENTER);
        top.add(panelCari, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        // Center: text area dengan scroll
        txtAreaInput = new JTextArea();
        txtAreaInput.setLineWrap(true);
        txtAreaInput.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(txtAreaInput);
        scroll.setPreferredSize(new Dimension(420, 300));
        panel.add(scroll, BorderLayout.CENTER);

        // East: hasil hitung
        JPanel panelHasil = new JPanel(new GridLayout(4, 1, 5, 5));
        panelHasil.setBorder(BorderFactory.createTitledBorder("Hasil"));
        lblKata = new JLabel("Jumlah Kata: 0");
        lblKarakter = new JLabel("Jumlah Karakter: 0");
        lblKalimat = new JLabel("Jumlah Kalimat: 0");
        lblParagraf = new JLabel("Jumlah Paragraf: 0");
        panelHasil.add(lblKata);
        panelHasil.add(lblKarakter);
        panelHasil.add(lblKalimat);
        panelHasil.add(lblParagraf);
        panel.add(panelHasil, BorderLayout.EAST);

        // South: tombol
        JPanel panelBawah = new JPanel(new GridLayout(1, 4, 10, 0));
        btnHitung = new JButton("Hitung");
        btnCari = new JButton("Cari Kata");
        btnSimpan = new JButton("Simpan ke File");
        btnReset = new JButton("Reset");
        btnHitung.setToolTipText("Klik untuk menghitung manual");
        btnCari.setToolTipText("Cari jumlah kemunculan kata");
        btnSimpan.setToolTipText("Simpan teks ke file .txt");
        btnReset.setToolTipText("Reset semua");
        panelBawah.add(btnHitung);
        panelBawah.add(btnCari);
        panelBawah.add(btnSimpan);
        panelBawah.add(btnReset);
        panel.add(panelBawah, BorderLayout.SOUTH);

        add(panel);

        // ===== Event Listener =====
        btnHitung.addActionListener(e -> hitung());
        btnCari.addActionListener(e -> cariKata());
        btnSimpan.addActionListener(e -> simpanFile());
        btnReset.addActionListener(e -> reset());

        // Real-time update saat mengetik
        txtAreaInput.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitung(); }
            public void removeUpdate(DocumentEvent e) { hitung(); }
            public void changedUpdate(DocumentEvent e) { hitung(); }
        });
    }

    private void hitung() {
        String teks = txtAreaInput.getText();

        // Jumlah karakter (termasuk spasi)
        int jumlahKarakter = teks.length();

        // Jumlah kata (menggunakan regex untuk kata non-kosong)
        String kataRegex = "\\\\b\\\\w+\\\\b";
        Pattern pKata = Pattern.compile(kataRegex);
        Matcher mKata = pKata.matcher(teks);
        int jumlahKata = 0;
        while (mKata.find()) jumlahKata++;

        // Jumlah kalimat (menggunakan pemisah . ! ? diikuti spasi atau akhir teks)
        String kalimatRegex = "[^.!?]+[.!?]";
        Pattern pKal = Pattern.compile(kalimatRegex);
        Matcher mKal = pKal.matcher(teks);
        int jumlahKalimat = 0;
        while (mKal.find()) jumlahKalimat++;
        // jika ada teks tetapi regex tidak menemukan, cek presence of non-space chars as one sentence
        if (jumlahKalimat == 0 && teks.trim().length() > 0) jumlahKalimat = 1;

        // Jumlah paragraf (pemisahan oleh baris kosong atau newline)
        String[] paragrafArr = teks.split("(?:\\\\r?\\\\n){2,}"); // split by empty line (2+ newlines)
        int jumlahParagraf = 0;
        for (String p : paragrafArr) {
            if (p.trim().length() > 0) jumlahParagraf++;
        }
        if (teks.trim().length() == 0) jumlahParagraf = 0;

        lblKata.setText("Jumlah Kata: " + jumlahKata);
        lblKarakter.setText("Jumlah Karakter: " + jumlahKarakter);
        lblKalimat.setText("Jumlah Kalimat: " + jumlahKalimat);
        lblParagraf.setText("Jumlah Paragraf: " + jumlahParagraf);
    }

    private void cariKata() {
        String teks = txtAreaInput.getText().toLowerCase();
        String cari = txtCari.getText().toLowerCase().trim();

        if (cari.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan kata yang ingin dicari!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // gunakan regex dengan word boundaries agar hanya cocok kata utuh
        String regex = "\\\\b" + Pattern.quote(cari) + "\\\\b";
        Pattern p = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(teks);

        int jumlah = 0;
        while (m.find()) jumlah++;

        JOptionPane.showMessageDialog(this,
                "Kata \"" + cari + "\" ditemukan sebanyak " + jumlah + " kali.", "Hasil Pencarian", JOptionPane.INFORMATION_MESSAGE);
    }

    private void simpanFile() {
        try {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                // tambahkan ekstensi .txt jika pengguna tidak menambahkannya
                if (!file.getName().toLowerCase().endsWith(".txt")) {
                    file = new File(file.getAbsolutePath() + ".txt");
                }
                FileWriter fw = new FileWriter(file);
                fw.write(txtAreaInput.getText());
                fw.close();
                JOptionPane.showMessageDialog(this, "Teks berhasil disimpan ke: " + file.getAbsolutePath(), "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reset() {
        txtAreaInput.setText("");
        txtCari.setText("");
        lblKata.setText("Jumlah Kata: 0");
        lblKarakter.setText("Jumlah Karakter: 0");
        lblKalimat.setText("Jumlah Kalimat: 0");
        lblParagraf.setText("Jumlah Paragraf: 0");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmPenghitungKata().setVisible(true));
    }
}
