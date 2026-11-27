package ir.hooshir.game;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

public class MainActivity extends AppCompatActivity {

    // game_key, title_fa, title_en, skill_key, desc_fa, desc_en
    private static final String[][] GAMES = {
        {"n_back_farsi", "حافظه کاری N-Back", "Working Memory N-Back", "working_memory",
         "تشخیص تطابق با ۱ یا ۲ مرحله قبل", "Match current item 1 or 2 steps back"},
        {"kashi_hafezeh", "کاشی‌های حافظه پیشرفته", "Memory Tiles Pro", "visual_memory",
         "به خاطر سپردن توالی نورانی تا ۸ گام", "Memorize glowing tile sequences up to 8 steps"},
        {"stroop_farsi", "شکارچی زوج و فرد", "Parity Hunter", "selective_attention",
         "تشخیص سریع عدد مطابق قانون زوج یا فرد", "Pick matching even/odd number quickly"},
        {"ghanoon_saz", "قانون‌ساز رنگ و واژه", "Rule Switcher", "cognitive_flexibility",
         "تغییر قانون تشخیص بین رنگ و معنی", "Switch rules between ink color and word meaning"},
        {"hesab_zehn", "حساب ذهنی پیشرفته", "Mental Math Pro", "problem_solving",
         "جمع، تفریق و ضرب سریع تطبیقی", "Adaptive fast addition, subtraction & multiplication"},
        {"olgoo_shomar", "الگوشمار منطقی", "Pattern Sequence", "problem_solving",
         "کشف دنباله‌های حسابی و هندسی", "Solve arithmetic and geometric sequences"},
        {"ham_khanevadeh", "هم‌خانواده واژگان", "Word Family", "language_skill",
         "تشخیص واژه ناهماهنگ از خانواده کلمات", "Spot the word outside the word family"},
        {"nahamahang", "ناهماهنگ‌یاب مفهومی", "Odd One Out", "language_skill",
         "یافتن گزینه نامرتبط در دسته‌بندی‌ها", "Find the item that breaks the category"},
        {"vazn_ghafiyeh", "قافیه‌سنج آوایی", "Rhyme Finder", "language_skill",
         "تشخیص هم‌قافیه و تقویت حافظه آوایی", "Identify rhyming words for audio memory"},
        {"sorat_gozini", "گزینش سریع دیداری", "Fast Selection", "selective_attention",
         "انتخاب سریع بزرگ‌ترین عدد زیر فشار زمان", "Tap the largest number quickly under focus"}
    };

