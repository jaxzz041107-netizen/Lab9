package com.example.testbarcode;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    @GET("opendosm?id=cpi_core")
    Call<List<PriceData>> getPrices();
}
