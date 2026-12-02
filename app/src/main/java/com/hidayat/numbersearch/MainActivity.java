package com.hidayat.numbersearch;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "HidayatNumberSearchPrefs";
    private static final String KEY_DEVICE_ID = "unique_device_id";
    private static final String KEY_INSTALL_TIME = "trial_start_millis";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_WA = "user_whatsapp";
    private static final String UFONE_URL = "https://www.ufone.com/selfcare/app/buy-sim/buysim.php";
    private static final String ADMIN_WA = "923330000000";

    // Remote control configuration (update in code/remote config as needed)
    private static final boolean REMOTE_GLOBAL_OFF = false;
    private static final int REMOTE_EXTRA_DAYS = 0;

    private TextView tvAppTitle, tvUserInfo, tvTrialStatus, tvActiveSearch, tvMatchedNumbers;
    private Button btnSubscribe, btnSaveProfile, btnCat1, btnCat2, btnCat3, btnCat4, btnCat5, btnCat9;
    private Button btnManualOnce, btnManualStart, btnStart, btnStop, btnLiveWeb;
    private EditText etUserName, etUserWhatsApp, etManualPattern;
    private Spinner spPrefix;

    private SharedPreferences prefs;
    private String deviceId;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private final Set<String> matchedSet = new LinkedHashSet<>();
    private final List<String> activeSequence = new ArrayList<>();
    private int sequenceIndex = 0;
    private boolean isRunning = false;
    private String selectedCategoryLabel = "None";
    private int selectedCategoryCode = 0;
    private String activeManualPattern = "";
    private boolean requireNineAfterPrefix = false;
    private OkHttpClient httpClient;

    private final Runnable searchTickRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isRunning) return;
            if (!isAccessAllowed()) {
                stopSearch();
                updateAccessUi();
                return;
            }

            String prefix = spPrefix.getSelectedItem() != null
                    ? spPrefix.getSelectedItem().toString()
                    : "0333";

            if (!activeSequence.isEmpty()) {
                String token = activeSequence.get(sequenceIndex % activeSequence.size());
                sequenceIndex++;
                simulateAndFilterCandidates(prefix, token, requireNineAfterPrefix);
            } else if (!TextUtils.isEmpty(activeManualPattern)) {
                simulateAndFilterCandidates(prefix, activeManualPattern, false);
            }

            searchHandler.postDelayed(this, 1200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();

        initDeviceAndTrial();
        bindViews();
        setupPrefixSpinner();
        setupListeners();
        updateAccessUi();
        updateStatusText();
    }

    private void initDeviceAndTrial() {
        deviceId = prefs.getString(KEY_DEVICE_ID, null);
        if (deviceId == null) {
            String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            if (androidId == null) androidId = "hidayat_fallback";
            deviceId = generateShortDeviceId(androidId);
            prefs.edit().putString(KEY_DEVICE_ID, deviceId).apply();
        }

        if (!prefs.contains(KEY_INSTALL_TIME)) {
            prefs.edit().putLong(KEY_INSTALL_TIME, System.currentTimeMillis()).apply();
        }
    }

    private String generateShortDeviceId(String seed) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(seed.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder("HNS-");
            for (int i = 0; i < 4; i++) {
                sb.append(String.format(Locale.US, "%02X", hash[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return "HNS-DEV01";
        }
    }

    private void bindViews() {
        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvUserInfo = findViewById(R.id.tvUserInfo);
        tvTrialStatus = findViewById(R.id.tvTrialStatus);
        btnSubscribe = findViewById(R.id.btnSubscribe);
        etUserName = findViewById(R.id.etUserName);
        etUserWhatsApp = findViewById(R.id.etUserWhatsApp);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        spPrefix = findViewById(R.id.spPrefix);
        btnCat1 = findViewById(R.id.btnCat1);
        btnCat2 = findViewById(R.id.btnCat2);
        btnCat3 = findViewById(R.id.btnCat3);
        btnCat4 = findViewById(R.id.btnCat4);
        btnCat5 = findViewById(R.id.btnCat5);
        btnCat9 = findViewById(R.id.btnCat9);
        etManualPattern = findViewById(R.id.etManualPattern);
        btnManualOnce = findViewById(R.id.btnManualOnce);
        btnManualStart = findViewById(R.id.btnManualStart);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        btnLiveWeb = findViewById(R.id.btnLiveWeb);
        tvActiveSearch = findViewById(R.id.tvActiveSearch);
        tvMatchedNumbers = findViewById(R.id.tvMatchedNumbers);

        String savedName = prefs.getString(KEY_USER_NAME, "");
        String savedWa = prefs.getString(KEY_USER_WA, "");
        etUserName.setText(savedName);
        etUserWhatsApp.setText(savedWa);
    }

    private void setupPrefixSpinner() {
        List<String> prefixes = Arrays.asList("0330", "0331", "0332", "0333", "0334", "0335", "0336", "0337");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, prefixes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPrefix.setAdapter(adapter);
        spPrefix.setSelection(3); // Default 0333
    }

    private void setupListeners() {
        btnSaveProfile.setOnClickListener(v -> saveUserAndLockWhatsApp());

        btnSubscribe.setOnClickListener(v -> {
            String name = etUserName.getText().toString().trim();
            String wa = etUserWhatsApp.getText().toString().trim();
            String msg = "Salam Hidayat, mujhe Hidayat Number Search ka subscription chahiye.\n"
                    + "Device ID: " + deviceId + "\n"
                    + "Name: " + (TextUtils.isEmpty(name) ? "User" : name) + "\n"
                    + "WhatsApp: " + (TextUtils.isEmpty(wa) ? "Not Provided" : wa);
            openWhatsAppMessage(ADMIN_WA, msg);
        });

        btnCat1.setOnClickListener(v -> highlightCategory(1, "010101 - 989898 Series", btnCat1));
        btnCat2.setOnClickListener(v -> highlightCategory(2, "0100101 - 9899898 Series", btnCat2));
        btnCat3.setOnClickListener(v -> highlightCategory(3, "0101001 - 9898998 Series", btnCat3));
        btnCat4.setOnClickListener(v -> highlightCategory(4, "1110101 - 9998989 Series", btnCat4));
        btnCat5.setOnClickListener(v -> highlightCategory(5, "0101222 - 9898999 Series", btnCat5));
        btnCat9.setOnClickListener(v -> highlightCategory(9, "9 Series (0330 - 0337)", btnCat9));

        btnManualOnce.setOnClickListener(v -> {
            if (!isAccessAllowed()) {
                Toast.makeText(this, "Trial khatam ya access off hai. Subscription lein.", Toast.LENGTH_LONG).show();
                return;
            }
            String pat = etManualPattern.getText().toString().trim();
            if (pat.length() < 4 || pat.length() > 7) {
                Toast.makeText(this, "4 se 7 digits ka number/pattern darj karein.", Toast.LENGTH_SHORT).show();
                return;
            }
            activeSequence.clear();
            activeManualPattern = pat;
            requireNineAfterPrefix = false;
            selectedCategoryLabel = "Manual Once (" + pat + ")";
            String prefix = spPrefix.getSelectedItem().toString();
            simulateAndFilterCandidates(prefix, pat, false);
            updateStatusText();
        });

        btnManualStart.setOnClickListener(v -> {
            if (!isAccessAllowed()) {
                Toast.makeText(this, "Trial khatam ya access off hai. Subscription lein.", Toast.LENGTH_LONG).show();
                return;
            }
            String pat = etManualPattern.getText().toString().trim();
            if (pat.length() < 4 || pat.length() > 7) {
                Toast.makeText(this, "4 se 7 digits ka number/pattern darj karein.", Toast.LENGTH_SHORT).show();
                return;
            }
            activeSequence.clear();
            activeManualPattern = pat;
            requireNineAfterPrefix = false;
            selectedCategoryLabel = "Manual Continuous (" + pat + ")";
            startSearch();
        });

        btnStart.setOnClickListener(v -> {
            if (!isAccessAllowed()) {
                Toast.makeText(this, "Trial khatam ya access off hai. Subscription lein.", Toast.LENGTH_LONG).show();
                return;
            }
            String manualInput = etManualPattern.getText().toString().trim();
            if (selectedCategoryCode == 0 && manualInput.length() >= 4) {
                activeSequence.clear();
                activeManualPattern = manualInput;
                requireNineAfterPrefix = false;
                selectedCategoryLabel = "Manual (" + manualInput + ")";
            } else if (selectedCategoryCode != 0) {
                buildSequenceForCategory(selectedCategoryCode, manualInput);
            } else {
                Toast.makeText(this, "Pehle koi series category select karein ya 4-7 digit likhein.", Toast.LENGTH_SHORT).show();
                return;
            }
            startSearch();
        });

        btnStop.setOnClickListener(v -> {
            stopSearch();
            updateStatusText();
        });

        btnLiveWeb.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(UFONE_URL));
            startActivity(intent);
        });
    }

    private void saveUserAndLockWhatsApp() {
        String name = etUserName.getText().toString().trim();
        String wa = etUserWhatsApp.getText().toString().replaceAll("[^0-9]", "");

        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Apna naam likhein.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (wa.length() < 10) {
            Toast.makeText(this, "Sahi WhatsApp number likhein.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1-WhatsApp-1-Device lock check
        String lockedDeviceForWa = prefs.getString("wa_lock_" + wa, null);
        if (lockedDeviceForWa != null && !lockedDeviceForWa.equals(deviceId)) {
            Toast.makeText(this,
                    "Error: Yeh WhatsApp number already kisi aur mobile (" + lockedDeviceForWa + ") par on hai!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        prefs.edit()
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_WA, wa)
                .putString("wa_lock_" + wa, deviceId)
                .apply();

        updateAccessUi();
        Toast.makeText(this, "Naam save aur WhatsApp is Device ID ke saath lock ho gaya.", Toast.LENGTH_SHORT).show();
    }

    private void highlightCategory(int code, String label, Button activeBtn) {
        Button[] allCats = {btnCat1, btnCat2, btnCat3, btnCat4, btnCat5, btnCat9};
        for (Button b : allCats) {
            b.setBackgroundColor(Color.parseColor("#2A2A2A"));
            b.setTextColor(Color.WHITE);
        }
        activeBtn.setBackgroundColor(Color.parseColor("#FFB300"));
        activeBtn.setTextColor(Color.BLACK);

        selectedCategoryCode = code;
        selectedCategoryLabel = label;
        updateStatusText();
    }

    private void buildSequenceForCategory(int code, String manualOverride) {
        activeSequence.clear();
        sequenceIndex = 0;
        activeManualPattern = "";
        requireNineAfterPrefix = false;

        switch (code) {
            case 1: // 010101 - 989898
                for (int d = 1; d <= 9; d++) {
                    activeSequence.add(String.format(Locale.US, "%02d%02d%02d", d, d, d));
                }
                if (manualOverride.length() >= 4) activeSequence.add(0, manualOverride);
                break;
            case 2: // 0100101 - 9899898
                for (int d = 1; d <= 9; d++) {
                    activeSequence.add(String.format(Locale.US, "%02d00%02d", d, d));
                    activeSequence.add(String.format(Locale.US, "%02d%02d00", d, d));
                }
                if (manualOverride.length() >= 4) activeSequence.add(0, manualOverride);
                break;
            case 3: // 0101001 - 9898998
                for (int d = 1; d <= 9; d++) {
                    activeSequence.add(String.format(Locale.US, "%02d%02d001", d, d));
                }
                if (manualOverride.length() >= 4) activeSequence.add(0, manualOverride);
                break;
            case 4: // 1110101 - 9998989
                for (int d = 1; d <= 9; d++) {
                    activeSequence.add(String.format(Locale.US, "%d%d%d0101", d, d, d));
                }
                if (manualOverride.length() >= 4) activeSequence.add(0, manualOverride);
                break;
            case 5: // 0101222 - 9898999
                for (int d = 1; d <= 9; d++) {
                    activeSequence.add(String.format(Locale.US, "0101%d%d%d", d, d, d));
                }
                if (manualOverride.length() >= 4) activeSequence.add(0, manualOverride);
                break;
            case 9: // 9 Series (0330 - 0337)
                requireNineAfterPrefix = true;
                String base9 = manualOverride.length() >= 4
                        ? (manualOverride.startsWith("9") ? manualOverride : "9" + manualOverride)
                        : "9000";
                for (int i = 0; i < 20; i++) {
                    activeSequence.add(String.format(Locale.US, "%s%02d", base9, i));
                }
                break;
        }
    }

    private void simulateAndFilterCandidates(String prefix, String pattern, boolean mustHaveNineAfterPrefix) {
        if (TextUtils.isEmpty(pattern)) return;

        // Build candidate 11-digit numbers where pattern appears at front, middle, or end
        String tailFill = "112";
        String c1 = padToEleven(prefix + pattern + tailFill);
        String c2 = padToEleven(prefix + "4" + pattern + "8");
        String c3 = padToEleven(prefix + "81" + pattern);

        String[] candidates = {c1, c2, c3};
        for (String full11 : candidates) {
            if (full11.length() != 11) continue;
            if (mustHaveNineAfterPrefix) {
                // Prefix must be 0330..0337 and index 4 must be '9'
                if (!isValidNineSeriesPrefix(full11) || full11.charAt(4) != '9') {
                    continue;
                }
            }
            if (full11.contains(pattern)) {
                onMatchedElevenDigitNumber(full11);
            }
        }
    }

    private boolean isValidNineSeriesPrefix(String elevenDigit) {
        if (elevenDigit.length() != 11) return false;
        String p = elevenDigit.substring(0, 4);
        return p.equals("0330") || p.equals("0331") || p.equals("0332") || p.equals("0333")
                || p.equals("0334") || p.equals("0335") || p.equals("0336") || p.equals("0337");
    }

    private String padToEleven(String raw) {
        String digitsOnly = raw.replaceAll("[^0-9]", "");
        if (digitsOnly.length() == 11) return digitsOnly;
        if (digitsOnly.length() > 11) return digitsOnly.substring(0, 11);
        StringBuilder sb = new StringBuilder(digitsOnly);
        while (sb.length() < 11) {
            sb.append('0');
        }
        return sb.toString();
    }

    private void onMatchedElevenDigitNumber(String full11Digit) {
        if (matchedSet.add(full11Digit)) {
            StringBuilder sb = new StringBuilder("Matched 11-Digit Numbers:\n");
            for (String num : matchedSet) {
                sb.append("• ").append(num).append("\n");
            }
            tvMatchedNumbers.setText(sb.toString().trim());

            String userWa = prefs.getString(KEY_USER_WA, "");
            if (!TextUtils.isEmpty(userWa)) {
                Toast.makeText(this, "Match: " + full11Digit + " -> WhatsApp ready: " + userWa, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Match: " + full11Digit, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openWhatsAppMessage(String phoneNumber, String text) {
        try {
            String cleanPhone = phoneNumber.replaceAll("[^0-9]", "");
            if (cleanPhone.startsWith("0")) {
                cleanPhone = "92" + cleanPhone.substring(1);
            }
            String url = "https://wa.me/" + cleanPhone + "?text=" + Uri.encode(text);
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp open nahi ho saka.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isAccessAllowed() {
        if (REMOTE_GLOBAL_OFF) return false;
        long startMillis = prefs.getLong(KEY_INSTALL_TIME, System.currentTimeMillis());
        long allowedMillis = TimeUnit.DAYS.toMillis(7 + REMOTE_EXTRA_DAYS);
        return (System.currentTimeMillis() - startMillis) <= allowedMillis;
    }

    private void updateAccessUi() {
        String name = prefs.getString(KEY_USER_NAME, "Not Set");
        String wa = prefs.getString(KEY_USER_WA, "Not Set");
        tvUserInfo.setText("ID: " + deviceId + " | Name: " + name + " | WA: " + wa);

        long startMillis = prefs.getLong(KEY_INSTALL_TIME, System.currentTimeMillis());
        long elapsedDays = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - startMillis);
        long remainingDays = Math.max(0, (7 + REMOTE_EXTRA_DAYS) - elapsedDays);

        if (REMOTE_GLOBAL_OFF) {
            tvTrialStatus.setText("Access Status: OFF by Admin");
            tvTrialStatus.setTextColor(Color.parseColor("#EF5350"));
        } else if (remainingDays > 0) {
            tvTrialStatus.setText("7-Day Trial Active: " + remainingDays + " din baqi");
            tvTrialStatus.setTextColor(Color.parseColor("#80CBC4"));
        } else {
            tvTrialStatus.setText("7-Day Trial Expired — Subscription Required");
            tvTrialStatus.setTextColor(Color.parseColor("#EF5350"));
        }
    }

    private void startSearch() {
        isRunning = true;
        searchHandler.removeCallbacks(searchTickRunnable);
        searchHandler.post(searchTickRunnable);
        updateStatusText();
    }

    private void stopSearch() {
        isRunning = false;
        searchHandler.removeCallbacks(searchTickRunnable);
    }

    private void updateStatusText() {
        String state = isRunning ? "Running" : "Stopped";
        tvActiveSearch.setText("Selected: " + selectedCategoryLabel + " | Status: " + state);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopSearch();
    }
}
