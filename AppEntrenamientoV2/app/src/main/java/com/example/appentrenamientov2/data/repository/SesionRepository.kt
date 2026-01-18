package com.example.appentrenamientov2.data.repository

import android.util.Log
import com.example.appentrenamientov2.data.SupabaseClient
import com.example.appentrenamientov2.data.model.SesionEntrenamiento
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

/**
 * Repositorio para manejar las sesiones de entrenamiento.
 */
object SesionRepository {

    suspend fun getAll(userId:String):List<SesionEntrenamiento>{
        return try{
            SupabaseClient.client.postgrest
                .from("sesiones_entrenamiento")
                .select{
                    filter{
                        eq("user_id",userId)
                    }
                    order("fecha",Order.DESCENDING)
                }
                .decodeList<SesionEntrenamiento>()
        }catch(e:Exception){
            Log.e("SesionRepo","Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun insert(sesion:SesionEntrenamiento):Int?{
        return try{
            val result=SupabaseClient.client.postgrest
                .from("sesiones_entrenamiento")
                .insert(sesion){
                    select()
                }
                .decodeSingle<SesionEntrenamiento>()
            result.id
        }catch(e:Exception){
            Log.e("SesionRepo","Error: ${e.message}")
            null
        }
    }

    suspend fun update(sesion:SesionEntrenamiento):Boolean{
        return try{
            SupabaseClient.client.postgrest
                .from("sesiones_entrenamiento")
                .update({
                    set("completada",sesion.completada)
                    set("duracion_minutos",sesion.duracionMinutos)
                    set("notas",sesion.notas)
                }){
                    filter{
                        eq("id",sesion.id)
                    }
                }
            true
        }catch(e:Exception){
            Log.e("SesionRepo","Error: ${e.message}")
            false
        }
    }
}
