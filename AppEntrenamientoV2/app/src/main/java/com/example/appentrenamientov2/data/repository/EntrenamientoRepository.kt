package com.example.appentrenamientov2.data.repository

import android.util.Log
import com.example.appentrenamientov2.data.SupabaseClient
import com.example.appentrenamientov2.data.model.EntrenamientoRealizado
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

/**
 * Repositorio para manejar los entrenamientos realizados.
 */
object EntrenamientoRepository {

    suspend fun getAll():List<EntrenamientoRealizado>{
        return try{
            SupabaseClient.client.postgrest
                .from("entrenamientos_realizados")
                .select(Columns.raw("*, ejercicio: ejercicios(*)")){
                    order("fecha",Order.DESCENDING)
                }
                .decodeList<EntrenamientoRealizado>()
        }catch(e:Exception){
            Log.e("EntrenamientoRepo","Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun getBySesion(sesionId:Int):List<EntrenamientoRealizado>{
        return try{
            SupabaseClient.client.postgrest
                .from("entrenamientos_realizados")
                .select(Columns.raw("*, ejercicio:ejercicios(*)")){
                    filter{
                        eq("sesion_id",sesionId)
                    }
                }
                .decodeList<EntrenamientoRealizado>()
        }catch(e:Exception){
            Log.e("EntrenamientoRepo","Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun insert(entrenamiento:EntrenamientoRealizado):Boolean{
        return try{
            SupabaseClient.client.postgrest
                .from("entrenamientos_realizados")
                .insert(entrenamiento)
            true
        }catch(e:Exception){
            Log.e("EntrenamientoRepo","Error: ${e.message}")
            false
        }
    }

    suspend fun insertAll(entrenamientos:List<EntrenamientoRealizado>):Boolean{
        return try{
            SupabaseClient.client.postgrest
                .from("entrenamientos_realizados")
                .insert(entrenamientos)
            true
        }catch(e:Exception){
            Log.e("EntrenamientoRepo","Error: ${e.message}")
            false
        }
    }
}
