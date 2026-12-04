package com.example.katalkimage;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;

public class SQLiteControl {
    SQLiteHelper helper;
    SQLiteDatabase sqlite;

    // 생성자
    public SQLiteControl(SQLiteHelper _helper) {
        this.helper = _helper;
    }

    // DB Insert
    public void insert(String _folderdir) {
        sqlite = helper.getWritableDatabase();
        ContentValues values = new ContentValues();

        String[] FolderDirStrList = _folderdir.split("/");
        String FolderDirName = FolderDirStrList[FolderDirStrList.length - 1];

        values.put(helper.FOLDER_NAME, FolderDirName);
        values.put(helper.FOLDER_DIR, _folderdir);

        sqlite.insert(helper.TABLE_NAME, null, values);
    }

    // DB Select
    //dirId가 -1이면 전체 선택 모드
    public ArrayList<ArrayList<String>> select(int dirId) {
        sqlite = helper.getReadableDatabase();
        Cursor c = sqlite.rawQuery("SELECT * FROM " + helper.TABLE_NAME, null);
        
        if (dirId != -1) {
            c = sqlite.rawQuery("SELECT * FROM " + helper.TABLE_NAME + " WHERE folderid=" + dirId, null);
        }

        // 칼럼 정보를 배열에 넣고
        String[] columnName = {helper.FOLDER_NAME ,helper.FOLDER_DIR, helper.FOLDER_ID};

        // 칼럼 정보와 길이가 같은 배열을 생성 후

        int returnValueLength = columnName.length;

        ArrayList<ArrayList<String>> allDirList = new ArrayList<ArrayList<String>>();

        while(c.moveToNext()) {
            allDirList.add(new ArrayList<String>());

            for (int g = 0; g < returnValueLength; g++) {
                System.out.println("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&" + c.getColumnIndex(columnName[g]));
                allDirList.get(allDirList.size() - 1).add(c.getString(c.getColumnIndex(columnName[g])));
                Log.e("DB Select : ", g + " - " + allDirList.get(allDirList.size() - 1).get(g));
            }
        }

        // 커서를 사용 후에 꼭 닫아줍시다!
        c.close();
        return allDirList;
    }

    // DB Update
    public void update(String _key, String _value, String _phoneNum) {
        sqlite = helper.getWritableDatabase();

        ContentValues value = new ContentValues();
        value.put(_key, _value);
        // 제가 phoneNum를 사용한 이유는 포스팅하는 예제 Table의 Primary Key가 phoneNum 이기 때문입니다.
        sqlite.update(helper.TABLE_NAME, value, "folderid=?", new String[]{_phoneNum});
    }

    // DB Delete
    public void delete(String _phoneNum) {
        sqlite = helper.getWritableDatabase();
        // 제가 phoneNum를 사용한 이유는 포스팅하는 예제 Table의 Primary Key가 phoneNum 이기 때문입니다.
        sqlite.delete(helper.TABLE_NAME, "folderid=?", new String[]{_phoneNum});
    }

    // SQLite Close
    public void db_close() {
        sqlite.close();
        helper.close();
    }
}