    private OfflineStorage storage;
    private ScrollView rootScroll;
    private LinearLayout mainContent, cardCustomization, cardUserPanel, cardChart, cardModes, cardSkills, gamesContainer;
    private TextView tvAppTitle, tvStatsSummary, tvStyleHeader, tvUserPanelTitle, tvUserPanelMetrics,
            tvSmartCoachTip, tvChartTitle, tvSkillsTitle, tvSkillBreakdown, tvGamesHeader;
    private Button btnToggleLang, btnToggleDayNight, btnCycleFont, btnCycleTheme,
            btnDailyGoalPlus, btnWeakestFocus, btnDailyMix, btnBackup, btnRestore;
    private Switch switchZenMode, switchSoundHaptic;
    private WeeklyChartView weeklyChartView;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(ThemeAndStyleManager.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        storage = new OfflineStorage(this);

        rootScroll = findViewById(R.id.rootScroll);
        mainContent = findViewById(R.id.mainContent);
        cardCustomization = findViewById(R.id.cardCustomization);
        cardUserPanel = findViewById(R.id.cardUserPanel);
        cardChart = findViewById(R.id.cardChart);
        cardModes = findViewById(R.id.cardModes);
        cardSkills = findViewById(R.id.cardSkills);
        gamesContainer = findViewById(R.id.gamesContainer);

        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvStatsSummary = findViewById(R.id.tvStatsSummary);
        tvStyleHeader = findViewById(R.id.tvStyleHeader);
        tvUserPanelTitle = findViewById(R.id.tvUserPanelTitle);
        tvUserPanelMetrics = findViewById(R.id.tvUserPanelMetrics);
        tvSmartCoachTip = findViewById(R.id.tvSmartCoachTip);
        tvChartTitle = findViewById(R.id.tvChartTitle);
        tvSkillsTitle = findViewById(R.id.tvSkillsTitle);
        tvSkillBreakdown = findViewById(R.id.tvSkillBreakdown);
        tvGamesHeader = findViewById(R.id.tvGamesHeader);

        btnToggleLang = findViewById(R.id.btnToggleLang);
        btnToggleDayNight = findViewById(R.id.btnToggleDayNight);
        btnCycleFont = findViewById(R.id.btnCycleFont);
        btnCycleTheme = findViewById(R.id.btnCycleTheme);
        btnDailyGoalPlus = findViewById(R.id.btnDailyGoalPlus);
        btnWeakestFocus = findViewById(R.id.btnWeakestFocus);
        btnDailyMix = findViewById(R.id.btnDailyMix);
        btnBackup = findViewById(R.id.btnBackup);
        btnRestore = findViewById(R.id.btnRestore);

        switchZenMode = findViewById(R.id.switchZenMode);
        switchSoundHaptic = findViewById(R.id.switchSoundHaptic);
        weeklyChartView = findViewById(R.id.weeklyChartView);

        btnToggleLang.setOnClickListener(v -> {
            String nextLang = "en".equals(ThemeAndStyleManager.getLang(this)) ? "fa" : "en";
            ThemeAndStyleManager.setLang(this, nextLang);
            recreate();
        });

        btnToggleDayNight.setOnClickListener(v -> {
            boolean nextDark = !ThemeAndStyleManager.isDarkMode(this);
            ThemeAndStyleManager.setDarkMode(this, nextDark);
            refreshDashboard();
        });

        btnCycleFont.setOnClickListener(v -> {
            ThemeAndStyleManager.cycleFontIndex(this);
            refreshDashboard();
        });

        btnCycleTheme.setOnClickListener(v -> {
            ThemeAndStyleManager.cycleThemeIndex(this);
            refreshDashboard();
        });

        btnDailyGoalPlus.setOnClickListener(v -> {
            boolean en = "en".equals(ThemeAndStyleManager.getLang(this));
            int updatedGoal = storage.incrementDailyGoal();
            refreshDashboard();
            Toast.makeText(this,
                    en ? ("Daily goal set to " + updatedGoal) : ("هدف روزانه به " + updatedGoal + " جلسه تنظیم شد"),
                    Toast.LENGTH_SHORT).show();
        });

        btnWeakestFocus.setOnClickListener(v -> {
            String lang = ThemeAndStyleManager.getLang(this);
            String weakestSkill = storage.getWeakestSkillKey();
            String[] targetGame = findGameBySkill(weakestSkill);
            launchGame(targetGame[0], "en".equals(lang) ? targetGame[2] : targetGame[1], targetGame[3], false);
        });

        btnDailyMix.setOnClickListener(v -> {
            String lang = ThemeAndStyleManager.getLang(this);
            launchGame(GAMES[0][0], "en".equals(lang) ? GAMES[0][2] : GAMES[0][1], GAMES[0][3], true);
        });

        btnBackup.setOnClickListener(v -> {
            boolean en = "en".equals(ThemeAndStyleManager.getLang(this));
            try {
                String path = storage.exportBackupJson(this);
                Toast.makeText(this, (en ? "Backup saved:
" : "بکاپ آفلاین ذخیره شد:
") + path, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, en ? "Backup error" : "خطا در بکاپ‌گیری", Toast.LENGTH_SHORT).show();
            }
        });

        btnRestore.setOnClickListener(v -> {
            boolean en = "en".equals(ThemeAndStyleManager.getLang(this));
            try {
                boolean ok = storage.restoreBackupJson(this);
                if (ok) {
                    refreshDashboard();
                    Toast.makeText(this, en ? "Backup restored" : "اطلاعات با موفقیت بازیابی شد", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, en ? "No backup file found" : "فایل بکاپ یافت نشد", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, en ? "Restore error" : "خطا در بازیابی بکاپ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private String[] findGameBySkill(String skillKey) {
        for (String[] g : GAMES) {
            if (g[3].equals(skillKey)) return g;
        }
        return GAMES[0];
    }

    private String computeRankTitle(int brainIndex, boolean en) {
        if (en) {
            if (brainIndex >= 145) return "Brain Grandmaster";
            if (brainIndex >= 125) return "Advanced Explorer";
            if (brainIndex >= 110) return "Steady Trainer";
            return "Motivated Starter";
        } else {
            if (brainIndex >= 145) return "استاد ذهن برین";
            if (brainIndex >= 125) return "کاوشگر پیشرفته";
            if (brainIndex >= 110) return "تمرین‌گر منظم";
            return "تازه‌کار باانگیزه";
        }
    }

    private void refreshDashboard() {
        String lang = ThemeAndStyleManager.getLang(this);
        boolean en = "en".equals(lang);
        boolean darkMode = ThemeAndStyleManager.isDarkMode(this);
        int fontIdx = ThemeAndStyleManager.getFontIndex(this);
        int themeIdx = ThemeAndStyleManager.getThemeIndex(this);

        ThemeAndStyleManager.GameThemePalette palette = ThemeAndStyleManager.getPalette(themeIdx, darkMode);
        Typeface tf = ThemeAndStyleManager.getTypeface(fontIdx);
        float scale = ThemeAndStyleManager.getResponsiveScale(this);
        int padPx = ThemeAndStyleManager.dpToPx(this, ThemeAndStyleManager.getHorizontalPaddingDp(this));

        rootScroll.setLayoutDirection(ThemeAndStyleManager.getLayoutDirection(this));
        rootScroll.setBackgroundColor(palette.bgColor);
        mainContent.setPadding(padPx, padPx, padPx, padPx);

        LinearLayout[] cards = {cardCustomization, cardUserPanel, cardChart, cardModes, cardSkills};
        for (LinearLayout c : cards) {
            c.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 16f, this));
        }

        // Apply typography & palette to main views
        TextView[] primaryTexts = {tvAppTitle, tvStyleHeader, tvUserPanelTitle, tvChartTitle, tvSkillsTitle, tvGamesHeader};
        for (TextView tv : primaryTexts) {
            tv.setTextColor(palette.textPrimary);
            tv.setTypeface(tf);
        }

        TextView[] secondaryTexts = {tvUserPanelMetrics, tvSkillBreakdown};
        for (TextView tv : secondaryTexts) {
            tv.setTextColor(palette.textSecondary);
            tv.setTypeface(tf);
            tv.setTextSize(13f * scale);
        }

        tvStatsSummary.setTextColor(palette.secondaryAccent);
        tvStatsSummary.setTypeface(tf);
        tvStatsSummary.setTextSize(13f * scale);

        tvSmartCoachTip.setTextColor(palette.accentColor);
        tvSmartCoachTip.setTypeface(tf);
        tvSmartCoachTip.setTextSize(13f * scale);

        tvAppTitle.setTextSize(22f * scale);
        tvStyleHeader.setTextSize(15f * scale);
        tvUserPanelTitle.setTextSize(15f * scale);
        tvChartTitle.setTextSize(15f * scale);
        tvSkillsTitle.setTextSize(15f * scale);
        tvGamesHeader.setTextSize(17f * scale);

        switchZenMode.setTextColor(palette.textPrimary);
        switchZenMode.setTypeface(tf);
        switchZenMode.setTextSize(14f * scale);

        switchSoundHaptic.setTextColor(palette.textPrimary);
        switchSoundHaptic.setTypeface(tf);
        switchSoundHaptic.setTextSize(14f * scale);

        // Style customization buttons
        btnToggleLang.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnToggleLang.setTextColor(palette.textPrimary);
        btnToggleLang.setTypeface(tf);
        btnToggleLang.setTextSize(12f * scale);
        btnToggleLang.setText(en ? "Lang: EN -> FA" : "زبان: فارسی -> EN");

        btnToggleDayNight.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnToggleDayNight.setTextColor(palette.textPrimary);
        btnToggleDayNight.setTypeface(tf);
        btnToggleDayNight.setTextSize(12f * scale);
        btnToggleDayNight.setText(darkMode ? (en ? "Mode: Night" : "حالت: شب") : (en ? "Mode: Light" : "حالت: روز"));

        String fontLabel = en ? ThemeAndStyleManager.FONT_NAMES_EN[fontIdx] : ThemeAndStyleManager.FONT_NAMES_FA[fontIdx];
        btnCycleFont.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnCycleFont.setTextColor(palette.textPrimary);
        btnCycleFont.setTypeface(tf);
        btnCycleFont.setTextSize(11.5f * scale);
        btnCycleFont.setText((en ? "Font: " : "فونت: ") + fontLabel);

        String themeLabel = en ? palette.nameEn : palette.nameFa;
        btnCycleTheme.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnCycleTheme.setTextColor(palette.secondaryAccent);
        btnCycleTheme.setTypeface(tf);
        btnCycleTheme.setTextSize(11.5f * scale);
        btnCycleTheme.setText((en ? "Theme: " : "تم: ") + themeLabel);

        // Panel & action buttons
        btnDailyGoalPlus.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnDailyGoalPlus.setTextColor(palette.textPrimary);
        btnDailyGoalPlus.setTypeface(tf);
        btnDailyGoalPlus.setTextSize(12f * scale);
        btnDailyGoalPlus.setText(en ? "+1 Daily Goal" : "+۱ هدف روزانه");

        btnWeakestFocus.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.secondaryAccent, 12f, this));
        btnWeakestFocus.setTextColor(darkMode ? 0xFF0F172A : 0xFFFFFFFF);
        btnWeakestFocus.setTypeface(tf);
        btnWeakestFocus.setTextSize(12f * scale);
        btnWeakestFocus.setText(en ? "Train Weakest Skill" : "تمرین مهارت ضعیف‌تر");

        btnDailyMix.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.accentColor, 14f, this));
        btnDailyMix.setTextColor(darkMode ? 0xFF0F172A : 0xFFFFFFFF);
        btnDailyMix.setTypeface(tf);
        btnDailyMix.setTextSize(14f * scale);
        btnDailyMix.setText(en ? "Daily Mix" : "تمرین روزانه ترکیبی");

        btnBackup.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnBackup.setTextColor(palette.textPrimary);
        btnBackup.setTypeface(tf);
        btnBackup.setTextSize(12f * scale);
        btnBackup.setText(en ? "Backup" : "بکاپ");

        btnRestore.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnRestore.setTextColor(palette.textPrimary);
        btnRestore.setTypeface(tf);
        btnRestore.setTextSize(12f * scale);
        btnRestore.setText(en ? "Restore" : "بازیابی");

        // Headers & switches
        tvAppTitle.setText(en ? "HooshIR 3 — Offline Brain Lab" : "هوش‌ایر ۳ — باشگاه مغز آفلاین");
        tvStyleHeader.setText(en ? "Language, Day/Night, 5 Fonts & 5 Themes" : "زبان، روز/شب، ۵ فونت مطرح و ۵ تم");
        tvUserPanelTitle.setText(en ? "Smart User Panel & Analytics" : "پنل هوشمند کاربر و تحلیل شناختی");
        tvChartTitle.setText(en ? "7-Day Progress & Trend" : "نمودار پیشرفت ۷ روز گذشته");
        tvSkillsTitle.setText(en ? "Cognitive Skill Profile" : "پروفایل مهارت‌های شناختی");
        tvGamesHeader.setText(en ? "10 Focus & Memory Games (Up to Stage 20)" : "۱۰ بازی تمرکز و حافظه (تا مرحله ۲۰)");

        switchZenMode.setText(en ? "Zen Mode (No Timer)" : "حالت آرام (بدون تایمر استرس‌زا)");
        switchSoundHaptic.setText(en ? "Offline Sound & Haptics" : "بازخورد لمسی و صوتی آفلاین");

        // Metrics
        int streak = storage.getStreakDays();
        int totalScore = storage.getTotalScore();
        int brainIndex = 100 + (totalScore / 45);
        int todayDone = storage.getTodaySessionsCount();
        int dailyGoal = storage.getDailyGoal();
        int totalSessions = storage.getTotalSessionsCount();
        double avgAcc = storage.getAverageAccuracyPercent();
        String weakestKey = storage.getWeakestSkillKey();
        String weakestLocalized = OfflineStorage.localizeSkillName(weakestKey, lang);
        String rankTitle = computeRankTitle(brainIndex, en);

        tvStatsSummary.setText(en
                ? ("Streak: " + streak + "d | Score: " + totalScore + " | Index: " + brainIndex)
                : ("زنجیره: " + streak + " روز | امتیاز کل: " + totalScore + " | شاخص: " + brainIndex));

        String panelText = en
                ? ("1. Rank: " + rankTitle + "
" +
                   "2. Today Goal: " + todayDone + " / " + dailyGoal + " sessions
" +
                   "3. Average Accuracy: " + String.format(java.util.Locale.US, "%.1f%%", avgAcc) + "
" +
                   "4. Total Sessions: " + totalSessions + "
" +
                   "5. Focus Area: " + weakestLocalized)
                : ("۱. سطح و رتبه کاربر: " + rankTitle + "
" +
                   "۲. هدف امروز: " + todayDone + " از " + dailyGoal + " جلسه
" +
                   "۳. میانگین دقت پاسخ‌ها: " + String.format(java.util.Locale.US, "%.1f%%", avgAcc) + "
" +
                   "۴. کل جلسات ثبت‌شده: " + totalSessions + " جلسه
" +
                   "۵. مهارت نیازمند توجه بیشتر: " + weakestLocalized);
        tvUserPanelMetrics.setText(panelText);

        tvSmartCoachTip.setText(en
                ? ("Offline Coach: Focus on «" + weakestLocalized + "» today.")
                : ("پیشنهاد مربی آفلاین: امروز روی «" + weakestLocalized + "» تمرکز کنید."));

        // Weekly chart
        String[] dayLabels = new String[7];
        int[] weeklyScores = storage.getLast7DaysScores(dayLabels, lang);
        weeklyChartView.applyStyle(palette, tf, scale);
        weeklyChartView.setWeeklyData(weeklyScores, dayLabels);

        // Skill breakdown
        Map<String, Integer> skills = storage.getSkillScoresByKey();
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : skills.entrySet()) {
            String sName = OfflineStorage.localizeSkillName(entry.getKey(), lang);
            sb.append("• ").append(sName).append(": ").append(entry.getValue())
              .append(en ? " pts
" : " امتیاز
");
        }
        tvSkillBreakdown.setText(sb.toString().trim());

        // Games list
        gamesContainer.removeAllViews();
        for (String[] g : GAMES) {
            final String key = g[0];
            final String title = en ? g[2] : g[1];
            final String sKey = g[3];
            final String desc = en ? g[5] : g[4];
            final String skillLabel = OfflineStorage.localizeSkillName(sKey, lang);

            int level = storage.getCurrentLevel(key);
            int best = storage.getBestScore(key);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 16f, this));
            int cPad = ThemeAndStyleManager.dpToPx(this, 14f);
            card.setPadding(cPad, cPad, cPad, cPad);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, ThemeAndStyleManager.dpToPx(this, 10f));
            card.setLayoutParams(lp);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(en
                    ? (title + "  (Stage " + level + "/" + OfflineStorage.MAX_LEVEL + " | Best: " + best + ")")
                    : (title + "  (مرحله " + level + "/" + OfflineStorage.MAX_LEVEL + " | رکورد: " + best + ")"));
            tvTitle.setTextColor(palette.textPrimary);
            tvTitle.setTypeface(tf);
            tvTitle.setTextSize(16f * scale);

