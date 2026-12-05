package com.naomi.curiopath.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryConstants {

    public static class CategoryMeta {
        private final String key;
        private final String displayName;
        private final String icon;
        private final int defaultDurationMinutes;
        private final double minCostUSD;
        private final double maxCostUSD;
        private final double inexpensiveMultiplier;
        private final double moderateMultiplier;
        private final double expensiveMultiplier;
        private final double veryExpensiveMultiplier;
        private final String defaultDescription;
        private final List<String> googlePlaceTypes;

        public CategoryMeta(String key, String displayName, String icon, int defaultDurationMinutes,
                            double minCostUSD, double maxCostUSD,
                            double inexpensiveMultiplier, double moderateMultiplier,
                            double expensiveMultiplier, double veryExpensiveMultiplier,
                            String defaultDescription, List<String> googlePlaceTypes) {
            this.key = key;
            this.displayName = displayName;
            this.icon = icon;
            this.defaultDurationMinutes = defaultDurationMinutes;
            this.minCostUSD = minCostUSD;
            this.maxCostUSD = maxCostUSD;
            this.inexpensiveMultiplier = inexpensiveMultiplier;
            this.moderateMultiplier = moderateMultiplier;
            this.expensiveMultiplier = expensiveMultiplier;
            this.veryExpensiveMultiplier = veryExpensiveMultiplier;
            this.defaultDescription = defaultDescription;
            this.googlePlaceTypes = googlePlaceTypes;
        }

        public String getKey() { return key; }
        public String getDisplayName() { return displayName; }
        public String getIcon() { return icon; }
        public int getDefaultDurationMinutes() { return defaultDurationMinutes; }
        public double getMinCostUSD() { return minCostUSD; }
        public double getMaxCostUSD() { return maxCostUSD; }
        public double getInexpensiveMultiplier() { return inexpensiveMultiplier; }
        public double getModerateMultiplier() { return moderateMultiplier; }
        public double getExpensiveMultiplier() { return expensiveMultiplier; }
        public double getVeryExpensiveMultiplier() { return veryExpensiveMultiplier; }
        public String getDefaultDescription() { return defaultDescription; }
        public List<String> getGooglePlaceTypes() { return googlePlaceTypes; }
    }

    private static final Map<String, CategoryMeta> CATEGORIES = new HashMap<>();

    static {
        // 1. Cafés
        List<String> cafeTypes = new ArrayList<>();
        cafeTypes.add("cafe");
        cafeTypes.add("coffee_shop");
        cafeTypes.add("bakery");
        CATEGORIES.put("cafes", new CategoryMeta(
                "cafes", "Cafés", "☕", 50, 3.0, 10.0,
                0.6, 1.0, 1.6, 2.5,
                "A cozy spot to relax with a drink", cafeTypes
        ));

        // 2. Food
        List<String> foodTypes = new ArrayList<>();
        foodTypes.add("restaurant");
        foodTypes.add("mexican_restaurant");
        foodTypes.add("meal_takeaway");
        CATEGORIES.put("food", new CategoryMeta(
                "food", "Food", "🍽️", 60, 15.0, 50.0,
                0.6, 1.0, 1.6, 2.5,
                "A delightful place to enjoy great food and dining", foodTypes
        ));

        // 3. Books
        List<String> bookTypes = new ArrayList<>();
        bookTypes.add("book_store");
        bookTypes.add("library");
        CATEGORIES.put("books", new CategoryMeta(
                "books", "Books", "📚", 45, 0.0, 25.0,
                0.6, 1.0, 1.6, 2.5,
                "A quiet literary haven filled with stories", bookTypes
        ));

        // 4. Museums
        List<String> museumsTypes = new ArrayList<>();
        museumsTypes.add("museum");
        museumsTypes.add("art_gallery");
        CATEGORIES.put("museums", new CategoryMeta(
                "museums", "Museums", "🏛️", 90, 15.0, 35.0,
                0.6, 1.0, 1.6, 2.5,
                "A cultural exhibition showcasing history and art", museumsTypes
        ));

        // 5. Nature
        List<String> natureTypes = new ArrayList<>();
        natureTypes.add("park");
        natureTypes.add("national_park");
        natureTypes.add("hiking_area");
        CATEGORIES.put("nature", new CategoryMeta(
                "nature", "Nature", "🌿", 60, 0.0, 0.0,
                0.6, 1.0, 1.6, 2.5,
                "A serene outdoor green space to unwind", natureTypes
        ));

        // 6. Shopping
        List<String> shoppingTypes = new ArrayList<>();
        shoppingTypes.add("shopping_mall");
        shoppingTypes.add("clothing_store");
        shoppingTypes.add("market");
        CATEGORIES.put("shopping", new CategoryMeta(
                "shopping", "Shopping", "🛍️", 60, 10.0, 100.0,
                0.6, 1.0, 1.6, 2.5,
                "A vibrant shopping destination with unique finds", shoppingTypes
        ));

        // 7. Arts
        List<String> artsTypes = new ArrayList<>();
        artsTypes.add("art_gallery");
        artsTypes.add("performing_arts_theater");
        CATEGORIES.put("arts", new CategoryMeta(
                "arts", "Arts", "🎨", 60, 10.0, 40.0,
                0.6, 1.0, 1.6, 2.5,
                "A creative venue celebrating visual and performing arts", artsTypes
        ));

        // 8. Entertainment
        List<String> entTypes = new ArrayList<>();
        entTypes.add("amusement_park");
        entTypes.add("movie_theater");
        entTypes.add("tourist_attraction");
        CATEGORIES.put("entertainment", new CategoryMeta(
                "entertainment", "Entertainment", "🎬", 120, 20.0, 60.0,
                0.6, 1.0, 1.6, 2.5,
                "An exciting venue for fun and entertainment", entTypes
        ));

        // 9. Nightlife
        List<String> nightTypes = new ArrayList<>();
        nightTypes.add("bar");
        nightTypes.add("night_club");
        CATEGORIES.put("nightlife", new CategoryMeta(
                "nightlife", "Nightlife", "🍸", 180, 25.0, 80.0,
                0.6, 1.0, 1.6, 2.5,
                "A lively spot to enjoy drinks and evening atmosphere", nightTypes
        ));

        // 10. Wellness
        List<String> wellTypes = new ArrayList<>();
        wellTypes.add("spa");
        wellTypes.add("gym");
        CATEGORIES.put("wellness", new CategoryMeta(
                "wellness", "Wellness", "🧘", 100, 30.0, 120.0,
                0.6, 1.0, 1.6, 2.5,
                "A relaxing wellness retreat for body and mind", wellTypes
        ));

        // 11. History
        List<String> histTypes = new ArrayList<>();
        histTypes.add("historical_landmark");
        histTypes.add("place_of_worship");
        histTypes.add("church");
        CATEGORIES.put("history", new CategoryMeta(
                "history", "History", "🏰", 60, 0.0, 15.0,
                0.6, 1.0, 1.6, 2.5,
                "A historic landmark rich in heritage", histTypes
        ));

        // 12. Activities
        List<String> actTypes = new ArrayList<>();
        actTypes.add("tourist_attraction");
        actTypes.add("sports_complex");
        actTypes.add("amusement_center");
        CATEGORIES.put("activities", new CategoryMeta(
                "activities", "Activities", "🎯", 80, 15.0, 50.0,
                0.6, 1.0, 1.6, 2.5,
                "An engaging activity spot for memorable experiences", actTypes
        ));
    }

    public static CategoryMeta getCategory(String key) {
        if (key == null) return null;
        return CATEGORIES.get(key.toLowerCase());
    }

    public static List<CategoryMeta> getAllCategories() {
        return new ArrayList<>(CATEGORIES.values());
    }

    public static int getDefaultDuration(String key) {
        CategoryMeta meta = getCategory(key);
        return meta != null ? meta.getDefaultDurationMinutes() : 60;
    }
}
