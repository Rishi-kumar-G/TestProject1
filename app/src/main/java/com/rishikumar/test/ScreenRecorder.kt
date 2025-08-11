package com.rishikumar.test

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.io.File

class ScreenRecorder(
    private val activity :Activity,
    private val requestCode : Int = 1001
) {
    private val mediaProjectionManager : MediaProjectionManager = activity.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    private var mediaProjection : MediaProjection? = null
    private var mediaRecorder :MediaRecorder? = null

    private var virtualDisplay:VirtualDisplay? =null

    var outputFile: File? = null

    fun startScreenCaptureIntent(){
        val intent = mediaProjectionManager.createScreenCaptureIntent()
        activity.startActivityForResult(intent,requestCode)
    }

    fun onActivityResult(requestCode: Int,resultCode:Int , data:Intent?){
        if(requestCode == this.requestCode && resultCode == Activity.RESULT_OK && data!=null){
            mediaProjection = mediaProjectionManager.getMediaProjection(resultCode,data)
            startRecording()
        }
    }

    fun startRecording(){
        Toast.makeText(activity,"Starting",Toast.LENGTH_SHORT).show()

        val width = activity.resources.displayMetrics.widthPixels
        val height = activity.resources.displayMetrics.heightPixels
        val dpi = activity.resources.displayMetrics.densityDpi

        val moviesDir = File(activity.getExternalFilesDir(null), "Movies")
        if (!moviesDir.exists()) moviesDir.mkdirs()
        outputFile = File(moviesDir, "game_${System.currentTimeMillis()}.mp4")

        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setVideoSource(MediaRecorder.VideoSource.SURFACE)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setOutputFile(outputFile?.absolutePath)
            setVideoSize(width,height)
            setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setVideoEncodingBitRate(8*1000*1000)
            setVideoFrameRate(30)
            prepare()
            start()
        }

        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "ScreenRecording",
            width,height,dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            mediaRecorder?.surface,null,null
        )

    }

    fun stopRecording(){
        Toast.makeText(activity,"Stopping Recording",Toast.LENGTH_SHORT).show()

        try{
            mediaRecorder?.apply {
                stop()
                reset()
                release()

            }
        }catch (e:Exception){
            e.printStackTrace()
        }

        outputFile?.let { file ->
            if (file.exists()) {
                saveToGallery(file)
            }
        }

        virtualDisplay?.release()
        mediaProjection?.stop()

        mediaRecorder=null
        virtualDisplay=null
        mediaProjection = null
    }

    fun saveToGallery(file: File) {
        Toast.makeText(activity,"Saving to Gallery",Toast.LENGTH_SHORT).show()

        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, file.nameWithoutExtension)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES)
            }
        }

        val resolver = activity.contentResolver
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)

        uri?.let {
            try {
                resolver.openOutputStream(it)?.use { output ->
                    file.inputStream().use { input ->
                        input.copyTo(output)
                    }
                }
                file.delete()
                Toast.makeText(activity, "Video saved to gallery", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(activity, "Failed to save", Toast.LENGTH_SHORT).show()
            }
        }
    }
}