            TextView tvDesc = new TextView(this);
            tvDesc.setText(desc + " — " + skillLabel);
            tvDesc.setTextColor(palette.textSecondary);
            tvDesc.setTypeface(tf);
            tvDesc.setTextSize(12.5f * scale);
            tvDesc.setPadding(0, ThemeAndStyleManager.dpToPx(this, 4f), 0, ThemeAndStyleManager.dpToPx(this, 10f));

            Button btnPlay = new Button(this);
            btnPlay.setText(en ? "Start Training" : "شروع تمرین");
            btnPlay.setTextColor(darkMode ? 0xFF0F172A : 0xFFFFFFFF);
            btnPlay.setTypeface(tf);
            btnPlay.setTextSize(14f * scale);
            btnPlay.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.accentColor, 12f, this));
            btnPlay.setOnClickListener(v -> launchGame(key, title, sKey, false));

            card.addView(tvTitle);
            card.addView(tvDesc);
            card.addView(btnPlay);
            gamesContainer.addView(card);
        }
    }

    private void launchGame(String key, String title, String sKey, boolean dailyMix) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("game_key", key);
        intent.putExtra("game_title", title);
        intent.putExtra("skill_key", sKey);
        intent.putExtra("zen_mode", switchZenMode.isChecked());
        intent.putExtra("sound_haptic", switchSoundHaptic.isChecked());
        intent.putExtra("daily_mix", dailyMix);
        startActivity(intent);
    }
}
