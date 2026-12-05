package com.naomi.curiopath.home;

import java.util.ArrayList;
import java.util.List;

public class SampleData {
    public static List<Place> getSamplePlaces() {
        List<Place> places = new ArrayList<>();
        places.add(new Place("chicago_cafe_1", "Intelligentsia Coffee", "A cozy spot to relax with a drink · Rated 4.7 · Open until 7 PM", "Cafés", 3.0, 10.0, true, "USD", 50, 41.8825, -87.6233));
        places.add(new Place("chicago_food_1", "Lou Malnati's Pizzeria", "A delightful place to enjoy great food and dining · Rated 4.6 · Open until 11 PM", "Food", 15.0, 50.0, true, "USD", 60, 41.8902, -87.6264));
        places.add(new Place("chicago_books_1", "Myopic Books", "A quiet literary haven filled with stories · Rated 4.8 · Open until 9 PM", "Books", 0.0, 25.0, true, "USD", 45, 41.9103, -87.6775));
        places.add(new Place("chicago_museums_1", "Art Institute of Chicago", "A cultural exhibition showcasing history and art · Rated 4.8 · Open until 5 PM", "Museums", 25.0, 35.0, false, "USD", 90, 41.8796, -87.6237));
        return places;
    }
}
