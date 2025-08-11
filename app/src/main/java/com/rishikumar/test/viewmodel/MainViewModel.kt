package com.rishikumar.test.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.rishikumar.test.Score
import com.rishikumar.test.maxSize
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainViewModel:ViewModel() {

    fun fetchRankings(context: Context) : Flow<ArrayList<Score>> =

        callbackFlow {
            val sharedPreferences = context.getSharedPreferences("Ranks", Context.MODE_PRIVATE)
//        val editor = sharedPreferences.edit()
            val result = ArrayList<Score>()

            for (i in 0..maxSize - 1) {
                val score = Score()
                score.name = sharedPreferences.getString(i.toString() + "name", "xxxx").toString()
                score.time = sharedPreferences.getInt(i.toString() + "time", 0)
                score.score = sharedPreferences.getInt(i.toString() + "score", 0)
                result.add(score)
            }

            trySend(result)

            awaitClose()

        }



}