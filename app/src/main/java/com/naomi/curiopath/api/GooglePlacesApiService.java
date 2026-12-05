package com.naomi.curiopath.api;

import com.naomi.curiopath.api.model.NearbySearchRequest;
import com.naomi.curiopath.api.model.NearbySearchResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface GooglePlacesApiService {

    @POST("v1/places:searchNearby")
    @Headers({
            "Content-Type: application/json",
            "X-Goog-FieldMask: places.id,places.displayName,places.formattedAddress,places.editorialSummary,places.primaryType,places.types,places.location,places.priceLevel,places.priceRange,places.rating,places.currentOpeningHours"
    })
    Call<NearbySearchResponse> searchNearby(
            @Header("X-Goog-Api-Key") String apiKey,
            @Body NearbySearchRequest request
    );
}
