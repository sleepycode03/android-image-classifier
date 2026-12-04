package com.example.katalkimage

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.ads.*


class MainActivity : Activity() {

    lateinit var mRecyclerView: RecyclerView
    lateinit var mLayoutManager: RecyclerView.LayoutManager
    lateinit var helper: SQLiteHelper
    lateinit var sqlite: SQLiteControl
    lateinit var FolderAllList: ArrayList<ArrayList<String>>
    lateinit var mInterstitialAd: InterstitialAd

    val NOTIFICATION_CHANNEL_ID = "10001"
    var isFilterOn = false

    object MActivitySingleTone {
        lateinit var AppState: String
        lateinit var myAdapter: MyAdapter
        lateinit var FolderInfoArrayList: ArrayList<folder_info>
        lateinit var mContext: MainActivity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MobileAds.initialize(this) {}

        val mAdView = findViewById<AdView>(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        mAdView.loadAd(adRequest)

        mInterstitialAd = InterstitialAd(this)
        mInterstitialAd.adUnitId = "ca-app-pub-6466035031474722/4688040422"
        mInterstitialAd.loadAd(AdRequest.Builder().build())
        mInterstitialAd.adListener = object : AdListener() {
            override fun onAdClosed() {
                mInterstitialAd.loadAd(AdRequest.Builder().build())
            }
        }

        MActivitySingleTone.AppState = "main"

        helper = SQLiteHelper(
            this,  // context
            "katalkimage.db",  // DB 파일 이름을 적어주시면 됩니다.
            null,  // Factory
            2// 현재 생성하는 DB의 버전을 설정합니다.
        )

        sqlite = SQLiteControl(helper)
        MActivitySingleTone.mContext = this

        mRecyclerView = findViewById(R.id.folder_list)
        mRecyclerView.setHasFixedSize(true)
        mLayoutManager = LinearLayoutManager(this)
        (mLayoutManager as LinearLayoutManager).setOrientation(LinearLayoutManager.HORIZONTAL)
        mRecyclerView.setLayoutManager(mLayoutManager)

        MActivitySingleTone.FolderInfoArrayList = ArrayList<folder_info>()

        FolderAllList = dbSelect(-1)

        sqlite.db_close()

        for (i in 0..FolderAllList.size - 1) {
            MActivitySingleTone.FolderInfoArrayList.add(
                folder_info(
                    FolderAllList.get(i).get(0),
                    FolderAllList.get(i).get(1),
                    FolderAllList.get(i).get(2).toInt()
                )
            )
        }

        MActivitySingleTone.myAdapter = MyAdapter(MActivitySingleTone.FolderInfoArrayList, this)

        mRecyclerView.setAdapter(MActivitySingleTone.myAdapter)
    }

    fun clickAddFolder(view: View) {
        var secondIntent = Intent(this, FileExplorer::class.java)
        startActivity(secondIntent)
    }

    fun clickRemoveFolder(view: View) {
        if (!isFilterOn) {
            if (MActivitySingleTone.AppState != "Rfolder") {
                MActivitySingleTone.AppState = "Rfolder"
                var folder_state_text: TextView = findViewById(R.id.textView3)
                folder_state_text.setText("STATE: DEL FOLDER")
            } else {
                MActivitySingleTone.AppState = "main"
                var folder_state_text: TextView = findViewById(R.id.textView3)
                folder_state_text.setText("STATE: FILTER OFF")
            }
        } else {
            Toast.makeText(this, "분류중에는 삭제할 수 없습니다.", Toast.LENGTH_LONG).show()
        }
    }

    fun clickStartButton(view: View) {
        if (MActivitySingleTone.FolderInfoArrayList.size != 0) {
            if (MActivitySingleTone.AppState != "Rfolder") {
                isFilterOn = true
                var folder_state_text: TextView = findViewById(R.id.textView3)
                folder_state_text.setText("STATE: FILTER ON")
                var notibar_intent = Intent(this, NotiService::class.java)
                startService(notibar_intent)
            } else {
                Toast.makeText(this, "제거모드에서는 시작할 수 없습니다.", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(this, "분류할 폴더가 없습니다.", Toast.LENGTH_LONG).show()
        }
    }

    fun clickEndButton(view: View) {
        isFilterOn = false
        if (mInterstitialAd.isLoaded) {
            mInterstitialAd.show()
        } else {
            Log.d("TAG", "The interstitial wasn't loaded yet.")
        }
        if (MActivitySingleTone.AppState == "Rfolder") {
            var folder_state_text: TextView = findViewById(R.id.textView3)
            folder_state_text.setText("STATE: DEL FOLDER")
        } else {
            var folder_state_text: TextView = findViewById(R.id.textView3)
            folder_state_text.setText("STATE: FILTER OFF")
        }


        var notibar_intent = Intent(this, NotiService::class.java)
        stopService(notibar_intent)
    }

    fun dbInsert(DirStr: String?) { // Insert 하려는 정보를 파라미터로 넘겨주기만 하면 Insert 됩니다.
        println("##################INSERT##################")
        sqlite.insert(DirStr)
    }

    fun dbSelect(DirId: Int): ArrayList<ArrayList<String>> { // 아까 SQLiteControl에서 배열로 넘겨주었기 때문에 sqlite.select()를 배열로 받아줍니다.
        val selectData = sqlite.select(DirId)
        return selectData
    }

    fun dbUpdate() { // update 해야 할 column명, 변경할 값, where조건 이지만 간단 예제이기때문에 primary Key를 사용했습니다.
        sqlite.update(helper.FOLDER_DIR, "BYE", "0")
    }

}
