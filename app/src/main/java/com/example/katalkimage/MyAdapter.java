package com.example.katalkimage;

import android.app.AlertDialog;
import com.example.katalkimage.MainActivity;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import org.w3c.dom.Text;

import java.lang.reflect.Method;
import java.util.ArrayList;

public class MyAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public ArrayList<folder_info> folder_list;
    public MainActivity mContext;
    public SQLiteHelper helper;
    public SQLiteControl sqlite;

    MyAdapter(ArrayList<folder_info> FolderList, MainActivity main_activity) {
        folder_list = FolderList;
        mContext = main_activity;

        helper = new SQLiteHelper(
                mContext, // context
                "katalkimage.db", // DB 파일 이름을 적어주시면 됩니다.
                null, // Factory
                2 // 현재 생성하는 DB의 버전을 설정합니다.
        );
        sqlite = new SQLiteControl(helper);

    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFolderImage;
        TextView tvFolderName;

        public MyViewHolder(View view) {
            super(view);
            ivFolderImage = view.findViewById(R.id.folder_image);
            tvFolderName = view.findViewById(R.id.folder_name);
            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final int pos = getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        final int list_pos = pos;

                        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);

                        builder.setTitle("확 인").setMessage("폴더를 삭제합니다.");

                        builder.setPositiveButton("OK", new DialogInterface.OnClickListener(){
                            @Override
                            public void onClick(DialogInterface dialog, int id)
                            {
                                dbDelete(folder_list.get(pos).folder_id);
                                System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!" + folder_list.get(pos).folder_id);
                                folder_list.remove(list_pos);
                                notifyItemRemoved(list_pos);
                                notifyItemRangeChanged(getAdapterPosition(), folder_list.size());
                                Toast.makeText(mContext, "삭제되었습니다.", Toast.LENGTH_SHORT).show();
                            }
                        });

                        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener(){
                            @Override
                            public void onClick(DialogInterface dialog, int id)
                            {
                                Toast.makeText(mContext, "CANCEL", Toast.LENGTH_SHORT).show();
                            }
                        });

                        if(MainActivity.MActivitySingleTone.AppState == "Rfolder") {
                            AlertDialog alertDialog = builder.create();
                            alertDialog.show();
                        }

                    }
                }
            });
        }
    }



    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.folder_item, parent, false);

        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        MyViewHolder myViewHolder = (MyViewHolder) holder;

        myViewHolder.ivFolderImage.setImageResource(R.drawable.folder_image);
        myViewHolder.tvFolderName.setText(folder_list.get(position).folder_name);
    }

    @Override
    public int getItemCount() {
        return folder_list.size();
    }

    public void dbDelete(int DirId) { // delete 해야 할 정보 primary Key를 파라미터로 전달
        sqlite.delete(Integer.toString(DirId));
    }
}

