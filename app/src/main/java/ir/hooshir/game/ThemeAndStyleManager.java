package ir.hooshir.game;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.View;

import java.util.Locale;

public class ThemeAndStyleManager {

    private static final String PREFS = "hooshir_v3_style_prefs";
    private static final String KEY_LANG = "lang";           // "fa" or "en"
    private static final String KEY_DARK = "dark_mode";     // true = Night, false = Light
    private static final String KEY_FONT = "font_idx";      // 0..4 (5 famous fonts)
    private static final String KEY_THEME = "theme_idx";    // 0..4 (5 game themes)

    public static class GameThemePalette {
        public final String nameFa;
        public final String nameEn;
        public final int bgColor;
        public final int cardColor;
        public final int strokeColor;
        public final int accentColor;
        public final int secondaryAccent;
        public final int textPrimary;
        public final int textSecondary;

        public GameThemePalette(String nameFa, String nameEn, int bgColor, int cardColor,
                                int strokeColor, int accentColor, int secondaryAccent,
                                int textPrimary, int textSecondary) {
            this.nameFa = nameFa;
            this.nameEn = nameEn;
            this.bgColor = bgColor;
            this.cardColor = cardColor;
            this.strokeColor = strokeColor;
            this.accentColor = accentColor;
            this.secondaryAccent = secondaryAccent;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
        }
    }

    public static final String[] FONT_NAMES_FA = {
        "سنس مدرن (Sans-Serif)",
        "کلاسیک سریف (Serif)",
        "فشرده مدرن (Condensed)",
        "ماشین‌تحریر (Monospace)",
        "خوش‌خط و رسمی (Serif Bold)"
    };

    public static final String[] FONT_NAMES_EN = {
        "Modern Sans",
        "Classic Serif",
        "Condensed Pro",
        "Mono Code",
        "Editorial Serif"
    };

    // 5 distinct visual designs with full Light Mode and Night Mode adaptation
    public static GameThemePalette getPalette(int themeIdx, boolean darkMode) {
        int idx = ((themeIdx % 5) + 5) % 5;
        if (darkMode) {
            switch (idx) {
                case 0: // 1. Kashi & Turquoise (کاشی فیروزه‌ای)
                    return new GameThemePalette("کاشی فیروزه‌ای", "Turquoise Tile",
                            0xFF0F172A, 0xFF1E293B, 0xFF334155, 0xFF14B8A6, 0xFFF59E0B, 0xFFF8FAFC, 0xFF94A3B8);
                case 1: // 2. Royal Indigo (نیلی سلطنتی)
                    return new GameThemePalette("نیلی سلطنتی", "Royal Indigo",
                            0xFF11132E, 0xFF1E224A, 0xFF373E7A, 0xFF818CF8, 0xFF38BDF8, 0xFFF8FAFC, 0xFFA5B4FC);
                case 2: // 3. Emerald Forest (زمردی آرام)
                    return new GameThemePalette("زمردی آرام", "Emerald Zen",
                            0xFF0B1F1A, 0xFF13332B, 0xFF1F5246, 0xFF10B981, 0xFFFBBF24, 0xFFECFDF5, 0xFF86EFAC);
                case 3: // 4. Amber Sunset (غروب کهربایی)
                    return new GameThemePalette("غروب کهربایی", "Amber Dusk",
                            0xFF1F140E, 0xFF332117, 0xFF523525, 0xFFF59E0B, 0xFFFB7185, 0xFFFFFBEB, 0xFFFCD34D);
                default: // 5. Crimson Carbon (کربن یاقوتی)
                    return new GameThemePalette("کربن یاقوتی", "Ruby Carbon",
                            0xFF1A0F14, 0xFF2E1A23, 0xFF4D2B3A, 0xFFF43F5E, 0xFF2DD4BF, 0xFFFFF1F2, 0xFFFDA4AF);
            }
        } else {
            switch (idx) {
                case 0: // 1. Kashi & Turquoise Light
                    return new GameThemePalette("کاشی فیروزه‌ای", "Turquoise Tile",
                            0xFFF1F5F9, 0xFFFFFFFF, 0xFFCBD5E1, 0xFF0D9488, 0xFFD97706, 0xFF0F172A, 0xFF475569);
                case 1: // 2. Royal Indigo Light
                    return new GameThemePalette("نیلی سلطنتی", "Royal Indigo",
                            0xFFEEF2FF, 0xFFFFFFFF, 0xFFC7D2FE, 0xFF4F46E5, 0xFF0284C7, 0xFF1E1B4B, 0xFF4338CA);
                case 2: // 3. Emerald Forest Light
                    return new GameThemePalette("زمردی آرام", "Emerald Zen",
                            0xFFECFDF5, 0xFFFFFFFF, 0xFFA7F3D0, 0xFF059669, 0xFFD97706, 0xFF064E3B, 0xFF047857);
                case 3: // 4. Amber Sunset Light
                    return new GameThemePalette("غروب کهربایی", "Amber Dusk",
                            0xFFFFFBEB, 0xFFFFFFFF, 0xFFFDE68A, 0xFFD97706, 0xFFE11D48, 0xFF451A03, 0xFF92400E);
                default: // 5. Crimson Carbon Light
                    return new GameThemePalette("کربن یاقوتی", "Ruby Carbon",
                            0xFFFFF1F2, 0xFFFFFFFF, 0xFFFECDD3, 0xFFE11D48, 0xFF0D9488, 0xFF4C0519, 0xFF9F1239);
            }
        }
    }

