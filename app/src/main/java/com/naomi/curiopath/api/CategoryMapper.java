package com.naomi.curiopath.api;

import com.naomi.curiopath.api.model.PlaceDto;
import com.naomi.curiopath.home.Place;
import com.naomi.curiopath.model.CategoryConstants;
import com.naomi.curiopath.model.Interest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CategoryMapper {

    public static List<String> getGoogleTypesForInterest(Interest interest) {
        List<String> types = new ArrayList<>();
        if (interest != null && interest.getName() != null) {
            CategoryConstants.CategoryMeta meta = CategoryConstants.getCategory(interest.getName());
            if (meta != null && meta.getGooglePlaceTypes() != null) {
                types.addAll(meta.getGooglePlaceTypes());
            }
        }
        if (types.isEmpty()) {
            types.add("tourist_attraction");
        }
        return types;
    }

    public static List<String> getGoogleTypesForInterests(List<Interest> selectedInterests) {
        List<String> googleTypes = new ArrayList<>();
        if (selectedInterests == null || selectedInterests.isEmpty()) {
            googleTypes.add("tourist_attraction");
            googleTypes.add("restaurant");
            googleTypes.add("cafe");
            googleTypes.add("museum");
            googleTypes.add("park");
            return googleTypes;
        }

        for (Interest interest : selectedInterests) {
            String key = interest.getName() != null ? interest.getName().toLowerCase() : "";
            CategoryConstants.CategoryMeta meta = CategoryConstants.getCategory(key);
            if (meta != null && meta.getGooglePlaceTypes() != null) {
                for (String type : meta.getGooglePlaceTypes()) {
                    if (!googleTypes.contains(type)) {
                        googleTypes.add(type);
                    }
                }
            }
        }

        if (googleTypes.isEmpty()) {
            googleTypes.add("tourist_attraction");
        }
        return googleTypes;
    }

    public static Place mapDtoToPlace(PlaceDto dto, String fallbackCategory, Map<String, Integer> activityDurations) {
        if (dto == null) return null;

        String id = dto.getId() != null ? dto.getId() : "place_" + System.currentTimeMillis();

        String name = "Recommended Spot";
        if (dto.getDisplayName() != null && dto.getDisplayName().getText() != null) {
            name = dto.getDisplayName().getText();
        }

        String categoryKey = fallbackCategory != null ? fallbackCategory.toLowerCase() : "activities";
        if (dto.getPrimaryType() != null) {
            categoryKey = mapGoogleTypeToCategoryKey(dto.getPrimaryType());
        }

        CategoryConstants.CategoryMeta meta = CategoryConstants.getCategory(categoryKey);
        if (meta == null) {
            meta = CategoryConstants.getCategory("activities");
        }

        // Build Rich Description
        StringBuilder descBuilder = new StringBuilder();
        if (meta != null && meta.getDefaultDescription() != null) {
            descBuilder.append(meta.getDefaultDescription());
        } else {
            descBuilder.append("Discover this popular local destination");
        }

        if (dto.getRating() != null) {
            descBuilder.append(" · Rated ").append(dto.getRating());
        }

        if (dto.getCurrentOpeningHours() != null && dto.getCurrentOpeningHours().getOpenNow() != null) {
            boolean openNow = dto.getCurrentOpeningHours().getOpenNow();
            descBuilder.append(openNow ? " · Open now" : " · Closed");
        }

        String description = descBuilder.toString();

        // 3-Step Cost Estimation Procedure
        double minCost;
        double maxCost;
        boolean isEstimated;

        if (dto.getPriceRange() != null && (dto.getPriceRange().getStartPrice() != null || dto.getPriceRange().getEndPrice() != null)) {
            // Step 1: Price range from Google (exact source, not estimated)
            double start = dto.getPriceRange().getStartPrice() != null ? dto.getPriceRange().getStartPrice().toDoubleAmount() : 0.0;
            double end = dto.getPriceRange().getEndPrice() != null ? dto.getPriceRange().getEndPrice().toDoubleAmount() : start;
            minCost = Math.min(start, end);
            maxCost = Math.max(start, end);
            isEstimated = false;
        } else if (dto.getPriceLevel() != null && !dto.getPriceLevel().trim().isEmpty()) {
            // Step 2: Price level from Google adjusted by category multiplier
            String level = dto.getPriceLevel().toUpperCase();
            double baseMin = meta != null ? meta.getMinCostUSD() : 15.0;
            double baseMax = meta != null ? meta.getMaxCostUSD() : 50.0;
            double mult = 1.0;

            if (level.contains("INEXPENSIVE") || "1".equals(level)) {
                mult = meta != null ? meta.getInexpensiveMultiplier() : 0.6;
            } else if (level.contains("MODERATE") || "2".equals(level)) {
                mult = meta != null ? meta.getModerateMultiplier() : 1.0;
            } else if (level.contains("EXPENSIVE") && !level.contains("VERY")) {
                mult = meta != null ? meta.getExpensiveMultiplier() : 1.6;
            } else if (level.contains("VERY_EXPENSIVE") || "4".equals(level)) {
                mult = meta != null ? meta.getVeryExpensiveMultiplier() : 2.5;
            } else if (level.contains("FREE") || "0".equals(level)) {
                mult = 0.0;
            }

            minCost = baseMin * mult;
            maxCost = baseMax * mult;
            isEstimated = true;
        } else {
            // Step 3: Default category range in Chicago
            minCost = meta != null ? meta.getMinCostUSD() : 15.0;
            maxCost = meta != null ? meta.getMaxCostUSD() : 50.0;
            isEstimated = true;
        }

        // Visit time preference (safely casting from Number / Long to int)
        int durationMinutes = meta != null ? meta.getDefaultDurationMinutes() : 60;
        if (activityDurations != null && meta != null && activityDurations.containsKey(meta.getKey().toLowerCase())) {
            Object rawDuration = activityDurations.get(meta.getKey().toLowerCase());
            if (rawDuration instanceof Number) {
                int customDuration = ((Number) rawDuration).intValue();
                if (customDuration > 0) {
                    durationMinutes = customDuration;
                }
            }
        }

        double lat = 41.8781; // Chicago center default
        double lng = -87.6298;
        if (dto.getLocation() != null) {
            lat = dto.getLocation().getLatitude();
            lng = dto.getLocation().getLongitude();
        }

        String displayName = meta != null ? meta.getDisplayName() : "Activities";
        return new Place(id, name, description, displayName, minCost, maxCost, isEstimated, "USD", durationMinutes, lat, lng);
    }

    private static String mapGoogleTypeToCategoryKey(String googleType) {
        if (googleType == null) return "activities";
        String lower = googleType.toLowerCase();

        if (lower.contains("cafe") || lower.contains("coffee") || lower.contains("bakery")) return "cafes";
        if (lower.contains("restaurant") || lower.contains("food") || lower.contains("meal")) return "food";
        if (lower.contains("book") || lower.contains("library")) return "books";
        if (lower.contains("museum") || lower.contains("art_gallery")) return "museums";
        if (lower.contains("park") || lower.contains("nature") || lower.contains("hiking")) return "nature";
        if (lower.contains("store") || lower.contains("mall") || lower.contains("market")) return "shopping";
        if (lower.contains("theater") || lower.contains("art")) return "arts";
        if (lower.contains("amusement") || lower.contains("movie") || lower.contains("entertainment")) return "entertainment";
        if (lower.contains("bar") || lower.contains("club") || lower.contains("night")) return "nightlife";
        if (lower.contains("spa") || lower.contains("gym") || lower.contains("wellness")) return "wellness";
        if (lower.contains("church") || lower.contains("landmark") || lower.contains("history")) return "history";

        return "activities";
    }
}
