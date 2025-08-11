package com.rishikumar.test

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.PorterDuff
import android.graphics.Rect
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore.Audio.Media
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.view.animation.BounceInterpolator
import android.view.animation.TranslateAnimation
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.rishikumar.test.databinding.ActivityGameScreenBinding

class GameScreenActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGameScreenBinding

    private lateinit var bg1:ImageView
    private lateinit var bg2:ImageView
    private lateinit var coin : ImageView
    private lateinit var obstacle:ImageView
    private var score = 10
    private var time =0;
    private var isPaused = false
    private val bgSpeed = 5;
    private var name = "Player Name"


    private lateinit var bgPlayer: MediaPlayer
    private lateinit var jumpPlayer: MediaPlayer
    private lateinit var coinPlayer: MediaPlayer

    private lateinit var gameOverPlayer: MediaPlayer

    private lateinit var screenRecorder : ScreenRecorder

//    private var sharedPreferences =
    private var objectHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityGameScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        screenRecorder = ScreenRecorder(this)

        jumpPlayer = MediaPlayer.create(this,R.raw.jump)
        bgPlayer = MediaPlayer.create(this,R.raw.bgm)
        bgPlayer.isLooping = true
        coinPlayer = MediaPlayer.create(this,R.raw.coin)
        gameOverPlayer= MediaPlayer.create(this,R.raw.game_over)

        val sharedPreferences = this.getSharedPreferences("color",Context.MODE_PRIVATE)

        val tint = sharedPreferences.getInt("color",255)

        binding.imgSkier.setColorFilter(tint,PorterDuff.Mode.MULTIPLY)

        name = intent.getStringExtra("name").toString()
        setListners()
        moveObstacle()
        startGame()



    }

    override fun onDestroy() {
        super.onDestroy()

        if(bgPlayer.isPlaying){
            bgPlayer.stop()
            bgPlayer.release()
        }

        coinPlayer.release()
        jumpPlayer.release()
        gameOverPlayer.release()
    }

    override fun onStop() {
        super.onStop()
        if(bgPlayer.isPlaying){
            bgPlayer.stop()
            bgPlayer.release()
        }

        coinPlayer.release()
        jumpPlayer.release()
        gameOverPlayer.release()


    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (data != null) {
            screenRecorder.onActivityResult(resultCode,resultCode,data)
        }
    }

    private fun checkCollision(){
        if(isPaused) return
        var skierRect = Rect()
        var coinRect = Rect()
        var obstacleRect = Rect()

        binding.imgSkier.getHitRect(skierRect)
        binding.imgCoin.getHitRect(coinRect)
        binding.imgObstacle.getHitRect(obstacleRect)

        if(Rect.intersects(skierRect,coinRect) && coin.visibility == View.VISIBLE){
            score++
            binding.imgCoin.visibility = View.GONE
            binding.score.text = score.toString()
            coinPlayer.start()
        }
        else if(Rect.intersects(skierRect,obstacleRect) && obstacle.visibility == View.VISIBLE){
            isPaused = true

            storeScore()
            screenRecorder.stopRecording()
            gameOverPlayer.start()
            var dialog = AlertDialog.Builder(this)
                .setTitle("Game Over")
                .setMessage("Score: $score \n Time: $time")
                .setPositiveButton("Restart"){_,_ -> restartGame()}
                .setNeutralButton("Exit"){_,_ ->
                    startActivity(Intent(this,MainActivity::class.java))
                }.setCancelable(false)
                .create()

            dialog.show()
        }

    }

