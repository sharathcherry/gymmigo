package com.gymmigo.app.data.remote;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * Retrofit service interface for LLM API calls.
 * Configured for NVIDIA API endpoint (OpenAI-compatible).
 */
public interface LlmApiService {

    /**
     * Generate a chat completion using the LLM.
     * 
     * @param authorization The Bearer token for authentication
     * @param request       The chat completion request
     * @return The LLM response
     */
    @POST("chat/completions")
    Call<LlmResponse> generateCompletion(
            @Header("Authorization") String authorization,
            @Body LlmRequest request);
}
