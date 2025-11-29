package aplikasicekcuaca;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.json.JSONObject;

public class CekCuacaFrame extends JFrame {

    private JComboBox<String> cmbKota;
    private JButton btnCekCuaca, btnSimpanFavorit, btnSimpanCSV, btnLoadCSV;
    private JLabel lblSuhu, lblCuaca, lblGambar;
    private JTable tabelCuaca;
    private DefaultTableModel model;
    private java.util.List<String> listFavorit = new ArrayList<>();

    private static final String API_KEY = "ISI_API_KEY_ANDA_DI_SINI";

    public CekCuacaFrame() {
        setTitle("Aplikasi Cek Cuaca Sederhana");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel atas = new JPanel();
        atas.add(new JLabel("Pilih Kota: "));
        cmbKota = new JComboBox<>(new String[]{"Jakarta", "Bandung", "Surabaya", "Medan", "Makassar"});
        atas.add(cmbKota);
        
        btnCekCuaca = new JButton("Cek Cuaca");
        btnSimpanFavorit = new JButton("Tambah ke Favorit");
        atas.add(btnCekCuaca);
        atas.add(btnSimpanFavorit);
        add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new GridLayout(3,1));
        lblSuhu = new JLabel("Suhu: -", SwingConstants.CENTER);
        lblCuaca = new JLabel("Cuaca: -", SwingConstants.CENTER);
        lblGambar = new JLabel("", SwingConstants.CENTER);
        tengah.add(lblSuhu);
        tengah.add(lblCuaca);
        tengah.add(lblGambar);
        add(tengah, BorderLayout.CENTER);

        model = new DefaultTableModel(new String[]{"Kota","Suhu","Cuaca","Tanggal"},0);
        tabelCuaca = new JTable(model);
        add(new JScrollPane(tabelCuaca), BorderLayout.SOUTH);

        JPanel bawah = new JPanel();
        btnSimpanCSV = new JButton("Simpan ke CSV");
        btnLoadCSV = new JButton("Muat CSV");
        bawah.add(btnSimpanCSV);
        bawah.add(btnLoadCSV);
        add(bawah, BorderLayout.PAGE_END);

        btnCekCuaca.addActionListener(e -> cekCuaca());
        btnSimpanFavorit.addActionListener(e -> simpanFavorit());
        btnSimpanCSV.addActionListener(e -> simpanCSV());
        btnLoadCSV.addActionListener(e -> loadCSV());
    }

    private void cekCuaca() {
        try {
            String kota = cmbKota.getSelectedItem().toString();
            String url = "https://api.openweathermap.org/data/2.5/weather?q=" + kota + "&units=metric&appid=" + API_KEY;

            String output = bacaURL(url);
            JSONObject json = new JSONObject(output);

            double suhu = json.getJSONObject("main").getDouble("temp");
            String cuaca = json.getJSONArray("weather").getJSONObject(0).getString("main");

            lblSuhu.setText("Suhu: " + suhu + "°C");
            lblCuaca.setText("Cuaca: " + cuaca);

            tampilkanGambar(cuaca);

            model.addRow(new Object[]{kota, suhu + "°C", cuaca, new java.util.Date()});

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data cuaca");
        }
    }

    private void tampilkanGambar(String cuaca) {
        String filename = "";
        if (cuaca.equalsIgnoreCase("Clear")) filename = "cerah.png";
        else if (cuaca.equalsIgnoreCase("Clouds")) filename = "berawan.png";
        else if (cuaca.equalsIgnoreCase("Rain")) filename = "hujan.png";
        else filename = "default.png";

        lblGambar.setIcon(new ImageIcon(getClass().getResource("/img/" + filename)));
    }

    private String bacaURL(String url) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(new URL(url).openStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        return sb.toString();
    }

    private void simpanFavorit() {
        String kota = cmbKota.getSelectedItem().toString();
        if (!listFavorit.contains(kota)) {
            listFavorit.add(kota);
            cmbKota.addItem(kota);
            JOptionPane.showMessageDialog(this, "Ditambahkan ke favorit!");
        }
    }

    private void simpanCSV() {
        try {
            FileWriter fw = new FileWriter("data_cuaca.csv");
            for (int i = 0; i < model.getRowCount(); i++) {
                fw.write(model.getValueAt(i,0)+","+
                         model.getValueAt(i,1)+","+
                         model.getValueAt(i,2)+","+
                         model.getValueAt(i,3)+"\n");
            }
            fw.close();
            JOptionPane.showMessageDialog(this, "CSV berhasil disimpan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan CSV!");
        }
    }

    private void loadCSV() {
        try {
            model.setRowCount(0);
            BufferedReader br = new BufferedReader(new FileReader("data_cuaca.csv"));
            String line;
            while ((line = br.readLine()) != null) {
                model.addRow(line.split(","));
            }
            JOptionPane.showMessageDialog(this, "CSV berhasil dimuat!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat CSV!");
        }
    }

    public static void main(String[] args) {
        new CekCuacaFrame().setVisible(true);
    }
}