    public static Typeface getTypeface(int fontIdx) {
        int idx = ((fontIdx % 5) + 5) % 5;
        switch (idx) {
            case 0:
                return Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);
            case 1:
                return Typeface.create(Typeface.SERIF, Typeface.NORMAL);
            case 2:
                return Typeface.create("sans-serif-condensed", Typeface.NORMAL);
            case 3:
                return Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL);
            default:
                return Typeface.create(Typeface.SERIF, Typeface.BOLD);
        }
    }

    public static String getLang(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_LANG, "fa");
    }

    public static void setLang(Context ctx, String lang) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANG, lang).apply();
    }

    public static boolean isDarkMode(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_DARK, true);
    }

    public static void setDarkMode(Context ctx, boolean dark) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_DARK, dark).apply();
    }

    public static int getFontIndex(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getInt(KEY_FONT, 0);
    }

    public static void cycleFontIndex(Context ctx) {
        int next = (getFontIndex(ctx) + 1) % 5;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_FONT, next).apply();
    }

    public static int getThemeIndex(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getInt(KEY_THEME, 0);
    }

    public static void cycleThemeIndex(Context ctx) {
        int next = (getThemeIndex(ctx) + 1) % 5;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_THEME, next).apply();
    }

    public static Context applyLocale(Context base) {
        String lang = getLang(base);
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.setLocale(locale);
        cfg.setLayoutDirection(locale);
        return base.createConfigurationContext(cfg);
    }

    public static int getLayoutDirection(Context ctx) {
        return "en".equals(getLang(ctx)) ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL;
    }

    public static GradientDrawable makeCardDrawable(int fillColor, int strokeColor, float radiusDp, Context ctx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setStroke(dpToPx(ctx, 1.5f), strokeColor);
        gd.setCornerRadius(dpToPx(ctx, radiusDp));
        return gd;
    }

    public static GradientDrawable makeButtonDrawable(int fillColor, float radiusDp, Context ctx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(dpToPx(ctx, radiusDp));
        return gd;
    }

    public static int dpToPx(Context ctx, float dp) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        return Math.max(1, Math.round(dp * dm.density));
    }

    public static float getResponsiveScale(Activity act) {
        DisplayMetrics dm = act.getResources().getDisplayMetrics();
        float widthDp = dm.widthPixels / dm.density;
        if (widthDp >= 720f) return 1.25f;
        if (widthDp >= 600f) return 1.15f;
        if (widthDp <= 340f) return 0.90f;
        return 1.0f;
    }

    public static int getHorizontalPaddingDp(Activity act) {
        DisplayMetrics dm = act.getResources().getDisplayMetrics();
        float widthDp = dm.widthPixels / dm.density;
        if (widthDp >= 600f) return 28;
        if (widthDp <= 340f) return 12;
        return 16;
    }
}
