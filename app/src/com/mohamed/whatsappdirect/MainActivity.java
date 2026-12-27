package com.mohamed.whatsappdirect;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * «واتساب مباشر» — open a WhatsApp chat with a number without saving it
 * in contacts, using the official https://wa.me/<digits> link format.
 * No permissions, no ads, no tracking. UI is built in code (no AndroidX).
 */
public class MainActivity extends Activity {

    private static final int GREEN = Color.rgb(0x12, 0x8C, 0x4B);
    private static final int GREEN_DARK = Color.rgb(0x0B, 0x5C, 0x33);
    private static final int BG = Color.rgb(0xED, 0xF3, 0xEF);
    private static final int TEXT = Color.rgb(0x1B, 0x2A, 0x21);
    private static final int MUTED = Color.rgb(0x5A, 0x6B, 0x60);
    private static final int ERROR = Color.rgb(0xB3, 0x26, 0x1E);

    // Which WhatsApp opens the chat. Saved in SharedPreferences.
    private static final String PREFS = "settings";
    private static final String KEY_APP_CHOICE = "app_choice";
    private static final int CHOICE_ASK = 0;       // اسألني كل مرة
    private static final int CHOICE_REGULAR = 1;   // واتساب العادي
    private static final int CHOICE_BUSINESS = 2;  // واتساب الأعمال
    private static final String PKG_REGULAR = "com.whatsapp";
    private static final String PKG_BUSINESS = "com.whatsapp.w4b";