//    @SuppressLint("CommitPrefEdits")
    private fun  storeScore(){
        var sharedPreferences = this.getSharedPreferences("Ranks",Context.MODE_PRIVATE)
        var editor = sharedPreferences.edit()
        var last = sharedPreferences.getInt("last",-1)

        val index = last+1

        editor.putString(index.toString() + "name",name)
        editor.putInt(index.toString() + "time",time)
//        editor.putString(last.toString() + "time",)
        editor.putInt(index.toString() + "score",score)

        editor.putInt("last",index)
        editor.apply()

    }

    private fun restartGame(){
        score = 10
        time =0
        binding.score.text = score.toString()
        binding.time.text = time.toString() + "s"

        isPaused = false
        binding.imgCoin.visibility = View.GONE
        binding.imgObstacle.visibility = View.GONE


    }

    private fun moveObstacle(){
//        checkCollision()
        coin = binding.imgCoin
        obstacle = binding.imgObstacle

        val objectSpeed = 10
        val screenWidth = resources.displayMetrics.widthPixels
        val runnable = object : Runnable{
            var objectType = ""
            var x = screenWidth

            override fun run() {
                if(!isPaused) {

                    checkCollision()
                    x -= objectSpeed

                    if (x < -1000) {
                        coin.visibility = View.GONE
                        obstacle.visibility = View.GONE

                        x = screenWidth + 100

                        val next = (0..5).random()

                        if (next != 2) {
                            objectType = "c"
                            coin.visibility = View.VISIBLE
                            coin.translationX = x.toFloat()
                        } else if (next == 2) {
                            objectType = "o"
                            obstacle.translationX = x.toFloat()
                            obstacle.visibility = View.VISIBLE
                        }
                    }

                    if (objectType == "c") {
                        coin.translationX = x.toFloat()
                    } else if (objectType == "o") {
                        obstacle.translationX = x.toFloat()
                    }
                }

                objectHandler.postDelayed(this,16)
            }
        }

        objectHandler.post( runnable)
    }

    private fun startGame(){

        val handler = Handler(Looper.getMainLooper())
        Toast.makeText(this,"Starting out side class", Toast.LENGTH_SHORT).show()

        screenRecorder.startScreenCaptureIntent()


        bgPlayer.start()

        binding.time.setText(time.toString() + "s")
        binding.playerName.setText(name)
        binding.score.setText(score.toString())

        bg1 = binding.imageView3
        bg2 = binding.imageView4

        val runnable = object :  Runnable {
            override fun run(){
                movebBackGround()
                handler.postDelayed(this,16)
            }

        }

        val timeRunnable = object : Runnable{
            override fun run() {
                increaseTime()
                handler.postDelayed(this,1000)
            }
        }
        handler.post(timeRunnable)
        handler.post(runnable)
    }

    private fun increaseTime(){
        if(isPaused)return

        time+=1;
        binding.time.setText(time.toString() + "s")
    }

    private fun movebBackGround(){

        if(isPaused)return
        bg1.translationX -= bgSpeed
        bg2.translationX -= bgSpeed

        if(bg1.translationX + bg1.width <= 0){
            bg1.translationX = bg2.translationX + bg2.width
        }

        if(bg2.translationX + bg2.width <=0 ){
            bg2.translationX = bg1.translationX + bg1.width
        }
    }

    private fun setListners(){

        val skier = binding.imgSkier

        val animator = ObjectAnimator.ofFloat(skier,"translationY",0f,-500f,0f)
        animator.duration = 1600
        animator.interpolator = AccelerateDecelerateInterpolator()





        binding.root.setOnClickListener{

            if(!isPaused){

//               jump()
                jumpPlayer.start()
                animator.start()
            }
        }

        binding.btnPlay.setOnClickListener{
            if(isPaused){
                binding.btnPlay.setImageResource(R.drawable.pause)
                isPaused = false
                binding.pauseText.visibility = View.INVISIBLE
            }else{
                binding.btnPlay.setImageResource(R.drawable.play)
                isPaused=true
                binding.pauseText.visibility = View.VISIBLE
            }
        }

    }

    private fun jump(){


        val jump = TranslateAnimation(0f,0f,0f,-500f)
        jump.duration  = 800
        jump.repeatCount = 1
        jump.repeatMode = Animation.REVERSE

        binding.imgSkier.startAnimation(jump)




    }
}