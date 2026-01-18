package com.example.appentrenamientov2.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
/**
 * Gestion de la conexion con Supabase.
 */
object SupabaseClient {

    private const val SUPABASE_URL = "https://wpwdrrpxqildjeczhtsr.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_HkBrWackCToz-GImMG7GEQ_v4X1bbaV"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth) {
            flowType = FlowType.PKCE
            scheme = "app"
            host = "supabase.com"
        }
        install(Postgrest)
    }
}