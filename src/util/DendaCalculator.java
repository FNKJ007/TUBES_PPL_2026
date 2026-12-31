package util;

import java.util.Date;
import java.util.Locale;

/** Satu-satunya sumber aturan denda keterlambatan. */
public final class DendaCalculator {

    public static final double DENDA_PER_HARI = 20000;

    private static final long MILLIS_PER_HARI = 24L * 60 * 60 * 1000;

    private DendaCalculator() {
    }

    public static boolean isTerlambat(Date batasKembali, Date tanggalCek) {
        return batasKembali != null && tanggalCek.after(batasKembali);
    }

    public static long hitungHariTerlambat(Date batasKembali, Date tanggalCek) {
        if (!isTerlambat(batasKembali, tanggalCek))
            return 0;
        return (tanggalCek.getTime() - batasKembali.getTime()) / MILLIS_PER_HARI;
    }

    public static double hitungDenda(long hariTerlambat) {
        return hariTerlambat * DENDA_PER_HARI;
    }

    /** Tarif untuk ditampilkan di UI, contoh: "Rp 20.000". */
    public static String formatTarif() {
        return "Rp " + String.format(new Locale("id", "ID"), "%,.0f", DENDA_PER_HARI);
    }
}
