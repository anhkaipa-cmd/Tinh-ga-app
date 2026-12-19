package com.anhthu.tinhga;

import java.text.NumberFormat;
import java.util.Locale;

/** Three-position egg-tray weight readings, in grams. */
public final class EggWeightValue {
    public static final double MIN_GRAMS = 5000.0;
    public static final double MAX_GRAMS = 18000.0;
    private EggWeightValue() {}

    public static double parse(String raw) {
        if (raw == null) return Double.NaN;
        String text = raw.trim().replaceAll("[\\s\\u00a0]", "");
        if (text.isEmpty()) return Double.NaN;
        try {
            String normalized=text;
            // Accept grouped weights such as 11.200 / 11,200.
            if (text.matches("[0-9]{1,3}([.,][0-9]{3})+")) {
                normalized=text.replace(".", "").replace(",", "");
            } else if (text.indexOf('.')>=0 && text.indexOf(',')>=0) {
                // Whichever separator appears last is the decimal separator.
                int dot=text.lastIndexOf('.');
                int comma=text.lastIndexOf(',');
                normalized=dot>comma ? text.replace(",", "") : text.replace(".", "").replace(',', '.');
            } else {
                normalized=text.replace(',', '.');
            }
            double number=Double.parseDouble(normalized);
            return Double.isFinite(number) && number>=MIN_GRAMS && number<=MAX_GRAMS
                ? number : Double.NaN;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    /** Required fields for export; a missing production date is allowed. */
    public static String exportIssue(long incubation, long production, String machine,
            String house, String age, double top, double middle, double bottom) {
        if (incubation<=0) return "thiếu ngày ấp";
        if (production>incubation) return "ngày SX sau ngày ấp";
        if (machine.trim().isEmpty()) return "thiếu mã máy";
        if (house.trim().isEmpty()) return "thiếu mã nhà";
        try {
            int weeks=Integer.parseInt(age.trim());
            if(weeks<1 || weeks>120) return "tuần tuổi phải từ 1–120";
        } catch(NumberFormatException e) { return "thiếu hoặc sai tuần tuổi"; }
        if(!valid(top)) return "thiếu hoặc sai cân Trên";
        if(!valid(middle)) return "thiếu hoặc sai cân Giữa";
        if(!valid(bottom)) return "thiếu hoặc sai cân Dưới";
        return "";
    }

    private static boolean valid(double grams) {
        return Double.isFinite(grams) && grams>=MIN_GRAMS && grams<=MAX_GRAMS;
    }

    public static String display(double number) {
        NumberFormat formatter=NumberFormat.getNumberInstance(new Locale("vi","VN"));
        formatter.setGroupingUsed(true);
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(number);
    }
}
