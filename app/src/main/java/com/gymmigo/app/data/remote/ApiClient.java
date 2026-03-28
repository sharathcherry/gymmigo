package com.gymmigo.app.data.remote;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * API client configuration for LLM service.
 * Uses NVIDIA API endpoint (OpenAI-compatible).
 */
public class ApiClient {

    // NVIDIA API base URL
    private static final String BASE_URL = "https://integrate.api.nvidia.com/v1/";

    private static volatile Retrofit retrofit = null;
    private static volatile LlmApiService llmApiService = null;

    private ApiClient() {
        // Private constructor to prevent instantiation
    }

    /**
     * Get OkHttpClient with logging and timeout configuration.
     */
    private static OkHttpClient getOkHttpClient() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        return new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Get Retrofit instance.
     */
    private static Retrofit getRetrofit() {
        if (retrofit == null) {
            synchronized (ApiClient.class) {
                if (retrofit == null) {
                    retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(getOkHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit;
    }

    /**
     * Get LLM API service instance.
     */
    public static LlmApiService getLlmApiService() {
        if (llmApiService == null) {
            synchronized (ApiClient.class) {
                if (llmApiService == null) {
                    llmApiService = getRetrofit().create(LlmApiService.class);
                }
            }
        }
        return llmApiService;
    }

    /**
     * Format API key as Bearer token.
     */
    public static String formatBearerToken(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            return "";
        }
        return "Bearer " + apiKey;
    }
}
