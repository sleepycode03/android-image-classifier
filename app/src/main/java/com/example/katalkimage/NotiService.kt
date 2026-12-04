package com.example.katalkimage

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Environment
import android.os.IBinder
import android.util.Log
import android.widget.RemoteViews
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.io.*

class NotiService : Service() {
    lateinit var Fnotification: NotificationCompat.Builder
    lateinit var FolderFilteringThread: Thread

    object NotiSingleTone {
        lateinit var content_view: RemoteViews
        lateinit var noti: Notification
        var now_select_folder_index = 0
        lateinit var NotiContext: NotiService
        var isThreadOn = true
    }

    override fun onCreate() {
        super.onCreate()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotiSingleTone.NotiContext = this

        var notificationIntent = Intent(this, MainActivity::class.java)
        var noti_pending_intent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT
        )

        Fnotification = NotificationCompat.Builder(this, ForegroundApp.ForAppSingleTone.CHANNEL_ID)
        Fnotification.setContentTitle("알림바")
        Fnotification.setContentText("포그라운드 서비스")
        Fnotification.setSmallIcon(R.drawable.ic_launcher_background)
        Fnotification.setContentIntent(noti_pending_intent)
        NotiSingleTone.noti = Fnotification.build()

        var left_switch_intent = Intent(this, left_switch_listener::class.java)
        var left_swich_peding_intent = PendingIntent.getBroadcast(this, 0, left_switch_intent, 0)

        var right_switch_intent = Intent(this, right_switch_listener::class.java)
        var right_swich_peding_intent = PendingIntent.getBroadcast(this, 0, right_switch_intent, 0)

        var click_noti_any_intent = Intent(this, click_noti_any::class.java)
        var click_noti_any_peding_intent = PendingIntent.getBroadcast(this, 0, click_noti_any_intent, 0)

        NotiSingleTone.content_view = RemoteViews(packageName, R.layout.notibar_layout)
        NotiSingleTone.content_view.setTextViewText(
            R.id.now_folder_name,
            MainActivity.MActivitySingleTone.FolderInfoArrayList.get(NotiSingleTone.now_select_folder_index).folder_name
        )
        NotiSingleTone.content_view.setImageViewBitmap(
            R.id.noti_logo_image,
            BitmapFactory.decodeResource(resources, R.drawable.noti_logo)
        )
        NotiSingleTone.content_view.setImageViewResource(R.id.left_button, R.drawable.right_arrow)
        NotiSingleTone.content_view.setImageViewResource(R.id.right_button, R.drawable.right_arrow)
        NotiSingleTone.content_view.setOnClickPendingIntent(
            R.id.left_button,
            left_swich_peding_intent
        )
        NotiSingleTone.content_view.setOnClickPendingIntent(
            R.id.right_button,
            right_swich_peding_intent
        )
        NotiSingleTone.content_view.setOnClickPendingIntent(
            R.id.side_view,
            click_noti_any_peding_intent
        )

        NotiSingleTone.noti.contentView = NotiSingleTone.content_view

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.MActivitySingleTone.mContext, Manifest.permission.READ_EXTERNAL_STORAGE)) {

            } else {
                ActivityCompat.requestPermissions(MainActivity.MActivitySingleTone.mContext, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.MActivitySingleTone.mContext, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {

            } else {
                ActivityCompat.requestPermissions(MainActivity.MActivitySingleTone.mContext, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
            }
        }

        startForeground(1, NotiSingleTone.noti)

        NotiSingleTone.isThreadOn = true

        FolderFilteringThread = folder_filtering_thread()
        FolderFilteringThread.start()

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        NotiSingleTone.isThreadOn = false
        super.onDestroy()
    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }
}

class left_switch_listener : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (NotiService.NotiSingleTone.now_select_folder_index > 0) {
            NotiService.NotiSingleTone.now_select_folder_index -= 1
        }

        NotiService.NotiSingleTone.content_view.setTextViewText(
            R.id.now_folder_name,
            MainActivity.MActivitySingleTone.FolderInfoArrayList.get(NotiService.NotiSingleTone.now_select_folder_index).folder_name
        )

        NotiService.NotiSingleTone.noti.contentView = NotiService.NotiSingleTone.content_view
        NotiService.NotiSingleTone.NotiContext.startForeground(1, NotiService.NotiSingleTone.noti)
    }
}

class right_switch_listener : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (NotiService.NotiSingleTone.now_select_folder_index < MainActivity.MActivitySingleTone.FolderInfoArrayList.size - 1) {
            NotiService.NotiSingleTone.now_select_folder_index += 1
        }

        NotiService.NotiSingleTone.content_view.setTextViewText(
            R.id.now_folder_name,
            MainActivity.MActivitySingleTone.FolderInfoArrayList.get(NotiService.NotiSingleTone.now_select_folder_index).folder_name
        )

        NotiService.NotiSingleTone.noti.contentView = NotiService.NotiSingleTone.content_view
        NotiService.NotiSingleTone.NotiContext.startForeground(1, NotiService.NotiSingleTone.noti)
    }
}

class click_noti_any : BroadcastReceiver() {
    override fun onReceive(p0: Context?, p1: Intent?) {
        TODO("should not act")
    }
}

class folder_filtering_thread : Thread() {
    override fun run() {
        var MyEnvironment: Environment
        var target_file_dir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).path + "/KakaoTalk"
        var goal_folder_dir =
            MainActivity.MActivitySingleTone.FolderInfoArrayList.get(NotiService.NotiSingleTone.now_select_folder_index)
                .folder_dir

        while (NotiService.NotiSingleTone.isThreadOn) {
            println("#######################################################실행중...")
            var target_folder_object = File(target_file_dir)
            var target_folder_file_list = target_folder_object.listFiles()

            if (target_folder_file_list != null) {
                for (i in 0..target_folder_file_list.size - 1) {
                    goal_folder_dir = MainActivity.MActivitySingleTone.FolderInfoArrayList.get(NotiService.NotiSingleTone.now_select_folder_index).folder_dir
                    println(goal_folder_dir)
                    moveFile(target_folder_file_list[i].path + '/', goal_folder_dir + '/', target_folder_file_list[i].name)
                    sleep(500)
                }
            }
        }
    }

    fun moveFile(oldfilename: String?, newFolderPath: String?, newFilename: String?): Boolean {

        val folder = File(newFolderPath)

        if (!folder.exists()) {
            folder.mkdirs()
        }
        val oldfile = File(oldfilename)
        val newFile = File(newFolderPath, newFilename)

        if (!newFile.exists()) try {
            newFile.createNewFile()
        } catch (e: IOException) { // TODO Auto-generated catch block
            e.printStackTrace()
        }
        return oldfile.renameTo(newFile)
    }
}

