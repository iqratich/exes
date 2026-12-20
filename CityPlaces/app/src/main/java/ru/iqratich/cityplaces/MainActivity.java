package ru.iqratich.cityplaces;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import com.google.android.gms.ads.*;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    private final Places places = new Places();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Map<String,String> categories = new LinkedHashMap<>();
    private EditText city, query;
    private Spinner spinner;
    private TextView status;
    private LinearLayout results;
    private Button search, refresh;
    private AdView banner;
    private String categoryCity = "";

    private TextView label(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(0xff183c45);
        return view;
    }

    private Button button(String text, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(action);
        return b;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = column();
        root.setBackgroundColor(0xfff1f8f6);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(pad + insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    pad + insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        ScrollView scroll = new ScrollView(this);
        LinearLayout form = column();
        scroll.addView(form);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        form.addView(label("Где рядом", 28));
        form.addView(label(Places.DEMO ? "Демо • вымышленные места Москвы" : "Данные Foursquare", 14));
        query = new EditText(this);
        query.setHint("Запрос, например кофе");
        query.setSingleLine();
        form.addView(query);
        city = new EditText(this);
        city.setHint("Город");
        city.setSingleLine();
        city.setText("Москва");
        form.addView(city);
        spinner = new Spinner(this);
        form.addView(spinner);
        setCategories(Collections.emptyMap());
        refresh = button("Загрузить категории города", v -> load(true));
        search = button("Поиск", v -> load(false));
        search.setBackgroundColor(0xff00695c);
        search.setTextColor(0xffffffff);
        form.addView(refresh);
        form.addView(search);
        status = label("", 16);
        form.addView(status);
        results = column();
        form.addView(results);
        banner = new AdView(this);
        banner.setAdSize(AdSize.BANNER);
        banner.setAdUnitId("ca-app-pub-3940256099942544/6300978111");
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(-2, -2);
        bannerParams.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(banner, bannerParams);
        setContentView(root);
        MobileAds.initialize(this, init -> runOnUiThread(() -> {
            if (!isDestroyed()) banner.loadAd(new AdRequest.Builder().build());
        }));
        if (Places.DEMO) load(true);
    }

    private void setCategories(Map<String,String> names) {
        categories.clear();
        categories.put("Все категории", "");
        categories.putAll(names);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new ArrayList<>(categories.keySet())));
    }

    private void load(boolean refreshCategories) {
        String near = city.getText().toString().trim();
        if (near.isEmpty()) {
            city.setError("Введите город");
            return;
        }
        if (!near.equalsIgnoreCase(categoryCity)) setCategories(Collections.emptyMap());
        String filter = refreshCategories ? "" : categories.get(spinner.getSelectedItem());
        String text = refreshCategories ? "" : query.getText().toString().trim();
        results.removeAllViews();
        status.setText("Загрузка…");
        search.setEnabled(false);
        refresh.setEnabled(false);
        worker.execute(() -> {
            try {
                JSONArray rows = places.search(near, text, filter);
                Map<String,String> names = Places.categories(rows);
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    if (refreshCategories || categories.size() == 1) {
                        categoryCity = near;
                        setCategories(names);
                    }
                    for (int i = 0; i < rows.length(); i++) showPlace(rows.optJSONObject(i));
                    finishSearch(rows.length() == 0 ? "Ничего не найдено" : "Найдено мест — " + rows.length());
                });
            } catch (Exception e) {
                runOnUiThread(() -> finishSearch("Ошибка поиска. Проверьте город, подключение и ключ API. " + e.getMessage()));
            }
        });
    }

    private void finishSearch(String message) {
        status.setText(message);
        refresh.setEnabled(true);
        search.setEnabled(true);
    }

    private void showPlace(JSONObject place) {
        results.addView(label("\n" + place.optString("name"), 20));
        JSONObject location = place.optJSONObject("location");
        if (location != null) results.addView(label(location.optString("formatted_address"), 15));
        LinearLayout actions = new LinearLayout(this);
        String phone = place.optString("tel");
        if (!place.isNull("tel") && !phone.isEmpty()) {
            actions.addView(button("Позвонить", v -> open(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))));
        }
        Uri site = Uri.parse(place.optString("website"));
        if ("https".equals(site.getScheme()) || "http".equals(site.getScheme())) {
            actions.addView(button("Сайт", v -> open(Intent.ACTION_VIEW, site)));
        }
        results.addView(actions);
    }

    private void open(String action, Uri uri) {
        try {
            startActivity(new Intent(action, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Нет подходящего приложения", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onPause() { banner.pause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); banner.resume(); }
    @Override protected void onDestroy() {
        worker.shutdownNow();
        banner.destroy();
        super.onDestroy();
    }
}
