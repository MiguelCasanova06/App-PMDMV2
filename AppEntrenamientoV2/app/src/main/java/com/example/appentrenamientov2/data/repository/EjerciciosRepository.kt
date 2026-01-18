package com.example.appentrenamientov2.data.repository

import android.util.Log
import com.example.appentrenamientov2.data.SupabaseClient
import com.example.appentrenamientov2.data.model.Ejercicio
import io.github.jan.supabase.postgrest.postgrest

/**
 * Repositorio para manejar los ejercicios.
 */
object EjerciciosRepository {

    suspend fun getAll():List<Ejercicio>{
        return try{
            SupabaseClient.client.postgrest
                .from("ejercicios")
                .select()
                .decodeList<Ejercicio>()
        }catch(e:Exception){
            Log.e("EjerciciosRepo","Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun getByMusculo(musculo:String):List<Ejercicio>{
        return try{
            SupabaseClient.client.postgrest
                .from("ejercicios")
                .select{
                    filter{
                        eq("musculo",musculo)
                    }
                }
                .decodeList<Ejercicio>()
        }catch(e:Exception){
            Log.e("EjerciciosRepo","Error: ${e.message}")
            emptyList()
        }
    }
}
