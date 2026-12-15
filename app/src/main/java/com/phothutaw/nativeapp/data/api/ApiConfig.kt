package com.phothutaw.nativeapp.data.api

object ApiConfig {
    // Pho Thu Taw remote server (Render free tier).
    // NOTE: free tier sleeps after ~15 min idle; first request may take 30-60s (cold start).
    const val BASE_URL = "https://pho-thu-taw.onrender.com/"
    const val API_555 = "api555"
    const val AUTH_LOGIN = "api/auth/login"
    const val ME = "api/me"
    const val PUSH = "api/push"
}
