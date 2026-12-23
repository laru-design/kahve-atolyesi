import java.awt.*;
import java.awt.geom.*;
import java.util.Random;
import javax.swing.JComponent;

public class Bardak extends JComponent {
    private Model.Tarif tarif;
    private static final Color KREMA = new Color(0xFFF1CE);
    private static final Color ISIK = new Color(255, 255, 255, 120);

    public Bardak() {
        setPreferredSize(new Dimension(340, 300));
        setOpaque(false);
    }

    public void guncelle(Model.Tarif tarif) {
        this.tarif = tarif;
        repaint();
    }

    @Override protected void paintComponent(Graphics grafik) {
        super.paintComponent(grafik);
        if (tarif == null) return;
        Graphics2D g = (Graphics2D) grafik.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double oran = Math.min(getWidth() / 340.0, getHeight() / 300.0);
        g.translate(getWidth() / 2.0, getHeight() / 2.0);
        g.scale(oran, oran);
        g.translate(-170, -150);
        cekirdek(g, 276, 246, -0.6);
        cekirdek(g, 248, 263, 0.4);
        cekirdek(g, 53, 223, 0.9);

        double boy = switch (tarif.boy()) {
            case "Küçük" -> 0.83;
            case "Büyük" -> 1.08;
            default -> 1.0;
        };
        g.translate(170 * (1 - boy), 230 * (1 - boy));
        g.scale(boy, boy);
        Color kahve = switch (tarif.tur()) {
            case "Americano" -> new Color(0x64321D);
            case "Mocha" -> new Color(0x844126);
            case "Cappuccino" -> new Color(0xBF7034);
            default -> new Color(0xD48744);
        };
        if (tarif.sut().equals("Sütsüz")) kahve = new Color(0x562710);
        for (int i = 1; i < tarif.shot(); i++) kahve = kahve.darker();
        if (tarif.buzlu()) soguk(g, kahve);
        else sicak(g, kahve);
        g.dispose();
    }

    private static void oval(Graphics2D g, Paint renk, int x, int y, int w, int h) {
        g.setPaint(renk);
        g.fillOval(x, y, w, h);
    }

    private static void cekirdek(Graphics2D grafik, int x, int y, double aci) {
        Graphics2D g = (Graphics2D) grafik.create();
        g.translate(x, y);
        g.rotate(aci);
        oval(g, new Color(60, 27, 12, 50), -11, -5, 26, 17);
        oval(g, new GradientPaint(0, -9, new Color(0xAA6741), 0, 6, new Color(0x4C241B)),
                -13, -9, 26, 17);
        g.setColor(new Color(0xD19462));
        g.draw(new CubicCurve2D.Double(-12, 1, -6, -7, 5, 6, 12, -2));
        g.dispose();
    }

