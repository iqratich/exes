package ru.iqratich.cityplaces;

import okhttp3.HttpUrl;
import org.json.JSONArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlacesTest {
    @Test public void searchEncodesFilters() {
        HttpUrl url = new Places().request("Нижний Новгород", "чай & кофе", "abc").url();
        assertEquals("Нижний Новгород", url.queryParameter("near"));
        assertEquals("чай & кофе", url.queryParameter("query"));
        assertEquals("abc", url.queryParameter("fsq_category_ids"));
        assertNull(new Places().request("Москва", "", "").url().queryParameter("fsq_category_ids"));
    }

    @Test public void categoriesSkipMissingAndMergeDuplicates() throws Exception {
        JSONArray rows = new JSONArray("[{}, {categories:[{name:'Cafe',fsq_category_id:'abc'}]},"
                + "{categories:[{name:'Cafe',fsq_category_id:'abc'}]}]");
        assertEquals(1, Places.categories(rows).size());
        assertEquals("abc", Places.categories(rows).get("Cafe"));
    }

    @Test public void demoFiltersAndEmptyResults() throws Exception {
        assertEquals(3, Places.demo("Москва", "", "").length());
        assertEquals(1, Places.demo("Москва", "КОФЕ", "Кафе").length());
        assertEquals(0, Places.demo("Москва", "кофе", "Парк").length());
        assertEquals(0, Places.demo("Омск", "", "").length());
    }
}
