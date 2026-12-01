package com.mano.breath;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#061A22"), CARD = Color.parseColor("#0E3340"), TL = Color.parseColor("#5EEAD4"), TXT = Color.parseColor("#E8FFFB"), SUB = Color.parseColor("#82B5B0");
    // name, inhale, hold, exhale, hold2 (seconds)
    static final Object[][] PAT = {{"🟦 تنفس الصندوق (٤-٤-٤-٤)", 4, 4, 4, 4}, {"😴 ٤-٧-٨ للنوم", 4, 7, 8, 0}, {"🌿 هدوء سريع (٥-٠-٥)", 5, 0, 5, 0}};
    int sel = 0; boolean run; long t0; int cycles; Handler h = new Handler(); Orb orb; TextView phase, info, btn; LinearLayout selRow; Runnable tick; int lastPhase = -1;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    class Orb extends View { float s = 0.4f; Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); Orb(android.content.Context c) { super(c); }
        @Override protected void onMeasure(int w, int hh) { setMeasuredDimension(MeasureSpec.getSize(w), dp(300)); }
        @Override protected void onDraw(Canvas c) { float cx = getWidth() / 2f, cy = getHeight() / 2f, max = Math.min(getWidth(), getHeight()) / 2f - dp(6); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2)); p.setColor(Color.parseColor("#1F5A66")); c.drawCircle(cx, cy, max, p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.parseColor("#22808F")); c.drawCircle(cx, cy, max * s, p); p.setColor(TL); p.setAlpha(120); c.drawCircle(cx, cy, max * s * 0.7f, p); p.setAlpha(255); } }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🫧 تنفّس", 30, TL, true)); c.addView(tv("دقيقتين تنفس هادي يخفضوا التوتر ويساعدوا على النوم", 14, SUB, false));
        selRow = new LinearLayout(this); selRow.setOrientation(LinearLayout.VERTICAL); c.addView(selRow, lp(12)); drawSel();
        orb = new Orb(this); c.addView(orb, lp(10)); phase = tv("جاهز", 26, TXT, true); phase.setGravity(Gravity.CENTER); c.addView(phase); info = tv("", 14, SUB, false); info.setGravity(Gravity.CENTER); c.addView(info, lp(4));
        btn = tv("▶️ ابدأ", 18, Color.BLACK, true); btn.setGravity(Gravity.CENTER); btn.setPadding(dp(16), dp(16), dp(16), dp(16)); btn.setBackground(bg(TL, 20)); btn.setOnClickListener(v -> toggle()); c.addView(btn, lp(14));
        c.addView(tv("للاسترخاء فقط وليس علاجاً. لو حسيت بدوخة أو ضيق توقف وتنفس بشكل عادي، واستشر طبيباً لو عندك مشاكل في التنفس أو القلب.", 12, SUB, false), lp(14));
        setContentView(sv);
    }
    @Override protected void onPause() { super.onPause(); stop(); }

    void drawSel() { selRow.removeAllViews(); for (int i = 0; i < PAT.length; i++) { final int k = i; boolean on = sel == i; TextView t = tv((String) PAT[i][0], 15, on ? Color.BLACK : TXT, true); t.setPadding(dp(14), dp(11), dp(14), dp(11)); t.setBackground(bg(on ? TL : CARD, 14)); t.setOnClickListener(v -> { if (!run) { sel = k; drawSel(); } }); selRow.addView(t, lp(6)); } }

    void toggle() { if (run) { stop(); return; } run = true; cycles = 0; t0 = System.currentTimeMillis(); lastPhase = -1; btn.setText("⏹️ إيقاف"); btn.setBackground(bg(Color.parseColor("#2F6E73"), 20)); btn.setTextColor(TXT); getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        tick = new Runnable() { public void run() { if (!Main.this.run) return; step(); h.postDelayed(this, 40); } }; h.post(tick); }

    void stop() { run = false; h.removeCallbacksAndMessages(null); getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); if (btn != null) { btn.setText("▶️ ابدأ"); btn.setBackground(bg(TL, 20)); btn.setTextColor(Color.BLACK); if (cycles > 0) phase.setText("أحسنت 🌟"); if (cycles > 0) info.setText(cycles + " دورة تنفس"); orb.s = 0.4f; orb.invalidate(); } }

    void step() {
        Object[] p = PAT[sel]; double[] d = {(int) p[1], (int) p[2], (int) p[3], (int) p[4]}; double total = d[0] + d[1] + d[2] + d[3]; double t = (System.currentTimeMillis() - t0) / 1000.0; cycles = (int) (t / total); double x = t % total; int ph = 0; double acc = 0;
        for (int i = 0; i < 4; i++) { if (d[i] == 0) continue; if (x < acc + d[i]) { ph = i; break; } acc += d[i]; ph = i; } double f = d[ph] == 0 ? 0 : (x - acc) / d[ph]; if (f > 1) f = 1;
        float s = ph == 0 ? (float) (0.4 + 0.6 * f) : ph == 1 ? 1f : ph == 2 ? (float) (1 - 0.6 * f) : 0.4f; orb.s = s; orb.invalidate();
        if (ph != lastPhase) { lastPhase = ph; String[] n = {"شهيق 🌬️", "احبس", "زفير 😮‍💨", "استرح"}; phase.setText(n[ph]); }
        info.setText("متبقي " + (int) Math.ceil(d[ph] - (x - acc)) + " ث   •   الدورات: " + cycles);
    }
}
