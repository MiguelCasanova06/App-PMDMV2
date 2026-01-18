package com.example.appentrenamientov2.data.repository

import android.util.Log
import com.example.appentrenamientov2.data.SupabaseClient
import com.example.appentrenamientov2.data.model.PesoCorporal
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

/**
 * Repositorio para manejar el peso corporal.
 */
object PesoRepository {

    suspend fun getAll(userId:String):List<PesoCorporal>{
        return try{
            SupabaseClient.client.postgrest
                .from("peso_corporal")
                .select{
                    filter{
                        eq("user_id",userId)
                    }
                    order("fecha",Order.DESCENDING)
                }
                .decodeList<PesoCorporal>()
        }catch(e:Exception){
            Log.e("PesoRepo","Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun insert(peso:PesoCorporal):Boolean{
        return try{
            SupabaseClient.client.postgrest
                .from("peso_corporal")
                .insert(peso)
            true
        }catch(e:Exception){
            Log.e("PesoRepo","Error: ${e.message}")
            false
        }
    }

    suspend fun delete(id:Int):Boolean{
        return try{
            SupabaseClient.client.postgrest
                .from("peso_corporal")
                .delete{
                    filter{
                        eq("id",id)
                    }
                }
            true
        }catch(e:Exception){
            Log.e("PesoRepo","Error: ${e.message}")
            false
        }
    }
}