    private void sicak(Graphics2D g, Color kahve) {
        for (int i = 0; i < 10; i++)
            oval(g, new Color(65, 34, 12, 6), 38 + i, 157 + i, 266 - i * 2, 103 - i * 2);
        oval(g, new Color(0xCEB594), 38, 147, 260, 100);
        oval(g, new GradientPaint(85, 157, Color.WHITE, 173, 236, new Color(0xF2DEC1)),
                38, 141, 260, 100);
        oval(g, new Color(0xDDC8A8), 60, 150, 216, 83);
        oval(g, new Color(0xFFF6E5), 61, 153, 214, 81);
        oval(g, new Color(72, 36, 10, 48), 95, 171, 155, 53);

        Color koyu = new Color(0x123D36);
        Color acik = new Color(0x478574);
        g.setStroke(new BasicStroke(17));
        g.setPaint(new GradientPaint(270, 119, acik, 281, 164, koyu));
        g.drawOval(219, 113, 64, 58);
        Path2D govde = new Path2D.Double();
        govde.moveTo(62, 109);
        govde.curveTo(65, 249, 251, 249, 254, 109);
        govde.closePath();
        g.setPaint(new LinearGradientPaint(62, 120, 240, 170,
                new float[]{0, .26f, .8f, 1}, new Color[]{koyu, acik, koyu, new Color(0x236050)}));
        g.fill(govde);
        Random r = new Random(42);
        for (int i = 0; i < 120; i++) {
            int x = 65 + r.nextInt(185), y = 141 + r.nextInt(69);
            if (govde.contains(x, y)) oval(g, new Color(255, 230, 165, 95), x, y, 2, 2);
        }
        oval(g, new Color(0xE3C59D), 62, 71, 192, 80);
        oval(g, Color.WHITE, 62, 68, 192, 80);
        oval(g, new Color(0xA58065), 68, 74, 180, 69);
        oval(g, kahve.brighter(), 70, 80, 176, 63);
        oval(g, kahve, 75, 83, 166, 58);
        if (!tarif.sut().equals("Sütsüz")) {
            for (int i = 0; i < 4; i++) {
                Graphics2D yaprak = (Graphics2D) g.create();
                yaprak.translate(158, 118 - 6 * i);
                yaprak.scale(1 - .2 * i, 1 - .2 * i);
                Path2D p = new Path2D.Double();
                p.moveTo(0, 18);
                p.curveTo(-85, -4, -46, -33, 0, -12);
                p.curveTo(46, -33, 85, -4, 0, 18);
                yaprak.setColor(KREMA);
                yaprak.fill(p);
                if (i < 3) oval(yaprak, kahve, -40, -22, 80, 32);
                yaprak.dispose();
            }
            g.setColor(KREMA);
            g.setStroke(new BasicStroke(3));
            g.drawLine(158, 102, 158, 134);
        }
        g.setColor(new Color(155, 94, 45, 85));
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int x = 133; x <= 183; x += 25)
            g.draw(new CubicCurve2D.Double(x, 64, x + 15, 47, x - 15, 46, x, x == 158 ? 17 : 29));
    }

    private void soguk(Graphics2D g, Color kahve) {
        oval(g, new Color(64, 34, 12, 40), 96, 218, 161, 34);
        Path2D cam = new Path2D.Double();
        cam.moveTo(94, 77);
        cam.lineTo(111, 224);
        cam.curveTo(113, 248, 227, 248, 229, 224);
        cam.lineTo(246, 77);
        cam.closePath();
        g.setColor(new Color(0xDACDBC));
        g.fill(cam);
        oval(g, Color.WHITE, 94, 59, 152, 36);
        Graphics2D sivi = (Graphics2D) g.create();
        sivi.clip(cam);
        Color alt = tarif.sut().equals("Sütsüz") ? kahve.darker() : KREMA;
        sivi.setPaint(new GradientPaint(170, 100, kahve.darker(), 170, 216, alt));
        sivi.fillRect(94, 90, 152, 125);
        oval(sivi, alt, 111, 201, 118, 28);
        sivi.dispose();
        oval(g, kahve, 96, 74, 148, 33);
        g.setColor(new Color(0xB95129));
        g.setStroke(new BasicStroke(11));
        g.drawLine(226, 21, 195, 95);
        for (int i = 0; i < 6; i++) {
            Graphics2D buz = (Graphics2D) g.create();
            buz.translate(129 + i % 3 * 40, 88 + i / 3 * 37);
            buz.rotate(Math.sin(i * 8 + 1) * .6);
            buz.setPaint(new GradientPaint(-18, -18, ISIK, 16, 16, new Color(255, 255, 255, 16)));
            buz.fillRoundRect(-17, -17, 34, 34, 10, 10);
            buz.setColor(ISIK);
            buz.setStroke(new BasicStroke(2));
            buz.drawRoundRect(-17, -17, 34, 34, 10, 10);
            buz.dispose();
        }
        g.setColor(ISIK);
        g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(107, 92, 122, 216);
        g.drawLine(235, 94, 221, 219);
    }
}
