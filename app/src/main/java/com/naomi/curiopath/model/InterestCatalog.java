package com.naomi.curiopath.model;

import java.util.ArrayList;
import java.util.List;

public class InterestCatalog {

    public static List<Interest> getCategories() {
        List<Interest> categories = new ArrayList<>();
        categories.add(new Interest("cafes", "Cafés", "☕"));
        categories.add(new Interest("food", "Food", "🍽️"));
        categories.add(new Interest("books", "Books", "📚"));
        categories.add(new Interest("museums", "Museums", "🏛️"));
        categories.add(new Interest("nature", "Nature", "🌿"));
        categories.add(new Interest("shopping", "Shopping", "🛍️"));
        categories.add(new Interest("arts", "Arts", "🎨"));
        categories.add(new Interest("entertainment", "Entertainment", "🎬"));
        categories.add(new Interest("nightlife", "Nightlife", "🍸"));
        categories.add(new Interest("wellness", "Wellness", "🧘"));
        categories.add(new Interest("history", "History", "🏰"));
        categories.add(new Interest("activities", "Activities", "🎯"));
        return categories;
    }

    public static Interest getInterestById(String id) {
        if (id == null) return null;
        for (Interest interest : getCategories()) {
            if (interest.getId().equalsIgnoreCase(id) || interest.getName().equalsIgnoreCase(id)) {
                return interest;
            }
        }
        return null;
    }
}
