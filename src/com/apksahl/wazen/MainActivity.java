package com.apksahl.wazen;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

/** الوزن المثالي وكتلة الجسم — APKSahl. BMI، نطاق الوزن الصحي، الوزن المثالي، السعرات اليومية والسوائل. */
public class MainActivity extends Activity {
    private Ui u;
    private EditText w, h, age;
    private boolean male = true;
    private int act = 2; // 0 قليل 1 خفيف 2 متوسط 3 نشط 4 شديد
    private TextView big, cat, sub, hint;
    private LinearLayout out, res;
    private final TextView[] vals = new TextView[6];
    private TextView[] actChips = new TextView[5];
    private TextView chipM, chipF;
    private static final double[] FACT = {1.2, 1.375, 1.55, 1.725, 1.9};
    private static final String[] ACT = {"قليل", "خفيف", "متوسط", "نشط", "شديد"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        int c1 = 0xFF0F6B7A, c2 = 0xFF2BB3A3;
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "الوزن المثالي", "احسب مؤشر كتلة الجسم، ونطاق وزنك الصحي، وسعراتك اليومية، وحاجتك للماء.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        card.addView(u.tv("بياناتك", 16, u.ink, true));

        LinearLayout rg = u.row();
        rg.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        w = u.input("الوزن (كغ)", true);
        h = u.input("الطول (سم)", true);
        LinearLayout.LayoutParams p1 = u.weight(1f); p1.setMarginEnd(u.dp(8));
        rg.addView(w, p1); rg.addView(h, u.weight(1f));
        card.addView(rg, u.match(12));

        LinearLayout rg2 = u.row();
        rg2.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        age = u.input("العمر (سنة)", true);
        EditText sp = u.input("", false); sp.setVisibility(View.GONE);
        LinearLayout.LayoutParams p2 = u.weight(1f); p2.setMarginEnd(u.dp(8));
        rg2.addView(age, p2);
        chipM = u.chip("ذكر", true, c1); chipF = u.chip("أنثى", false, c1);
        LinearLayout.LayoutParams cm = u.wrap(0); cm.setMarginEnd(u.dp(8));
        LinearLayout.LayoutParams cf = u.wrap(0); cf.setMarginEnd(u.dp(8));
        rg2.addView(chipM, cm); rg2.addView(chipF, cf);
        card.addView(rg2, u.match(10));
        chipM.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { male = true; syncGender(); } });
        chipF.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { male = false; syncGender(); } });

        card.addView(u.tv("مستوى النشاط اليومي", 13.5f, u.muted, false), u.match(12));
        LinearLayout ar = u.row();
        ar.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            actChips[i] = u.chip(ACT[i], i == act, c1);
            actChips[i].setTextSize(12.5f);
            actChips[i].setPadding(u.dp(6), u.dp(8), u.dp(6), u.dp(8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.setMarginStart(u.dp(4));
            ar.addView(actChips[i], lp);
            actChips[i].setOnClickListener(new View.OnClickListener() { public void onClick(View v) { act = idx; for (int k = 0; k < 5; k++) styleChip(actChips[k], k == act, c1); } });
        }
        card.addView(ar, u.match(8));
        hint = u.tv("الوزن بالكيلوغرام والطول بالسنتيمتر. مثال: 72 و 175", 12.5f, u.muted, false);
        card.addView(hint, u.match(10));
        TextView btn = u.button("احسب", c1, c2);
        card.addView(btn);
        body.addView(card);

        out = u.col();
        out.setBackground(u.rd(u.dark, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(View.GONE);
        out.addView(u.tv("مؤشر كتلة الجسم BMI", 13, 0xFF8FD9CE, true));
        big = u.tv("", 34, 0xFFFFFFFF, true);
        out.addView(big, u.match(2));
        cat = u.tv("", 15, 0xFFE9C46A, true);
        out.addView(cat, u.match(4));
        sub = u.tv("", 13, 0xFFCFE8E3, false);
        out.addView(sub, u.match(8));
        body.addView(out);

        res = u.card();
        res.addView(u.tv("نتائجك", 16, u.ink, true));
        res.addView(u.divider());
        String[] keys = {"نطاق الوزن الصحي لطولك", "الوزن المثالي (معادلة ديفين)", "معدل الأيض الأساسي BMR", "سعرات يومية للحفاظ على الوزن", "لخسارة الوزن (أقل بـ500 سعرة)", "الماء اليومي (35 مل/كغ)"};
        for (int i = 0; i < keys.length; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            r.addView(u.tv(keys[i], 13.5f, u.muted, false), u.weight(1f));
            vals[i] = u.tv("—", 14, u.ink, true);
            r.addView(vals[i]);
            res.addView(r);
        }
        res.setVisibility(View.GONE);
        body.addView(res);

        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private void styleChip(TextView t, boolean on, int accent) {
        t.setTextColor(on ? 0xFFFFFFFF : u.ink);
        t.setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        t.setBackground(on ? u.rd(accent, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
    }

    private void syncGender() {
        chipM.setTextColor(male ? 0xFFFFFFFF : u.ink); chipM.setTypeface(male ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        chipM.setBackground(male ? u.rd(0xFF0F6B7A, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        chipF.setTextColor(!male ? 0xFFFFFFFF : u.ink); chipF.setTypeface(!male ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        chipF.setBackground(!male ? u.rd(0xFF0F6B7A, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
    }

    private void calc() {
        double ww = Ui.parse(w.getText().toString()), hh = Ui.parse(h.getText().toString()), aa = Ui.parse(age.getText().toString());
        if (Double.isNaN(ww) || Double.isNaN(hh) || Double.isNaN(aa)) { hint.setText("أدخل الوزن والطول والعمر بالأرقام."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        if (ww < 20 || ww > 400 || hh < 80 || hh > 250 || aa < 5 || aa > 120) { hint.setText("تأكد من القيم: الوزن 20–400 كغ، الطول 80–250 سم، العمر 5–120 سنة."); hint.setTextColor(u.bad); return; }
        hint.setText("الوزن بالكيلوغرام والطول بالسنتيمتر. مثال: 72 و 175"); hint.setTextColor(u.muted);
        double hm = hh / 100.0;
        double bmi = ww / (hm * hm);
        String c; int cc;
        if (bmi < 16) { c = "نحافة شديدة"; cc = 0xFFD97757; }
        else if (bmi < 18.5) { c = "نحافة"; cc = 0xFFD9A441; }
        else if (bmi < 25) { c = "وزن مثالي — حافظ عليه"; cc = 0xFF6FD08C; }
        else if (bmi < 30) { c = "زيادة في الوزن"; cc = 0xFFE9C46A; }
        else if (bmi < 35) { c = "سمنة درجة أولى"; cc = 0xFFE08A5B; }
        else if (bmi < 40) { c = "سمنة درجة ثانية"; cc = 0xFFE06C5B; }
        else { c = "سمنة شديدة (درجة ثالثة)"; cc = 0xFFE05252; }
        big.setText(Ui.num(bmi, 1));
        cat.setText(c); cat.setTextColor(cc);
        double lo = 18.5 * hm * hm, hi = 24.9 * hm * hm;
        double ideal = (male ? 50 : 45.5) + 0.9 * (hh - 152);
        if (ideal < 0) ideal = hi;
        double bmr = 10 * ww + 6.25 * hh - 5 * aa + (male ? 5 : -161);
        double tdee = bmr * FACT[act];
        sub.setText("الوزن المثالي التقريبي: " + Ui.num(ideal, 1) + " كغ  •  نطاقك الصحي: " + Ui.num(lo, 1) + " – " + Ui.num(hi, 1) + " كغ");
        vals[0].setText(Ui.num(lo, 1) + " – " + Ui.num(hi, 1) + " كغ");
        vals[1].setText(Ui.num(ideal, 1) + " كغ");
        vals[2].setText(Ui.ints(Math.round(bmr)) + " سعرة");
        vals[3].setText(Ui.ints(Math.round(tdee)) + " سعرة");
        vals[4].setText(Ui.ints(Math.round(Math.max(tdee - 500, male ? 1500 : 1200))) + " سعرة");
        vals[5].setText(Ui.num(ww * 35 / 1000.0, 1) + " لتر");
        out.setVisibility(View.VISIBLE); res.setVisibility(View.VISIBLE);
    }
}
