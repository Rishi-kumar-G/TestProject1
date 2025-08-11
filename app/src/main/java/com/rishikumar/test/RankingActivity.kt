package com.rishikumar.test

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rishikumar.test.databinding.ActivityRankingBinding
import com.rishikumar.test.databinding.ItemScoreBinding
import com.rishikumar.test.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import kotlin.properties.Delegates

class Score{
    lateinit var name:String
    var score = 0
    var time = 0


}

val maxSize = 12

class RanksAdapter(private val scoreList:List<Score>) :RecyclerView.Adapter<RanksAdapter.ViewHolder>(){

    class ViewHolder(val binding:ItemScoreBinding) : RecyclerView.ViewHolder(binding.root){

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScoreBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(scoreList.size > maxSize) return maxSize
        return scoreList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val score=  scoreList[position]
        holder.binding.itemName.text = score.name
        holder.binding.itemTime.text = score.time.toString()
        holder.binding.itemScore.text = score.score.toString()
        holder.binding.itemRank.text = (position+1).toString()

    }
}

class RankingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRankingBinding
    private  val mainViewModel = MainViewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRankingBinding.inflate(layoutInflater)

        setContentView(binding.root)

        var rankAdapter :RanksAdapter

        binding.imgBack.setOnClickListener{
            finish()
        }

        lifecycleScope.launch {
            mainViewModel.fetchRankings(baseContext).collect{
                it.sortByDescending { ele -> ele.score }
                rankAdapter = RanksAdapter(it)
                binding.recyclerView.layoutManager = LinearLayoutManager(baseContext)
                binding.recyclerView.adapter = rankAdapter

            }
        }



    }




}