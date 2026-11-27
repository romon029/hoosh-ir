package ir.hooshir.game;

import android.content.Context;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private OfflineStorage storage;
    private String gameKey;
    private String gameTitle;
    private String skillKey;
    private boolean zenMode;
    private boolean soundHaptic;
    private boolean isDailyMix;
    private int currentLevel;

    private String lang;
    private boolean darkMode;
    private int fontIdx;
    private int themeIdx;
    private ThemeAndStyleManager.GameThemePalette palette;
    private Typeface activeTypeface;
    private float uiScale;

    private int score = 0;
    private int totalAnswered = 0;
    private int correctAnswered = 0;
    private int currentCorrectIndex = -1;

    private final List<Integer> memorySequence = new ArrayList<>();
    private final List<Integer> playerSequence = new ArrayList<>();
    private final List<Integer> nBackHistory = new ArrayList<>();
    private boolean nBackCurrentMatch = false;
    private boolean inputLocked = false;

    private LinearLayout gameRootLayout, cardPrompt, choicesContainer;
    private TextView tvGameTitle, tvLevelBadge, tvTimer, tvScore, tvRuleHint, tvPrompt, tvFeedback;
    private Button btnFinishEarly;
    private CountDownTimer timer;
    private final Random rnd = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(ThemeAndStyleManager.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        lang = ThemeAndStyleManager.getLang(this);
        darkMode = ThemeAndStyleManager.isDarkMode(this);
        fontIdx = ThemeAndStyleManager.getFontIndex(this);
        themeIdx = ThemeAndStyleManager.getThemeIndex(this);
        palette = ThemeAndStyleManager.getPalette(themeIdx, darkMode);
        activeTypeface = ThemeAndStyleManager.getTypeface(fontIdx);
        uiScale = ThemeAndStyleManager.getResponsiveScale(this);

        gameRootLayout = findViewById(R.id.gameRootLayout);
        gameRootLayout.setLayoutDirection(ThemeAndStyleManager.getLayoutDirection(this));
        int padPx = ThemeAndStyleManager.dpToPx(this, ThemeAndStyleManager.getHorizontalPaddingDp(this));
        gameRootLayout.setPadding(padPx, padPx, padPx, padPx);

        storage = new OfflineStorage(this);
        gameKey = getIntent().getStringExtra("game_key");
        gameTitle = getIntent().getStringExtra("game_title");
        skillKey = getIntent().getStringExtra("skill_key");
        zenMode = getIntent().getBooleanExtra("zen_mode", false);
        soundHaptic = getIntent().getBooleanExtra("sound_haptic", true);
        isDailyMix = getIntent().getBooleanExtra("daily_mix", false);

        boolean en = "en".equals(lang);
        if (gameKey == null) gameKey = "n_back_farsi";
        if (gameTitle == null) gameTitle = en ? "Cognitive Drill" : "تمرین شناختی";
        if (skillKey == null) skillKey = "working_memory";

        currentLevel = storage.getCurrentLevel(gameKey);

        cardPrompt = findViewById(R.id.cardPrompt);
        tvGameTitle = findViewById(R.id.tvGameTitle);
        tvLevelBadge = findViewById(R.id.tvLevelBadge);
        tvTimer = findViewById(R.id.tvTimer);
        tvScore = findViewById(R.id.tvScore);
        tvRuleHint = findViewById(R.id.tvRuleHint);
        tvPrompt = findViewById(R.id.tvPrompt);
        tvFeedback = findViewById(R.id.tvFeedback);
        choicesContainer = findViewById(R.id.choicesContainer);
        btnFinishEarly = findViewById(R.id.btnFinishEarly);

        applyGamePaletteAndFont();

        String dailySuffix = isDailyMix ? (en ? " (Daily)" : " (تمرین روزانه)") : "";
        tvGameTitle.setText(gameTitle + dailySuffix);
        tvLevelBadge.setText(en
                ? ("Stage " + currentLevel + "/" + OfflineStorage.MAX_LEVEL)
                : ("مرحله " + currentLevel + " از " + OfflineStorage.MAX_LEVEL));
        btnFinishEarly.setText(en ? "Finish & Save" : "پایان و ثبت نتیجه");
        updateScoreUi();

        btnFinishEarly.setOnClickListener(v -> finishAndSaveSession());

        startRound();

        if (zenMode) {
            tvTimer.setText(en ? "Zen Mode (No Timer)" : "حالت آرام (بدون تایمر)");
        } else {
            long durationMs = isDailyMix ? 30000L : 50000L;
            timer = new CountDownTimer(durationMs, 1000L) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long sec = millisUntilFinished / 1000L;
                    tvTimer.setText(en ? ("Time: " + sec + "s") : ("زمان: " + sec + " ثانیه"));
                }

                @Override
                public void onFinish() {
                    tvTimer.setText(en ? "Time: 0s" : "زمان: ۰ ثانیه");
                    finishAndSaveSession();
                }
            }.start();
        }
    }

    private void applyGamePaletteAndFont() {
        gameRootLayout.setBackgroundColor(palette.bgColor);
        cardPrompt.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 16f, this));
        tvLevelBadge.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 12f, this));
        btnFinishEarly.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.strokeColor, 12f, this));

        tvGameTitle.setTextColor(palette.textPrimary);
        tvLevelBadge.setTextColor(palette.secondaryAccent);
        tvTimer.setTextColor(palette.accentColor);
        tvScore.setTextColor(palette.textPrimary);
        tvRuleHint.setTextColor(palette.secondaryAccent);
        tvPrompt.setTextColor(palette.textPrimary);
        btnFinishEarly.setTextColor(palette.textPrimary);

        TextView[] allTexts = {tvGameTitle, tvLevelBadge, tvTimer, tvScore, tvRuleHint, tvPrompt, tvFeedback};
        for (TextView tv : allTexts) {
            tv.setTypeface(activeTypeface);
        }
        btnFinishEarly.setTypeface(activeTypeface);

        tvGameTitle.setTextSize(18f * uiScale);
        tvLevelBadge.setTextSize(12.5f * uiScale);
        tvTimer.setTextSize(14f * uiScale);
        tvScore.setTextSize(14f * uiScale);
        tvRuleHint.setTextSize(13.5f * uiScale);
        tvPrompt.setTextSize(23f * uiScale);
        tvFeedback.setTextSize(13.5f * uiScale);
        btnFinishEarly.setTextSize(14f * uiScale);
    }

    private Button createChoiceButton(String label, boolean primaryStyle, int customTextColor) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTypeface(activeTypeface);
        btn.setTextSize(16.5f * uiScale);
        if (primaryStyle) {
            btn.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.accentColor, 14f, this));
            btn.setTextColor(darkMode ? 0xFF0F172A : 0xFFFFFFFF);
        } else {
            btn.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
            btn.setTextColor(customTextColor != 0 ? customTextColor : palette.textPrimary);
        }
        int hPx = ThemeAndStyleManager.dpToPx(this, 56f * uiScale);
        int mPx = ThemeAndStyleManager.dpToPx(this, 6f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, hPx);
        lp.setMargins(0, mPx, 0, mPx);
        btn.setLayoutParams(lp);
        return btn;
    }

    private void updateScoreUi() {
        boolean en = "en".equals(lang);
        tvScore.setText(en ? ("Score: " + score) : ("امتیاز: " + score));
    }

    private void startRound() {
        choicesContainer.removeAllViews();
        tvFeedback.setText("");
        inputLocked = false;

        if ("kashi_hafezeh".equals(gameKey)) {
            setupVisualMemoryRound();
        } else if ("n_back_farsi".equals(gameKey)) {
            setupNBackRound();
        } else if ("stroop_farsi".equals(gameKey)) {
            setupSelectiveAttentionRound();
        } else if ("sorat_gozini".equals(gameKey)) {
            setupSpeedSelectionRound();
        } else {
            PersianPuzzleBank.Question q;
            if ("nahamahang".equals(gameKey)) {
                q = PersianPuzzleBank.generateNahamahang(rnd, lang);
            } else if ("vazn_ghafiyeh".equals(gameKey)) {
                q = PersianPuzzleBank.generateVaznGhafiyeh(rnd, lang);
            } else if ("olgoo_shomar".equals(gameKey)) {
                q = PersianPuzzleBank.generateOlgooShomar(rnd, currentLevel, lang);
            } else if ("hesab_zehn".equals(gameKey)) {
                q = PersianPuzzleBank.generateHesabZehn(rnd, currentLevel, lang);
            } else if ("ghanoon_saz".equals(gameKey)) {
                boolean matchByColor = (totalAnswered / 2) % 2 == 0;
                q = PersianPuzzleBank.generateGhanoonSaz(rnd, matchByColor, lang);
            } else {
                q = PersianPuzzleBank.generateHamKhanevadeh(rnd, lang);
            }

            tvRuleHint.setText(q.hint);
            tvPrompt.setText(q.prompt);
            currentCorrectIndex = q.correctIndex;

            for (int i = 0; i < q.options.size(); i++) {
                final int idx = i;
                String optLabel = q.options.get(i);
                int cColor = "ghanoon_saz".equals(gameKey) ? PersianPuzzleBank.getColorHexByName(optLabel) : 0;
                Button btn = createChoiceButton(optLabel, false, cColor);
                btn.setOnClickListener(v -> handleMultipleChoice(idx == currentCorrectIndex));
                choicesContainer.addView(btn);
            }
        }
    }

    private void setupNBackRound() {
        boolean en = "en".equals(lang);
        int nStep = currentLevel >= 10 ? 2 : 1;
        int num = rnd.nextInt(9) + 1;
        nBackCurrentMatch = false;

        if (nBackHistory.size() >= nStep) {
            boolean shouldMatch = rnd.nextBoolean();
            if (shouldMatch) {
                num = nBackHistory.get(nBackHistory.size() - nStep);
                nBackCurrentMatch = true;
            } else {
                int prev = nBackHistory.get(nBackHistory.size() - nStep);
                if (num == prev) {
                    num = (num % 9) + 1;
                }
                nBackCurrentMatch = false;
            }
        }
        nBackHistory.add(num);

        tvRuleHint.setText(en
                ? ("Working Memory " + nStep + "-Back: Does current match " + nStep + " step(s) back?")
                : ("حافظه کاری " + nStep + "-Back: تطابق با " + nStep + " مرحله قبل؟"));
        tvPrompt.setText(en ? ("Current: " + num) : ("عدد فعلی: " + num));

        Button btnMatch = createChoiceButton(
                en ? ("Yes, Match (" + nStep + "-Back)") : ("بله، برابر است (" + nStep + "-Back)"),
                true, 0);
        btnMatch.setOnClickListener(v -> handleMultipleChoice(nBackCurrentMatch));

        Button btnDiff = createChoiceButton(
                en ? "No, Different" : "خیر، متفاوت است",
                false, 0);
        btnDiff.setOnClickListener(v -> handleMultipleChoice(!nBackCurrentMatch));

        choicesContainer.addView(btnMatch);
        choicesContainer.addView(btnDiff);
    }

    private void setupVisualMemoryRound() {
        boolean en = "en".equals(lang);
        int seqLen = Math.min(8, 2 + (currentLevel + 2) / 3);
        memorySequence.clear();
        playerSequence.clear();
        for (int i = 0; i < seqLen; i++) {
            memorySequence.add(rnd.nextInt(4));
        }

        tvRuleHint.setText(en
                ? ("Memorize " + seqLen + " tiles (Stage " + currentLevel + ")")
                : ("الگوی " + seqLen + " کاشی را به خاطر بسپارید (مرحله " + currentLevel + ")"));
        tvPrompt.setText(en ? "Watching sequence..." : "در حال نمایش الگو...");
        inputLocked = true;

        final List<Button> tileButtons = new ArrayList<>();
        String[] labels = en
                ? new String[]{"Tile 1", "Tile 2", "Tile 3", "Tile 4"}
                : new String[]{"کاشی ۱", "کاشی ۲", "کاشی ۳", "کاشی ۴"};

        for (int i = 0; i < 4; i++) {
            final int tileIdx = i;
            Button b = createChoiceButton(labels[i], false, 0);
            b.setOnClickListener(v -> onMemoryTileClicked(tileIdx, tileButtons));
            tileButtons.add(b);
            choicesContainer.addView(b);
        }

        long flashDuration = Math.max(240L, 450L - (currentLevel * 8L));
        long stepGap = Math.max(460L, 720L - (currentLevel * 10L));

        for (int step = 0; step < memorySequence.size(); step++) {
            final int target = memorySequence.get(step);
            final boolean isLast = (step == memorySequence.size() - 1);
            handler.postDelayed(() -> {
                Button active = tileButtons.get(target);
                active.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.secondaryAccent, 14f, this));
                handler.postDelayed(() -> {
                    active.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
                    if (isLast) {
                        inputLocked = false;
                        tvPrompt.setText(en ? "Tap in order!" : "حالا به ترتیب بزنید");
                    }
                }, flashDuration);
            }, step * stepGap + 350L);
        }
    }

    private void onMemoryTileClicked(int tileIdx, List<Button> tileButtons) {
        if (inputLocked) return;
        int step = playerSequence.size();
        if (step >= memorySequence.size()) return;

        if (memorySequence.get(step) == tileIdx) {
            playerSequence.add(tileIdx);
            tileButtons.get(tileIdx).setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.accentColor, 14f, this));
            handler.postDelayed(() ->
                    tileButtons.get(tileIdx).setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this)), 200);

            if (playerSequence.size() == memorySequence.size()) {
                handleMultipleChoice(true);
            }
        } else {
            handleMultipleChoice(false);
        }
    }

    private void setupSelectiveAttentionRound() {
        boolean en = "en".equals(lang);
        boolean evenRule = rnd.nextBoolean();
        tvRuleHint.setText(en
                ? (evenRule ? "Pick ONLY the EVEN number" : "Pick ONLY the ODD number")
                : (evenRule ? "فقط عدد زوج را انتخاب کنید" : "فقط عدد فرد را انتخاب کنید"));
        int targetNum = rnd.nextInt(90) + 10;
        if (evenRule && targetNum % 2 != 0) targetNum += 1;
        if (!evenRule && targetNum % 2 == 0) targetNum += 1;

        tvPrompt.setText(en
                ? ("Target: " + (evenRule ? "EVEN" : "ODD"))
                : ("هدف: " + (evenRule ? "زوج" : "فرد")));
        currentCorrectIndex = targetNum;

        List<Integer> nums = new ArrayList<>();
        nums.add(targetNum);
        while (nums.size() < 4) {
            int cand = rnd.nextInt(90) + 10;
            boolean validDistractor = evenRule ? (cand % 2 != 0) : (cand % 2 == 0);
            if (validDistractor && !nums.contains(cand)) {
                nums.add(cand);
            }
        }
        Collections.shuffle(nums, rnd);

        for (int n : nums) {
            Button btn = createChoiceButton(String.valueOf(n), false, 0);
            btn.setOnClickListener(v -> handleMultipleChoice(n == currentCorrectIndex));
            choicesContainer.addView(btn);
        }
    }

    private void setupSpeedSelectionRound() {
        boolean en = "en".equals(lang);
        int base = 15 + currentLevel * 4;
        int maxVal = base + rnd.nextInt(30) + 10;
        tvRuleHint.setText(en ? "Tap the LARGEST number fast" : "بزرگ‌ترین عدد را سریع انتخاب کنید");
        tvPrompt.setText(en ? "Which number is largest?" : "کدام عدد بزرگ‌تر است؟");
        currentCorrectIndex = maxVal;

        List<Integer> opts = new ArrayList<>();
        opts.add(maxVal);
        while (opts.size() < 4) {
            int cand = Math.max(1, maxVal - (rnd.nextInt(18) + 1));
            if (!opts.contains(cand)) opts.add(cand);
        }
        Collections.shuffle(opts, rnd);

        for (int val : opts) {
            Button btn = createChoiceButton(String.valueOf(val), false, 0);
            btn.setOnClickListener(v -> handleMultipleChoice(val == currentCorrectIndex));
            choicesContainer.addView(btn);
        }
    }

    private void handleMultipleChoice(boolean isCorrect) {
        if (inputLocked) return;
        inputLocked = true;
        totalAnswered++;
        boolean en = "en".equals(lang);

        if (isCorrect) {
            correctAnswered++;
            score += 20 + (currentLevel * 5);
            tvFeedback.setText(en ? "Great! Correct answer" : "آفرین! پاسخ درست");
            tvFeedback.setTextColor(0xFF10B981);
            playFeedback(true);
        } else {
            score = Math.max(0, score - 5);
            tvFeedback.setText(en ? "Careful! Another choice was right" : "دقت کنید! پاسخ دیگر درست بود");
            tvFeedback.setTextColor(0xFFF43F5E);
            playFeedback(false);
        }
        updateScoreUi();

        handler.postDelayed(this::startRound, 500);
    }

    private void playFeedback(boolean success) {
        if (!soundHaptic) return;
        try {
            Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createOneShot(
                        success ? 40 : 110,
                        VibrationEffect.DEFAULT_AMPLITUDE
                ));
            }
            ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 60);
            tg.startTone(success ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_NACK, 120);
        } catch (Exception ignored) {
        }
    }

    private void finishAndSaveSession() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        handler.removeCallbacksAndMessages(null);

        double accuracy = totalAnswered > 0 ? ((double) correctAnswered / totalAnswered) : 0.0;
        int nextLevel = storage.recordSessionAndAdaptLevel(gameKey, skillKey, score, accuracy, currentLevel);
        boolean en = "en".equals(lang);

        String msg = en
                ? ("Saved! Score: " + score + " | Next Stage: " + nextLevel + "/" + OfflineStorage.MAX_LEVEL)
                : ("ثبت شد! امتیاز: " + score + " | مرحله بعدی: " + nextLevel + " از " + OfflineStorage.MAX_LEVEL);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
        handler.removeCallbacksAndMessages(null);
    }
}
