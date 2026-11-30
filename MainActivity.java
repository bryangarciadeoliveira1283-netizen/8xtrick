package com.raroxt.xtrick;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(13, 15, 22);
    private final int PANEL = Color.rgb(27, 30, 42);
    private final int ACCENT = Color.rgb(130, 92, 255);
    private final int WHITE = Color.WHITE;
    private EditText brand, model, refresh;
    private SeekBar[] bars = new SeekBar[5];
    private TextView[] values = new TextView[5];
    private final String[] names = {"Geral", "Ponto vermelho", "Mira 2x", "Mira 4x", "Botão de olhar"};
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("8xtrick", MODE_PRIVATE);
        buildScreen();
        loadValues();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextColor(WHITE); t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(18, 14, 18, 14);
        l.setBackground(shape(PANEL, 22));
        return l;
    }

    private void addGap(LinearLayout parent, int h) {
        Space s = new Space(this);
        parent.addView(s, new LinearLayout.LayoutParams(1, h));
    }

    private EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextColor(WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setHint(hint);
        e.setInputType(type);
        e.setPadding(14, 9, 14, 9);
        e.setBackground(shape(Color.rgb(43, 46, 61), 14));
        return e;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(WHITE);
        b.setAllCaps(false);
        b.setBackground(shape(ACCENT, 18));
        return b;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(18, 28, 18, 28);
        scroll.addView(page);

        TextView title = text("8xTrick", 30, true);
        title.setGravity(Gravity.CENTER);
        page.addView(title);
        TextView sub = text("Ajuste manual de sensibilidade", 14, false);
        sub.setTextColor(Color.LTGRAY); sub.setGravity(Gravity.CENTER);
        page.addView(sub);
        addGap(page, 22);

        LinearLayout device = column();
        device.addView(text("SEU CELULAR", 17, true));
        addGap(device, 8);
        brand = field("Marca (ex.: Samsung, Xiaomi, Motorola)", InputType.TYPE_CLASS_TEXT);
        model = field("Modelo (ex.: Galaxy A55, Redmi Note 13)", InputType.TYPE_CLASS_TEXT);
        refresh = field("Taxa de atualização em Hz (ex.: 60, 90, 120)", InputType.TYPE_CLASS_NUMBER);
        device.addView(brand); addGap(device, 8);
        device.addView(model); addGap(device, 8);
        device.addView(refresh);
        page.addView(device);
        addGap(page, 16);

        LinearLayout settings = column();
        settings.addView(text("SENSIBILIDADE PERSONALIZADA", 17, true));
        TextView hint = text("Arraste cada controle. Os valores são sugestões para ajuste manual no jogo.", 12, false);
        hint.setTextColor(Color.LTGRAY);
        settings.addView(hint);
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            addGap(settings, 10);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView name = text(names[i], 14, true);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            values[i] = text("100", 14, true);
            row.addView(values[i]);
            settings.addView(row);
            bars[i] = new SeekBar(this);
            bars[i].setMax(200);
            bars[i].setProgress(100);
            bars[i].setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    values[index].setText(String.valueOf(progress));
                }
                public void onStartTrackingTouch(SeekBar seekBar) {}
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
            settings.addView(bars[i]);
        }
        page.addView(settings);
        addGap(page, 16);

        Button generate = button("Gerar sugestão para meu celular");
        page.addView(generate, new LinearLayout.LayoutParams(-1, 54));
        generate.setOnClickListener(v -> generatePreset());

        addGap(page, 10);
        Button save = button("Salvar configuração");
        page.addView(save, new LinearLayout.LayoutParams(-1, 54));
        save.setOnClickListener(v -> saveValues());

        addGap(page, 10);
        Button reset = button("Restaurar valores padrão");
        page.addView(reset, new LinearLayout.LayoutParams(-1, 54));
        reset.setOnClickListener(v -> {
            for (int i = 0; i < bars.length; i++) bars[i].setProgress(100);
            Toast.makeText(this, "Valores restaurados.", Toast.LENGTH_SHORT).show();
        });

        addGap(page, 18);
        LinearLayout credits = column();
        credits.addView(text("CRÉDITOS", 17, true));
        addGap(credits, 6);
        credits.addView(text("Criada pelo 7   raroXT", 15, false));
        page.addView(credits);
        addGap(page, 12);
        TextView foot = text("O 8xTrick não altera o Free Fire nem controla a mira. Aplique os valores manualmente nas configurações do jogo.", 11, false);
        foot.setTextColor(Color.LTGRAY);
        foot.setGravity(Gravity.CENTER);
        page.addView(foot);
        setContentView(scroll);
    }

    private void generatePreset() {
        String hzText = refresh.getText().toString().trim();
        int hz = 60;
        try { hz = Integer.parseInt(hzText); } catch (Exception ignored) {}
        if (hz < 30) hz = 60;
        if (hz > 240) hz = 240;

        // Heuristic starting values only; the user fine-tunes them in-game.
        float factor = 1.0f + Math.min(0.12f, Math.max(0f, (hz - 60) / 1500f));
        int[] base = {185, 175, 165, 150, 140};
        for (int i = 0; i < bars.length; i++) {
            int value = Math.min(200, Math.round(base[i] * factor));
            bars[i].setProgress(value);
        }
        Toast.makeText(this, "Sugestão criada. Teste e ajuste no treinamento.", Toast.LENGTH_LONG).show();
    }

    private void saveValues() {
        SharedPreferences.Editor e = prefs.edit();
        e.putString("brand", brand.getText().toString());
        e.putString("model", model.getText().toString());
        e.putString("refresh", refresh.getText().toString());
        for (int i = 0; i < bars.length; i++) e.putInt("v" + i, bars[i].getProgress());
        e.apply();
        Toast.makeText(this, "Configuração salva neste aparelho.", Toast.LENGTH_SHORT).show();
    }

    private void loadValues() {
        brand.setText(prefs.getString("brand", ""));
        model.setText(prefs.getString("model", ""));
        refresh.setText(prefs.getString("refresh", ""));
        for (int i = 0; i < bars.length; i++) bars[i].setProgress(prefs.getInt("v" + i, 100));
    }
}
