import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.nio.file.Path;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class KahveApp extends JPanel {
    private static FileChannel kilitKanali;
    private static final Color KREM = new Color(0xFAF7F0), YESIL = new Color(0x173F35),
            NANE = new Color(0xDDE9DE), TURUNCU = new Color(0xFFAB68),
            GRI = new Color(0x51665F), BEYAZ = Color.WHITE, HATA = new Color(0xAC3224);
    private final Model.Depo depo;
    private final JLabel mesaj = yazi("", 14, GRI);

    public KahveApp(Model.Depo depo) {
        super(new BorderLayout(0, 24));
        this.depo = depo;
        setPreferredSize(new Dimension(1060, 740));
        setBackground(KREM);
        bosluk(this, 22, 36, 0, 36);
        editor();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Path dosya = Path.of(System.getProperty("user.home"), ".kahve-atolyesi", "veriler.dat");
                Files.createDirectories(dosya.getParent());
                kilitKanali = FileChannel.open(dosya.resolveSibling("uygulama.lock"),
                        StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                if (kilitKanali.tryLock() == null) {
                    kilitKanali.close();
                    JOptionPane.showMessageDialog(null, "Kahve Atölyesi zaten açık.");
                    return;
                }
                KahveApp uygulama = new KahveApp(new Model.Depo(dosya));
                JFrame pencere = new JFrame("Kahve Atölyesi");
                pencere.setContentPane(uygulama);
                pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                pencere.pack();
                Rectangle ekran = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                pencere.setMinimumSize(new Dimension(980, 660));
                pencere.setSize(pencere.getWidth(), Math.min(ekran.height, pencere.getHeight()));
                pencere.setLocationRelativeTo(null);
                pencere.setVisible(true);
            } catch (IOException | SecurityException e) {
                JOptionPane.showMessageDialog(null, "Veriler açılamadı.\n" + e.getMessage(),
                        "Kahve Atölyesi", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void bosluk(JComponent p, int ust, int sol, int alt, int sag) {
        p.setBorder(BorderFactory.createEmptyBorder(ust, sol, alt, sag));
    }

    private static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JPanel kart(Color renk) {
        JPanel p = new JPanel(new BorderLayout(0, 16)) {
            protected void paintComponent(Graphics g) {
                yuvarla(g, this, renk, 38);
            }
        };
        p.setOpaque(false);
        bosluk(p, 26, 28, 26, 28);
        return p;
    }

    private static void yuvarla(Graphics g, JComponent c, Color renk, int cap) {
        Graphics2D kalem = (Graphics2D) g.create();
        kalem.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        kalem.setColor(renk);
        kalem.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), cap, cap);
        kalem.dispose();
    }

    private static JLabel yazi(String metin, int boy, Color renk) {
        JLabel l = new JLabel(metin);
        l.putClientProperty("html.disable", true);
        l.setFont(new Font("Segoe UI", Font.BOLD, boy));
        l.setForeground(renk);
        return l;
    }

    private static JButton dugme(String ad, Color renk, Runnable islem) {
        JButton b = new JButton(ad) {
            protected void paintComponent(Graphics g) {
                Color zemin = getModel().isRollover() ? renk.darker() : renk;
                yuvarla(g, this, zemin, 22);
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(renk.equals(YESIL) ? BEYAZ : YESIL);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bosluk(b, 10, 6, 10, 6);
        b.addActionListener(e -> islem.run());
        return b;
    }

    private static JPanel satir(Component... elemanlar) {
        JPanel p = panel(new GridLayout(1, 0, 10, 0));
        for (Component eleman : elemanlar) p.add(eleman);
        return p;
    }

    private void sayfa(int aktif, JComponent icerik) {
        removeAll();
        JPanel ust = panel(new BorderLayout());
        ust.add(yazi("Kahve Atölyesi", 28, YESIL), BorderLayout.WEST);
        JPanel menu = satir(
                dugme("Kahve hazırla", aktif == 0 ? YESIL : KREM, this::editor),
                dugme("Favorilerim", aktif == 1 ? YESIL : KREM, this::favoriler),
                dugme("Siparişlerim", aktif == 2 ? YESIL : KREM, this::gecmis));
        menu.setPreferredSize(new Dimension(434, 44));
        ust.add(menu, BorderLayout.EAST);
        add(ust, BorderLayout.NORTH);
        JPanel ana = panel(new BorderLayout());
        ana.add(icerik);
        mesaj.setPreferredSize(new Dimension(0, 42));
        mesaj.setText("");
        ana.add(mesaj, BorderLayout.SOUTH);
        add(ana);
        revalidate();
        repaint();
    }

    private void bilgi(String metin, boolean hata) {
        mesaj.setForeground(hata ? HATA : YESIL);
        mesaj.setText(metin);
    }

    private void atolye(JPanel sag) {
        Model.Tarif t = depo.taslak();
        JPanel sol = kart(NANE);
        sol.setPreferredSize(new Dimension(388, 0));
        JLabel baslik = yazi((t.buzlu() ? "Buzlu " : "") + t.tur(), 36, YESIL);
        baslik.setFont(new Font("Serif", Font.BOLD, 36));
        baslik.setHorizontalAlignment(SwingConstants.CENTER);
        sol.add(baslik, BorderLayout.NORTH);
        Bardak bardak = new Bardak();
        bardak.guncelle(t);
        sol.add(bardak);
        JPanel alt = panel(new GridLayout(3, 1, 0, 4));
        alt.add(yazi(t.boy() + " boy   /   " + t.shot() + " shot   /   " + t.seker() + " şeker", 15, GRI));
        alt.add(yazi(t.sut() + (t.surup().equals("Yok") ? "" : "   /   " + t.surup() + " şurubu"), 15, GRI));
        alt.add(yazi(depo.adet() + " adet   ·   " + t.fiyat() * depo.adet() + " TL", 24, YESIL));
        for (Component c : alt.getComponents()) ((JLabel)c).setHorizontalAlignment(SwingConstants.CENTER);
        sol.add(alt, BorderLayout.SOUTH);
        JPanel ana = panel(new BorderLayout(24, 0));
        ana.add(sol, BorderLayout.WEST);
        ana.add(sag);
        sayfa(0, ana);
    }

    private JPanel grup(String ad, JPanel secimler) {
        JPanel p = panel(new BorderLayout(0, 6));
        p.add(yazi(ad, 15, YESIL), BorderLayout.NORTH);
        p.add(secimler);
        return p;
    }

    private JPanel secenek(String ad, List<String> liste, String secili, Consumer<String> degistir) {
        JPanel p = satir();
        for (String s : liste)
            p.add(dugme(s, s.equals(secili) ? YESIL : KREM, () -> degistir.accept(s)));
        return grup(ad, p);
    }

    private JPanel sayac(String ad, int n, int min, int max, IntConsumer degistir) {
        JButton azalt = dugme("−", KREM, () -> degistir.accept(n - 1));
        JButton artir = dugme("+", KREM, () -> degistir.accept(n + 1));
        azalt.setEnabled(n > min);
        artir.setEnabled(n < max);
        JLabel sayi = yazi(String.valueOf(n), 17, YESIL);
        sayi.setHorizontalAlignment(SwingConstants.CENTER);
        return grup(ad, satir(azalt, sayi, artir));
    }

    public void editor() {
        Model.Tarif t = depo.taslak();
        String tur = t.tur(), boy = t.boy(), sut = t.sut(), surup = t.surup();
        int shot = t.shot(), seker = t.seker(), adet = depo.adet();
        boolean buz = t.buzlu();
        JPanel sag = kart(BEYAZ);
        JPanel alan = panel(new GridLayout(6, 1, 0, 11));
        alan.add(secenek("Kahve", Model.TURLER, tur, v ->
                sec(new Model.Tarif(v,boy,sut,surup,shot,seker,buz), adet)));
        alan.add(secenek("Bardak boyu", List.of("Küçük","Orta","Büyük"), boy, v ->
                sec(new Model.Tarif(tur,v,sut,surup,shot,seker,buz), adet)));
        alan.add(secenek("Süt", Model.SUTLER, sut, v ->
                sec(new Model.Tarif(tur,boy,v,surup,shot,seker,buz), adet)));
        alan.add(secenek("Şurup", Model.SURUPLAR, surup, v ->
                sec(new Model.Tarif(tur,boy,sut,v,shot,seker,buz), adet)));
        alan.add(secenek("Servis", List.of("Sıcak","Buzlu"), buz ? "Buzlu" : "Sıcak", v ->
                sec(new Model.Tarif(tur,boy,sut,surup,shot,seker,v.equals("Buzlu")), adet)));
        alan.add(satir(
                sayac("Espresso shot", shot, 1, 3, v -> sec(new Model.Tarif(tur,boy,sut,surup,v,seker,buz), adet)),
                sayac("Şeker", seker, 0, 3, v -> sec(new Model.Tarif(tur,boy,sut,surup,shot,v,buz), adet)),
                sayac("Adet", adet, 1, 10, v -> sec(t, v))));
        sag.add(alan);
        JPanel eylemler = satir(dugme("Favorilere ekle", NANE, this::kaydetFormu),
                dugme("Siparişi incele", TURUNCU, this::onay));
        eylemler.setPreferredSize(new Dimension(0, 54));
        sag.add(eylemler, BorderLayout.SOUTH);
        atolye(sag);
    }

    public void sec(Model.Tarif tarif, int adet) {
        try {
            depo.taslakKaydet(tarif, adet);
            editor();
        } catch (IOException | IllegalArgumentException e) {
            bilgi("Seçim kaydedilemedi. " + e.getMessage(), true);
        }
    }

    private void form(String baslik, JPanel alan, String eylem, Runnable islem) {
        JPanel sag = kart(BEYAZ);
        sag.add(yazi(baslik, 27, YESIL), BorderLayout.NORTH);
        JPanel orta = panel(new BorderLayout());
        orta.add(alan, BorderLayout.NORTH);
        sag.add(orta);
        sag.add(satir(dugme("Geri dön", NANE, this::editor),
                dugme(eylem, TURUNCU, islem)), BorderLayout.SOUTH);
        atolye(sag);
    }

    public void kaydetFormu() {
        JTextField ad = new JTextField();
        ad.setFont(new Font("Segoe UI", Font.PLAIN, 19));
        ad.setMargin(new Insets(8, 10, 8, 10));
        ad.addActionListener(e -> favoriKaydet(ad.getText()));
        JPanel alan = panel(new GridLayout(3, 1, 0, 8));
        alan.add(yazi("Tarifine bir isim ver", 16, YESIL));
        alan.add(ad);
        alan.add(yazi("En fazla 40 karakter kullan. Adet tarife dahil edilmez.", 14, GRI));
        form("Favorilere ekle", alan, "Kaydet", () -> favoriKaydet(ad.getText()));
        ad.requestFocusInWindow();
    }

    public void favoriKaydet(String ad) {
        try {
            depo.favoriEkle(ad.strip(), depo.taslak());
            favoriler();
            bilgi("Tarif favorilere eklendi.", false);
        } catch (IOException | IllegalArgumentException e) {
            bilgi("Tarif kaydedilemedi. " + e.getMessage(), true);
        }
    }

    public void onay() {
        Model.Tarif t = depo.taslak();
        JPanel alan = panel(new GridLayout(0, 1, 0, 18));
        alan.add(yazi(t.tur() + "   /   " + t.boy() + " boy   /   " + (t.buzlu() ? "Buzlu" : "Sıcak"), 18, YESIL));
        alan.add(yazi("Süt seçimi    ·    " + t.sut(), 16, GRI));
        alan.add(yazi("Şurup    ·    " + t.surup(), 16, GRI));
        alan.add(yazi("Espresso    ·    " + t.shot() + " shot       Şeker    ·    " + t.seker(), 16, GRI));
        alan.add(yazi(t.fiyat() + " TL   ×   " + depo.adet() + " adet", 16, GRI));
        alan.add(yazi("Toplam    " + t.fiyat() * depo.adet() + " TL", 26, YESIL));
        alan.add(yazi("Sipariş bu cihazda saklanır. Ödeme alınmaz.", 14, GRI));
        form("Sipariş özeti", alan, "Siparişi onayla", this::siparisVer);
    }

    public void siparisVer() {
        try {
            depo.siparisEkle(depo.taslak(), depo.adet());
            gecmis();
            bilgi("Sipariş kaydedildi.", false);
        } catch (IOException | IllegalArgumentException e) {
            bilgi("Sipariş kaydedilemedi. " + e.getMessage(), true);
        }
    }

    public void favoriler() { liste(true, depo.favoriler()); }
    public void gecmis() { liste(false, depo.siparisler()); }

    private void sil(int index) {
        if (JOptionPane.showConfirmDialog(this, "Bu tarif favorilerden silinsin mi?",
                "Favoriyi sil", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            depo.favoriSil(index);
            favoriler();
            bilgi("Tarif favorilerden silindi.", false);
        } catch (IOException | IllegalArgumentException e) {
            bilgi("Tarif silinemedi. " + e.getMessage(), true);
        }
    }

    private void liste(boolean favori, List<Model.Kayit> kayitlar) {
        JPanel kutu = kart(BEYAZ);
        kutu.add(yazi((favori ? "Favorilerim" : "Siparişlerim") + "   ·   " + kayitlar.size(), 26, YESIL),
                BorderLayout.NORTH);
        JPanel liste = panel(new GridLayout(0, 1, 0, 12));
        if (kayitlar.isEmpty())
            liste.add(yazi(favori ? "Henüz favori tarifin yok." : "Henüz siparişin yok.", 17, GRI));
        DateTimeFormatter tarih = DateTimeFormatter.ofPattern("dd.MM.yyyy   HH:mm").withZone(ZoneId.systemDefault());
        for (int i = 0; i < kayitlar.size(); i++) {
            int index = i;
            Model.Kayit k = kayitlar.get(i);
            JPanel kart = kart(KREM);
            bosluk(kart, 16, 18, 16, 18);
            JPanel detay = panel(new GridLayout(3, 1, 0, 5));
            detay.add(yazi(favori ? k.ad() : tarih.format(Instant.ofEpochMilli(k.zaman())), 18, YESIL));
            detay.add(yazi(k.tarif().tur() + "   ·   " + k.tarif().ozet(), 14, GRI));
            detay.add(yazi(k.adet() + " adet   ·   " + k.adet() * k.tarif().fiyat() + " TL", 15, YESIL));
            kart.add(detay);
            JButton ac = dugme(favori ? "Tarifi aç" : "Tekrar hazırla", YESIL, () -> sec(k.tarif(), k.adet()));
            JPanel eylem = favori ? satir(ac, dugme("Sil", TURUNCU, () -> sil(index))) : satir(ac);
            eylem.setPreferredSize(new Dimension(favori ? 196 : 148, 44));
            JPanel alan = panel(new GridBagLayout());
            alan.add(eylem);
            kart.add(alan, BorderLayout.EAST);
            liste.add(kart);
        }
        JPanel zemin = panel(new BorderLayout());
        zemin.add(liste, BorderLayout.NORTH);
        JScrollPane kaydir = new JScrollPane(zemin, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydir.setBorder(null);
        kaydir.getViewport().setBackground(BEYAZ);
        kaydir.getVerticalScrollBar().setUnitIncrement(24);
        kutu.add(kaydir);
        sayfa(favori ? 1 : 2, kutu);
    }
}