    private EditText countryCodeInput;
    private EditText phoneInput;
    private EditText messageInput;
    private RadioGroup appSelector;
    private TextView previewText;
    private TextView errorText;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int fill, int stroke, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(TEXT);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(16);
        p.bottomMargin = dp(6);
        t.setLayoutParams(p);
        return t;
    }

    private EditText field(String hint, int inputType) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(18);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setInputType(inputType);
        e.setBackground(rounded(Color.WHITE, Color.rgb(0xC4, 0xD6, 0xCA), 12));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        e.setMinHeight(dp(56));
        return e;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(GREEN_DARK);
        window.setNavigationBarColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        scroll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("واتساب مباشر");
        title.setTextSize(30);
        title.setTextColor(GREEN_DARK);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("ابعت رسالة واتساب لأي رقم من غير ما تسجّله في جهات الاتصال");
        subtitle.setTextSize(16);
        subtitle.setTextColor(MUTED);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        subP.topMargin = dp(6);
        subP.bottomMargin = dp(20);
        subtitle.setLayoutParams(subP);
        root.addView(subtitle);

        // Card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setBackground(rounded(Color.WHITE, 0, 18));
        card.setElevation(dp(3));
        card.setPadding(dp(18), dp(6), dp(18), dp(18));
        root.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(label("رقم الهاتف"));

        LinearLayout phoneRow = new LinearLayout(this);
        phoneRow.setOrientation(LinearLayout.HORIZONTAL);
        phoneRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        countryCodeInput = field("+20",
                InputType.TYPE_CLASS_PHONE);
        countryCodeInput.setText("+20");
        countryCodeInput.setGravity(Gravity.CENTER);
        countryCodeInput.setTextDirection(View.TEXT_DIRECTION_LTR);
        LinearLayout.LayoutParams ccP = new LinearLayout.LayoutParams(dp(96), dp(56));
        ccP.setMarginEnd(dp(10));
        phoneRow.addView(countryCodeInput, ccP);

        phoneInput = field("01xxxxxxxxx",
                InputType.TYPE_CLASS_PHONE);
        phoneInput.setTextDirection(View.TEXT_DIRECTION_LTR);
        phoneInput.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        phoneRow.addView(phoneInput, new LinearLayout.LayoutParams(
                0, dp(56), 1f));
        card.addView(phoneRow);

        TextView hint = new TextView(this);
        hint.setText("مثال: كود الدولة ‎+20‎ والرقم ‎01012345678‎ — أو اكتب الرقم كاملاً بصيغة ‎+201012345678‎");
        hint.setTextSize(13);
        hint.setTextColor(MUTED);
        LinearLayout.LayoutParams hintP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        hintP.topMargin = dp(6);
        hint.setLayoutParams(hintP);
        card.addView(hint);

        card.addView(label("نص الرسالة (اختياري)"));
        messageInput = field("اكتب رسالتك هنا…",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        messageInput.setMinLines(2);
        messageInput.setGravity(Gravity.TOP | Gravity.START);
        card.addView(messageInput, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(label("فتح باستخدام"));

        appSelector = new RadioGroup(this);
        appSelector.setOrientation(RadioGroup.VERTICAL);
        appSelector.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        appSelector.addView(appOption(CHOICE_REGULAR, "واتساب العادي", PKG_REGULAR));
        appSelector.addView(appOption(CHOICE_BUSINESS, "واتساب الأعمال", PKG_BUSINESS));
        appSelector.addView(appOption(CHOICE_ASK, "اسألني كل مرة", null));

        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int savedChoice = prefs.getInt(KEY_APP_CHOICE, CHOICE_ASK);
        if (savedChoice != CHOICE_REGULAR && savedChoice != CHOICE_BUSINESS) {
            savedChoice = CHOICE_ASK;
        }
        appSelector.check(savedChoice);
        appSelector.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit().putInt(KEY_APP_CHOICE, checkedId).apply();
            }
        });
        card.addView(appSelector);

        errorText = new TextView(this);
        errorText.setTextColor(ERROR);
        errorText.setTextSize(15);
        errorText.setVisibility(View.GONE);
        LinearLayout.LayoutParams errP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        errP.topMargin = dp(12);
        errorText.setLayoutParams(errP);
        card.addView(errorText);

        Button openButton = new Button(this);
        openButton.setText("فتح محادثة واتساب");
        openButton.setTextSize(19);
        openButton.setTextColor(Color.WHITE);
        openButton.setTypeface(Typeface.DEFAULT_BOLD);
        openButton.setAllCaps(false);
        openButton.setBackground(rounded(GREEN, 0, 14));
        openButton.setMinHeight(dp(60));
        LinearLayout.LayoutParams openP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(60));
        openP.topMargin = dp(20);
        openButton.setLayoutParams(openP);
        openButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openChat(); }
        });
        card.addView(openButton);

        Button copyButton = new Button(this);
        copyButton.setText("نسخ رابط المحادثة");
        copyButton.setTextSize(17);
        copyButton.setTextColor(GREEN_DARK);
        copyButton.setAllCaps(false);
        copyButton.setBackground(rounded(Color.WHITE, GREEN, 14));
        copyButton.setMinHeight(dp(56));
        LinearLayout.LayoutParams copyP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        copyP.topMargin = dp(12);
        copyButton.setLayoutParams(copyP);
        copyButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { copyLink(); }
        });
        card.addView(copyButton);

        previewText = new TextView(this);
        previewText.setTextSize(13);
        previewText.setTextColor(MUTED);
        previewText.setTextDirection(View.TEXT_DIRECTION_LTR);
        previewText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams prevP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        prevP.topMargin = dp(14);
        previewText.setLayoutParams(prevP);
        card.addView(previewText);

        TextView footer = new TextView(this);
        footer.setText("التطبيق لا يطلب أي صلاحيات، ولا يحفظ الأرقام (يحفظ فقط اختيارك لنسخة واتساب)، ولا يحتوي على إعلانات.");
        footer.setTextSize(13);
        footer.setTextColor(MUTED);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        footP.topMargin = dp(18);
        footer.setLayoutParams(footP);
        root.addView(footer);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { updatePreview(); }
        };
        countryCodeInput.addTextChangedListener(watcher);
        phoneInput.addTextChangedListener(watcher);
        messageInput.addTextChangedListener(watcher);
        updatePreview();

        setContentView(scroll);
    }

    /** Builds the wa.me link, or shows the Arabic validation error and returns null. */
    private String buildLink(boolean showError) {
        PhoneNormalizer.Result r = PhoneNormalizer.normalize(
                countryCodeInput.getText().toString(),
                phoneInput.getText().toString());
        if (!r.isOk()) {
            if (showError) {
                errorText.setText(r.error);
                errorText.setVisibility(View.VISIBLE);
            }
            return null;
        }
        errorText.setVisibility(View.GONE);
        String link = "https://wa.me/" + r.digits;
        String message = messageInput.getText().toString().trim();
        if (!message.isEmpty()) {
            link += "?text=" + Uri.encode(message);
        }
        return link;
    }

    private void updatePreview() {
        if (phoneInput.getText().toString().trim().isEmpty()) {
            previewText.setText("");
            errorText.setVisibility(View.GONE);
            return;
        }
        String link = buildLink(false);
        previewText.setText(link == null ? "" : link);
    }

    /** One «فتح باستخدام» radio option; marks the app if it is not installed. */
    private RadioButton appOption(int id, String text, String pkg) {
        RadioButton b = new RadioButton(this);
        b.setId(id);
        if (pkg != null && !isInstalled(pkg)) {
            text = text + "  (غير مثبّت)";
        }
        b.setText(text);
        b.setTextSize(17);
        b.setTextColor(TEXT);
        b.setMinHeight(dp(48));
        b.setPadding(dp(8), dp(6), dp(8), dp(6));
        b.setLayoutParams(new RadioGroup.LayoutParams(
                RadioGroup.LayoutParams.MATCH_PARENT,
                RadioGroup.LayoutParams.WRAP_CONTENT));
        return b;
    }

    private boolean isInstalled(String pkg) {
        try {
            getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void openChat() {
        String link = buildLink(true);
        if (link == null) return;

        int choice = appSelector.getCheckedRadioButtonId();
        if (choice == CHOICE_REGULAR || choice == CHOICE_BUSINESS) {
            String pkg = (choice == CHOICE_BUSINESS) ? PKG_BUSINESS : PKG_REGULAR;
            String appName = (choice == CHOICE_BUSINESS)
                    ? "واتساب الأعمال" : "واتساب العادي";
            if (!isInstalled(pkg)) {
                Toast.makeText(this,
                        appName + " غير مثبّت على هذا الهاتف، سيتم فتح الرابط بالطريقة العادية.",
                        Toast.LENGTH_LONG).show();
                openGeneric(link);
                return;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
            intent.setPackage(pkg);
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this,
                        "تعذّر فتح " + appName + "، سيتم فتح الرابط بالطريقة العادية.",
                        Toast.LENGTH_LONG).show();
                openGeneric(link);
            }
            return;
        }
        // اسألني كل مرة: system chooser over the generic wa.me link.
        openGeneric(link);
    }

    /** Opens the wa.me link through the system chooser (any WhatsApp / browser). */
    private void openGeneric(String link) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
        try {
            startActivity(Intent.createChooser(intent, "فتح باستخدام"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this,
                    "لم يتم العثور على تطبيق لفتح الرابط، تأكد من تثبيت واتساب.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void copyLink() {
        String link = buildLink(true);
        if (link == null) return;
        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("رابط واتساب", link));
            Toast.makeText(this, "تم نسخ الرابط بنجاح", Toast.LENGTH_SHORT).show();
        }
    }
}
