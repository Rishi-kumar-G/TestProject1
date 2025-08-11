package com.rishikumar.test

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.rishikumar.test.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)


        binding.btnStartGame.setOnClickListener {

            var name = binding.tvPlayerName.text.toString()

            if(name == null || name == ""){
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Enter Player Name")
                    .setPositiveButton("OK") {dialog,id -> dialog.dismiss()}
                    .show()

            }else{
                val intent = Intent(this,GameScreenActivity::class.java)
                intent.putExtra("name",name);
                startActivity(intent)

            }


        }

        binding.btnGoToRanking.setOnClickListener{
            startActivity(Intent(this,RankingActivity::class.java))
        }

        binding.btnGoToSetting.setOnClickListener{
            startActivity(Intent(this,SettingActivity::class.java))
        }


    }

}