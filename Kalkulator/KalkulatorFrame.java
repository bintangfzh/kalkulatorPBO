package kalkulator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.MathContext;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class KalkulatorFrame extends JFrame {

    private final KalkulatorSaintifik kalkulator = new KalkulatorSaintifik();
    private double angkaPertama;
    private String operator;
    private boolean mulaiBaru = true;
    private boolean menungguAngka = false;

    private JLabel info;
    private JTextField layar;

    // Palet warna serba Biru Lembut (tanpa putih)
    private static final Color WARNA_BG_UTAMA    = Color.decode("#1E3A5F"); // Biru navy lembut (latar belakang)
    private static final Color WARNA_LAYAR       = Color.decode("#D6E6F2"); // Biru es lembut (latar layar)
    private static final Color WARNA_FUNGSI      = Color.decode("#9BBBD4"); // Biru pastel agak tegas (tombol saintifik)
    private static final Color WARNA_ANGKA       = Color.decode("#BFD7EA"); // Biru muda lembut (tombol angka)
    private static final Color WARNA_HAPUS       = Color.decode("#5B84B1"); // Biru denim lembut (⌫ dan C)
    private static final Color WARNA_OPERATOR    = Color.decode("#355C7D"); // Biru slate gelap (×, ÷, +, −, %, =)
    private static final Color WARNA_TEKS_TERANG = Color.decode("#E1EEF8"); // Biru sangat muda (pengganti teks putih)

    // Susunan label tombol (8 baris x 5 kolom)
    private static final String[][] LABEL_TOMBOL = {
        {"DEG",  "MC",  "MR",   "M+", "M−"},
        {"sin",  "cos", "tan",  "log", "ln"},
        {"asin", "acos","atan", "√",   "x²"},
        {"xʸ",   "1/x", "n!",   "π",   "e"},
        {"7",    "8",   "9",    "⌫",  "C"},
        {"4",    "5",   "6",    "×",   "÷"},
        {"1",    "2",   "3",    "+",   "−"},
        {"0",    ".",   "±",    "%",   "="}
    };

    public KalkulatorFrame() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Kalkulator Saintifik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panelUtama = new JPanel(new BorderLayout(0, 10));
        panelUtama.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelUtama.setBackground(WARNA_BG_UTAMA);

        // Panel atas (info & layar)
        JPanel panelLayar = new JPanel(new BorderLayout(0, 5));
        panelLayar.setBackground(WARNA_BG_UTAMA);

        info = new JLabel(" ", SwingConstants.RIGHT);
        info.setFont(new Font("SansSerif", Font.PLAIN, 14));
        info.setForeground(WARNA_TEKS_TERANG);
        info.setPreferredSize(new Dimension(404, 20));

        layar = new JTextField("0");
        layar.setEditable(false);
        layar.setHorizontalAlignment(JTextField.RIGHT);
        layar.setFont(new Font("Monospaced", Font.BOLD, 30));
        layar.setBackground(WARNA_LAYAR);
        layar.setForeground(WARNA_BG_UTAMA);
        layar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(WARNA_HAPUS, 1),
            BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));
        layar.setPreferredSize(new Dimension(404, 60));

        panelLayar.add(info, BorderLayout.NORTH);
        panelLayar.add(layar, BorderLayout.CENTER);

        // Panel tombol (8 baris x 5 kolom, jarak 6px)
        JPanel panelTombol = new JPanel(new GridLayout(8, 5, 6, 6));
        panelTombol.setBackground(WARNA_BG_UTAMA);
        for (int baris = 0; baris < LABEL_TOMBOL.length; baris++) {
            for (int kolom = 0; kolom < LABEL_TOMBOL[baris].length; kolom++) {
                String teks = LABEL_TOMBOL[baris][kolom];
                JButton tombol = buatTombol(teks, tentukanWarna(teks, baris));
                panelTombol.add(tombol);
            }
        }

        panelUtama.add(panelLayar, BorderLayout.NORTH);
        panelUtama.add(panelTombol, BorderLayout.CENTER);

        setContentPane(panelUtama);
        pack();
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton tombol = new JButton(teks);
        tombol.setBackground(warna);
        tombol.setOpaque(true);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 15));
        tombol.setFocusable(false);
        tombol.setPreferredSize(new Dimension(76, 44));
        tombol.setBorder(BorderFactory.createLineBorder(WARNA_BG_UTAMA, 1));

        // Tidak pakai putih: teks biru sangat muda untuk tombol gelap, navy lembut untuk tombol terang
        if (warna.equals(WARNA_OPERATOR) || warna.equals(WARNA_HAPUS)) {
            tombol.setForeground(WARNA_TEKS_TERANG);
        } else {
            tombol.setForeground(WARNA_BG_UTAMA);
        }

        tombol.addActionListener(e -> tekan(tombol));
        return tombol;
    }

    private Color tentukanWarna(String teks, int baris) {
        if (baris < 4) return WARNA_FUNGSI;
        if (teks.equals("⌫") || teks.equals("C")) return WARNA_HAPUS;
        if (teks.matches("[×÷+−%=]")) return WARNA_OPERATOR;
        return WARNA_ANGKA;
    }

    private void tekan(JButton tombol) {
        String t = tombol.getText();
        info.setText(operator == null ? " " : format(angkaPertama) + " " + operator);
        try {
            if (t.matches("[0-9]")) {
                ketik(t);
                return;
            }
            double x = Double.parseDouble(layar.getText());
            switch (t) {
                case ".":
                    if (mulaiBaru) ketik("0.");
                    else if (!layar.getText().contains(".")) ketik(".");
                    break;
                case "+": case "−": case "×": case "÷": case "xʸ":
                    if (operator != null && !menungguAngka) {
                        x = kalkulator.hitung(angkaPertama, x, operator);
                        tampil(x);
                    }
                    angkaPertama = x;
                    operator = t;
                    mulaiBaru = true;
                    menungguAngka = true;
                    info.setText(format(x) + " " + t);
                    break;
                case "=":
                    if (operator != null) {
                        tampil(kalkulator.hitung(angkaPertama, x, operator));
                        operator = null;
                        info.setText(" ");
                    }
                    break;
                case "C":
                    reset();
                    break;
                case "⌫":
                    if (!mulaiBaru) {
                        String s = layar.getText();
                        s = s.substring(0, s.length() - 1);
                        layar.setText(s.isEmpty() || s.equals("-") ? "0" : s);
                    }
                    break;
                case "±":
                    String s = layar.getText();
                    layar.setText(s.startsWith("-") ? s.substring(1) : "-" + s);
                    menungguAngka = false;
                    break;
                case "DEG": case "RAD":
                    kalkulator.gantiMode();
                    tombol.setText(kalkulator.isModeDerajat() ? "DEG" : "RAD");
                    break;
                case "MC": kalkulator.hapusMemori(); break;
                case "MR": tampil(kalkulator.getMemori()); break;
                case "M+": kalkulator.tambahMemori(x); mulaiBaru = true; break;
                case "M−": kalkulator.tambahMemori(-x); mulaiBaru = true; break;
                case "π":  tampil(Math.PI); break;
                case "e":  tampil(Math.E); break;
                default:   tampil(kalkulator.fungsi(t, x));
            }
        } catch (ArithmeticException ex) {
            reset();
            info.setText(ex.getMessage());
        }
    }

    private void ketik(String d) {
        String s = layar.getText();
        if (mulaiBaru || s.equals("0")) layar.setText(d);
        else if (s.equals("-0") && !d.equals(".")) layar.setText("-" + d);
        else layar.setText(s + d);
        mulaiBaru = false;
        menungguAngka = false;
    }

    private void tampil(double nilai) {
        layar.setText(format(nilai));
        mulaiBaru = true;
        menungguAngka = false;
    }

    private String format(double nilai) {
        if (Double.isNaN(nilai) || Double.isInfinite(nilai)) {
            throw new ArithmeticException("Hasil tidak valid / terlalu besar");
        }
        BigDecimal b = new BigDecimal(nilai).round(new MathContext(12)).stripTrailingZeros();
        if (b.signum() == 0) return "0";
        double abs = Math.abs(nilai);
        return abs >= 1e12 || abs < 1e-9 ? b.toString() : b.toPlainString();
    }

    private void reset() {
        layar.setText("0");
        info.setText(" ");
        operator = null;
        mulaiBaru = true;
        menungguAngka = false;
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new KalkulatorFrame().setVisible(true);
        });
    }
}
