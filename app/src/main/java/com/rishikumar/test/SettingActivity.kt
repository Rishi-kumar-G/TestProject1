package com.rishikumar.test

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.widget.ImageView
import android.widget.SeekBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.rishikumar.test.databinding.ActivitySettingBinding

class SettingActivity : AppCompatActivity() {

    private lateinit var binding : ActivitySettingBinding
     var tint = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySettingBinding.inflate(layoutInflater)

        setContentView(binding.root)

        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(p0: SeekBar?, p1: Int, p2: Boolean) {
                tint = Color.argb(255,p1,0,0)
//                binding.imageView5.imageTintMode =
                binding.imageView5.setColorFilter(tint,PorterDuff.Mode.MULTIPLY)
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {

            }

            override fun onStopTrackingTouch(p0: SeekBar?) {

            }
        }

        )

        var sharedPreferences = this.getSharedPreferences("color" , Context.MODE_PRIVATE)
        var editor = sharedPreferences.edit()
        binding.button.setOnClickListener{
            editor.putInt("color",tint)
            editor.apply()
            startActivity(Intent(this,MainActivity::class.java))
        }
    }


}