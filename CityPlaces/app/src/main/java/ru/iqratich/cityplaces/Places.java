package ru.iqratich.cityplaces;

import org.json.*;
import java.io.IOException;
import java.util.*;
import okhttp3.*;

final class Places {
    static final boolean DEMO = BuildConfig.FSQ_KEY.isEmpty();
    private final OkHttpClient client = new OkHttpClient();

    Request request(String city, String query, String category) {
        HttpUrl.Builder url = HttpUrl.get("https://places-api.foursquare.com/places/search")
                .newBuilder().addQueryParameter("near", city)
                .addQueryParameter("limit", "50")
                .addQueryParameter("fields", "name,location,categories,tel,website");
        if (!query.isEmpty()) url.addQueryParameter("query", query);
        if (!category.isEmpty()) url.addQueryParameter("fsq_category_ids", category);
        return new Request.Builder().url(url.build())
                .header("Authorization", "Bearer " + BuildConfig.FSQ_KEY)
                .header("X-Places-Api-Version", "2025-06-17").build();
    }

    JSONArray search(String city, String query, String category) throws IOException, JSONException {
        if (DEMO) return demo(city, query, category);
        try (Response response = client.newCall(request(city, query, category)).execute()) {
            if (!response.isSuccessful()) throw new IOException("Foursquare HTTP " + response.code());
            return new JSONObject(response.body().string()).getJSONArray("results");
        }
    }

    static Map<String,String> categories(JSONArray results) throws JSONException {
        Map<String,String> names = new TreeMap<>();
        for (int i = 0; i < results.length(); i++) {
            JSONArray cats = results.getJSONObject(i).optJSONArray("categories");
            if (cats == null) continue;
            for (int j = 0; j < cats.length(); j++) {
                JSONObject cat = cats.getJSONObject(j);
                String id = cat.optString("fsq_category_id", cat.optString("id"));
                String name = cat.optString("name");
                if (!id.isEmpty() && !name.isEmpty()) names.put(name, id);
            }
        }
        return names;
    }

    static JSONArray demo(String city, String query, String category) throws JSONException {
        JSONArray rows = new JSONArray();
        if (!city.equalsIgnoreCase("Москва")) return rows;
        String[][] data = {{"Кофе на углу", "Кафе"}, {"Север", "Ресторан"}, {"Сад", "Парк"}};
        for (String[] row : data) {
            if (!category.isEmpty() && !category.equals(row[1])) continue;
            if (!(row[0] + " " + row[1]).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;
            JSONObject cat = new JSONObject().put("name", row[1]).put("fsq_category_id", row[1]);
            rows.put(new JSONObject().put("name", row[0]).put("categories", new JSONArray().put(cat))
                    .put("location", new JSONObject().put("formatted_address", "Москва • пример"))
                    .put("tel", "+1 202 555 0142").put("website", "https://example.org"));
        }
        return rows;
    }
}
