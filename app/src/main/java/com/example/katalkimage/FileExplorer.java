package com.example.katalkimage;

import java.io.File;
import java.util.ArrayList;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;


public class FileExplorer extends Activity {

    String mCurrent;

    String mRoot;

    TextView mCurrentTxt;

    ListView mFileList;

    ArrayAdapter<String> mAdapter;

    ArrayList<String> arFiles;

    SQLiteHelper helper; // 헬퍼 선언

    SQLiteControl sqlite; // 실제로 SQLite를 활용할 Class를 선언합니다.


    @Override

    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.fileexplorer);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)!= PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,Manifest.permission.READ_EXTERNAL_STORAGE)) {

            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        1);
            }
        }

        helper = new SQLiteHelper(
                this, // context
                "katalkimage.db", // DB 파일 이름을 적어주시면 됩니다.
                null, // Factory
                2 // 현재 생성하는 DB의 버전을 설정합니다.
        );

        sqlite = new SQLiteControl(helper);

        mCurrentTxt = (TextView) findViewById(R.id.current);

        mFileList = (ListView) findViewById(R.id.filelist);


        arFiles = new ArrayList<String>();

        //SD카드 루트 가져옴

        mRoot = Environment.getExternalStorageDirectory().getAbsolutePath();

        mCurrent = mRoot;


        //어댑터를 생성하고 연결해줌

        mAdapter = new ArrayAdapter<String>(this,

                android.R.layout.simple_list_item_1, arFiles);

        mFileList.setAdapter(mAdapter);//리스트뷰에 어댑터 연결

        mFileList.setOnItemClickListener(mItemClickListener);//리스너 연결


        refreshFiles();


    }


    //리스트뷰 클릭 리스너

    AdapterView.OnItemClickListener mItemClickListener =

            new AdapterView.OnItemClickListener() {


                @Override

                public void onItemClick(AdapterView<?> parent, View view,

                                        int position, long id) {

                    // TODO Auto-generated method stub

                    String Name = arFiles.get(position);//클릭된 위치의 값을 가져옴


                    //디렉토리이면

                    if (Name.startsWith("[") && Name.endsWith("]")) {

                        Name = Name.substring(1, Name.length() - 1);//[]부분을 제거해줌

                    }

                    //들어가기 위해 /와 터치한 파일 명을 붙여줌

                    String Path = mCurrent + "/" + Name;

                    File f = new File(Path);//File 클래스 생성

                    if (f.isDirectory()) {//디렉토리면?

                        mCurrent = Path;//현재를 Path로 바꿔줌

                        refreshFiles();//리프레쉬

                    } else {//디렉토리가 아니면 토스트 메세지를 뿌림

                        Toast.makeText(FileExplorer.this, arFiles.get(position), Toast.LENGTH_LONG).show();

                    }

                }

            };


    //버튼 2개 클릭시

    public void mOnClick(View v) {

        switch (v.getId()) {

            case R.id.btnroot://루트로 가기

                if (mCurrent.compareTo(mRoot) != 0) {//루트가 아니면 루트로 가기

                    mCurrent = mRoot;

                    refreshFiles();//리프레쉬

                }

                break;

            case R.id.btnup:

                if (mCurrent.compareTo(mRoot) != 0) {//루트가 아니면

                    int end = mCurrent.lastIndexOf("/");///가 나오는 마지막 인덱스를 찾고

                    String uppath = mCurrent.substring(0, end);//그부분을 짤라버림 즉 위로가게됨

                    mCurrent = uppath;

                    refreshFiles();//리프레쉬

                }

                break;

        }

    }

    public void SelectOnClick(View v) {
        dbInsert(mCurrent);
//        dbSelect(-1);
        sqlite.db_close();

        String[] FolderDirStrList = mCurrent.split("/");
        String FolderDirName = FolderDirStrList[FolderDirStrList.length - 1];

        MainActivity.MActivitySingleTone.FolderInfoArrayList.add(new folder_info(FolderDirName, mCurrent, -1));
        MainActivity.MActivitySingleTone.myAdapter.notifyDataSetChanged();

        System.out.println("^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^" + MainActivity.MActivitySingleTone.FolderInfoArrayList.size());

        finish();
    }


    void refreshFiles() {

        mCurrentTxt.setText(mCurrent);//현재 PATH를 가져옴

        arFiles.clear();//배열리스트를 지움

        File current = new File(mCurrent);//현재 경로로 File클래스를 만듬

        String[] files = current.list();//현재 경로의 파일과 폴더 이름을 문자열 배열로 리턴


        //파일이 있다면?

        if (files != null) {

            //여기서 출력을 해줌

            for (int i = 0; i < files.length; i++) {

                String Path = mCurrent + "/" + files[i];

                String Name = "";


                File f = new File(Path);

                if (f.isDirectory()) {

                    Name = "[" + files[i] + "]";//디렉토리면 []를 붙여주고

                } else {

                    Name = files[i];//파일이면 그냥 출력

                }


                arFiles.add(Name);//배열리스트에 추가해줌

            }

        }

        //다끝나면 리스트뷰를 갱신시킴

        mAdapter.notifyDataSetChanged();

    }

    public void dbInsert(String DirStr){
        // Insert 하려는 정보를 파라미터로 넘겨주기만 하면 Insert 됩니다.
        System.out.println("##################INSERT##################");
        sqlite.insert(DirStr);
    }

    public ArrayList<ArrayList<String>> dbSelect(int DirId){
        // 아까 SQLiteControl에서 배열로 넘겨주었기 때문에 sqlite.select()를 배열로 받아줍니다.
        ArrayList<ArrayList<String>> selectData = sqlite.select(DirId);
        return selectData;
    }

    public void dbUpdate(){
        // update 해야 할 column명, 변경할 값, where조건 이지만 간단 예제이기때문에 primary Key를 사용했습니다.
        sqlite.update(helper.FOLDER_DIR, "BYE", "0");
    }

    public void dbDelete(int DirId){
        // delete 해야 할 정보 primary Key를 파라미터로 전달
        sqlite.delete(Integer.toString(DirId));
    }
}
