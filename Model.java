import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Model {
    private Model() {}

    public static final List<String> TURLER = List.of("Latte", "Cappuccino", "Mocha", "Americano");
    public static final List<String> BOYLAR = List.of("Orta", "Küçük", "Büyük");
    public static final List<String> SUTLER = List.of("Tam yağlı", "Laktozsuz", "Yulaf", "Sütsüz");
    public static final List<String> SURUPLAR = List.of("Yok", "Vanilya", "Karamel", "Fındık");

    private static int kontrol(int deger, int min, int max, String alan) {
        if (deger < min || deger > max)
            throw new IllegalArgumentException(alan + " " + min + " ile " + max + " arasında olmalı.");
        return deger;
    }

    public abstract static class Kahve {
        private int shot;

        protected Kahve(int shot) { setShot(shot); }
        public final int getShot() { return shot; }
        public final void setShot(int shot) { this.shot = kontrol(shot, 1, 3, "Shot"); }

        public abstract int tabanFiyat();

        public int fiyat() { return tabanFiyat() + (getShot() - 1) * 15; }

        public int fiyat(String boy, String sut, String surup) {
            int boyFarki = switch (boy) {
                case "Küçük" -> -10;
                case "Büyük" -> 15;
                default -> 0;
            };
            int sutFarki = switch (sut) {
                case "Laktozsuz" -> 5;
                case "Yulaf" -> 15;
                default -> 0;
            };
            return fiyat() + boyFarki + sutFarki + (surup.equals("Yok") ? 0 : 10);
        }
    }

    public static final class Latte extends Kahve {
        public Latte(int shot) { super(shot); }
        @Override public int tabanFiyat() { return 100; }
    }

    public static final class Cappuccino extends Kahve {
        public Cappuccino(int shot) { super(shot); }
        @Override public int tabanFiyat() { return 95; }
    }

    public static final class Mocha extends Kahve {
        public Mocha(int shot) { super(shot); }
        @Override public int tabanFiyat() { return 115; }
    }

    public static final class Americano extends Kahve {
        public Americano(int shot) { super(shot); }
        @Override public int tabanFiyat() { return 80; }
    }

    public record Tarif(String tur, String boy, String sut, String surup,
                        int shot, int seker, boolean buzlu) {
        public Tarif {
            if (!TURLER.contains(tur) || !BOYLAR.contains(boy)
                    || !SUTLER.contains(sut) || !SURUPLAR.contains(surup))
                throw new IllegalArgumentException("Geçersiz tarif seçeneği.");
            kontrol(shot, 1, 3, "Shot");
            kontrol(seker, 0, 3, "Şeker");
        }

        public int fiyat() {
            Kahve kahve = switch (tur) {
                case "Latte" -> new Latte(shot);
                case "Cappuccino" -> new Cappuccino(shot);
                case "Mocha" -> new Mocha(shot);
                case "Americano" -> new Americano(shot);
                default -> throw new IllegalArgumentException("Bilinmeyen kahve.");
            };
            return kahve.fiyat(boy, sut, surup);
        }

        public String ozet() {
            return String.join(" · ", boy, buzlu ? "Buzlu" : "Sıcak", sut,
                    surup.equals("Yok") ? "Şurupsuz" : surup, shot + " shot",
                    seker == 0 ? "Şekersiz" : seker + " şeker");
        }
    }

    public record Kayit(String ad, Tarif tarif, int adet, long zaman) {
        public Kayit {
            ad = ad.strip();
            if (ad.isEmpty() || ad.length() > 40)
                throw new IllegalArgumentException("İsim 1 ile 40 karakter arasında olmalı.");
            Objects.requireNonNull(tarif);
            kontrol(adet, 1, 10, "Adet");
        }
    }

    public static final class Depo {
        private final Path dosya;
        private List<Kayit> favoriler = List.of(), siparisler = List.of();
        private Tarif taslak = new Tarif("Latte", "Orta", "Tam yağlı", "Yok", 1, 0, false);
        private int adet = 1;

        public Depo(Path dosya) throws IOException {
            this.dosya = dosya.toAbsolutePath();
            if (Files.notExists(dosya)) return;
            try (var giris = new DataInputStream(new BufferedInputStream(Files.newInputStream(dosya)))) {
                if (!giris.readUTF().equals("KAHVE-1")) throw new IOException("Bilinmeyen dosya biçimi.");
                taslak = tarifOku(giris);
                adet = kontrol(giris.readInt(), 1, 10, "Adet");
                favoriler = listeOku(giris);
                siparisler = listeOku(giris);
                if (giris.read() != -1) throw new IOException("Dosya sonunda beklenmeyen veri.");
            } catch (EOFException | UTFDataFormatException | IllegalArgumentException hata) {
                throw new IOException("Kahve dosyası eksik veya bozuk.", hata);
            }
        }

        public List<Kayit> favoriler() { return favoriler; }
        public List<Kayit> siparisler() { return siparisler; }
        public Tarif taslak() { return taslak; }
        public int adet() { return adet; }

        public void taslakKaydet(Tarif t, int adet) throws IOException {
            kontrol(adet, 1, 10, "Adet");
            if (!taslak.equals(t) || this.adet != adet)
                kaydet(t, adet, favoriler, siparisler);
        }

        public void favoriEkle(String ad, Tarif tarif) throws IOException {
            Kayit yeni = new Kayit(ad, tarif, 1, System.currentTimeMillis());
            for (Kayit k : favoriler)
                if (k.ad().equalsIgnoreCase(yeni.ad()))
                    throw new IllegalArgumentException("Bu isimde bir favori zaten var.");
            var liste = new ArrayList<>(favoriler);
            liste.add(0, yeni);
            kaydet(taslak, adet, liste, siparisler);
        }

        public void favoriSil(int index) throws IOException {
            var liste = new ArrayList<>(favoriler);
            liste.remove(index);
            kaydet(taslak, adet, liste, siparisler);
        }

        public void siparisEkle(Tarif tarif, int adet) throws IOException {
            var liste = new ArrayList<>(siparisler);
            liste.add(0, new Kayit(tarif.tur(), tarif, adet, System.currentTimeMillis()));
            kaydet(tarif, adet, favoriler, liste);
        }

        // Yazma başarısız olursa eski dosya ve bellekteki listeler korunur.
        private void kaydet(Tarif t, int sayi, List<Kayit> favori, List<Kayit> gecmis) throws IOException {
            Files.createDirectories(dosya.getParent());
            Path gecici = Files.createTempFile(dosya.getParent(), "kahve-", ".tmp");
            try {
                try (var cikis = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(gecici)))) {
                    cikis.writeUTF("KAHVE-1");
                    tarifYaz(cikis, t);
                    cikis.writeInt(sayi);
                    listeYaz(cikis, favori);
                    listeYaz(cikis, gecmis);
                }
                Files.move(gecici, dosya, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                taslak = t;
                adet = sayi;
                favoriler = List.copyOf(favori);
                siparisler = List.copyOf(gecmis);
            } finally {
                Files.deleteIfExists(gecici);
            }
        }

        private static void tarifYaz(DataOutputStream out, Tarif t) throws IOException {
            out.writeUTF(t.tur());
            out.writeUTF(t.boy());
            out.writeUTF(t.sut());
            out.writeUTF(t.surup());
            out.writeInt(t.shot());
            out.writeInt(t.seker());
            out.writeBoolean(t.buzlu());
        }

        private static Tarif tarifOku(DataInputStream in) throws IOException {
            return new Tarif(in.readUTF(), in.readUTF(), in.readUTF(), in.readUTF(),
                    in.readInt(), in.readInt(), in.readBoolean());
        }

        private static void listeYaz(DataOutputStream out, List<Kayit> liste) throws IOException {
            out.writeInt(liste.size());
            for (Kayit k : liste) {
                out.writeUTF(k.ad());
                tarifYaz(out, k.tarif());
                out.writeInt(k.adet());
                out.writeLong(k.zaman());
            }
        }

        private static List<Kayit> listeOku(DataInputStream in) throws IOException {
            int boyut = in.readInt();
            if (boyut < 0) throw new IOException("Geçersiz kayıt sayısı.");
            var liste = new ArrayList<Kayit>();
            for (int i = 0; i < boyut; i++)
                liste.add(new Kayit(in.readUTF(), tarifOku(in), in.readInt(), in.readLong()));
            return List.copyOf(liste);
        }
    }
}
