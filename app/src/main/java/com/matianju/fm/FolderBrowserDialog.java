package com.matianju.fm;

import android.app.Dialog;
import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.widget.LinearLayout;
import android.widget.Button;
import android.view.KeyEvent;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.List;

/**
 * Browses descendants of a SAF tree inside the app. Some OEM document pickers
 * return a directory as soon as its row is tapped, so the system picker is used
 * only to obtain access and this dialog owns the actual, explicit selection.
 */
@SuppressLint("SetTextI18n")
public final class FolderBrowserDialog {
    public interface Listener {
        void onSelected(String documentId, String name, String path);
        void onCancelled();
    }

    private static final int INK=Color.rgb(27,27,29), PAPER=Color.rgb(252,248,251), GREEN=Color.rgb(186,0,43), GREEN_DARK=Color.rgb(166,0,38), MUTED=Color.rgb(115,96,99), BLUE_SOFT=Color.rgb(240,237,239), OUTLINE=Color.rgb(237,230,234);
    private final Context context;
    private final Uri treeUri;
    private final Listener listener;
    private final ArrayList<Node> stack=new ArrayList<>();
    private LinearLayout rows;
    private TextView pathView, emptyView;
    private Dialog dialog;
    private boolean selected;
    private Button confirmButton,upButton;

    public FolderBrowserDialog(Context context,Uri treeUri,String startDocumentId,String startName,Listener listener){
        this.context=context;this.treeUri=treeUri;this.listener=listener;
        stack.add(new Node(startDocumentId,startName,startName));
    }

    public void show(){
        LinearLayout content=new LinearLayout(context);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(18),dp(18),dp(18),dp(18));content.setBackgroundColor(PAPER);
        LinearLayout header=new LinearLayout(context);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=text("添加文件夹",25,INK,true);header.addView(title,new LinearLayout.LayoutParams(0,dp(52),1));
        Button cancel=new Button(context);cancel.setText("取消");cancel.setTextColor(GREEN);cancel.setBackgroundColor(Color.TRANSPARENT);header.addView(cancel,new LinearLayout.LayoutParams(dp(64),dp(48)));content.addView(header);
        TextView hint=text("逐层进入目录，确认后才递归扫描全部子文件夹。",14,MUTED,false);hint.setPadding(0,dp(8),0,dp(20));content.addView(hint);
        pathView=text("",14,GREEN_DARK,true);pathView.setPadding(dp(16),dp(16),dp(16),dp(16));pathView.setBackground(round(BLUE_SOFT,18));content.addView(pathView,new LinearLayout.LayoutParams(-1,-2));
        TextView section=text("目录清单",18,INK,true);section.setPadding(0,dp(22),0,dp(6));content.addView(section);
        ScrollView scroll=new ScrollView(context);rows=new LinearLayout(context);rows.setOrientation(LinearLayout.VERTICAL);rows.setPadding(0,dp(8),0,dp(8));scroll.addView(rows);content.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView note=text("点击文件夹只进入浏览，不会开始扫描。",12,MUTED,false);note.setPadding(0,dp(12),0,dp(16));content.addView(note);
        LinearLayout actions=new LinearLayout(context);actions.setGravity(Gravity.CENTER_VERTICAL);
        upButton=new Button(context);upButton.setText("上一级");upButton.setTextSize(13);upButton.setTextColor(INK);upButton.setBackground(round(BLUE_SOFT,24));upButton.setMinWidth(0);upButton.setMinimumWidth(0);actions.addView(upButton,new LinearLayout.LayoutParams(dp(90),dp(50)));
        confirmButton=new Button(context);confirmButton.setText("确认添加并扫描");confirmButton.setTextColor(Color.WHITE);confirmButton.setTextSize(14);confirmButton.setBackground(round(GREEN,24));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(50),1);cp.leftMargin=dp(10);actions.addView(confirmButton,cp);content.addView(actions);
        dialog=new Dialog(context);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);dialog.setContentView(content);
        cancel.setOnClickListener(v->dialog.dismiss());
        upButton.setOnClickListener(v->{if(stack.size()>1){stack.remove(stack.size()-1);render();}});
        confirmButton.setOnClickListener(v->{Node current=current();selected=true;dialog.dismiss();listener.onSelected(current.id,current.name,current.path);});
        dialog.setOnKeyListener((d,key,event)->{if(key==KeyEvent.KEYCODE_BACK&&event.getAction()==KeyEvent.ACTION_UP&&stack.size()>1){stack.remove(stack.size()-1);render();return true;}return false;});
        dialog.setOnShowListener(d->{Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawable(new ColorDrawable(PAPER));window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.MATCH_PARENT);}render();});
        dialog.setOnDismissListener(d->{if(!selected)listener.onCancelled();});dialog.show();
    }

    private void render(){
        Node current=current();pathView.setText("⌂  "+current.path.replace(" / ","  ›  "));rows.removeAllViews();
        List<Node> children=queryChildren(current);
        if(children==null){dialog.dismiss();return;}
        if(children.isEmpty()){
            emptyView=text("这里没有下一级文件夹。若要添加当前文件夹，请点“确认添加并扫描”。",14,MUTED,false);
            emptyView.setPadding(dp(8),dp(22),dp(8),dp(22));rows.addView(emptyView);
        }else{
            for(Node child:children){
                LinearLayout row=new LinearLayout(context);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(12),dp(8),dp(12),dp(8));row.setBackground(roundStroke(Color.WHITE,16,OUTLINE,1));TextView folder=text("▰",20,GREEN_DARK,true);folder.setGravity(Gravity.CENTER);folder.setBackground(round(BLUE_SOFT,10));row.addView(folder,new LinearLayout.LayoutParams(dp(48),dp(48)));LinearLayout details=new LinearLayout(context);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(14),0,0,0);details.addView(text(child.name,16,INK,true));details.addView(text("点击进入此文件夹",12,MUTED,false));row.addView(details,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text("›",27,GREEN_DARK,false);arrow.setGravity(Gravity.CENTER);row.addView(arrow,new LinearLayout.LayoutParams(dp(34),dp(48)));row.setOnClickListener(v->{stack.add(child);render();});
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(76));p.setMargins(0,0,0,dp(8));rows.addView(row,p);
            }
        }
        upButton.setEnabled(stack.size()>1);upButton.setAlpha(stack.size()>1?1f:.4f);
        confirmButton.setContentDescription("确认添加“"+current.name+"”并扫描");
    }

    private List<Node> queryChildren(Node parent){
        ArrayList<Node> out=new ArrayList<>();
        Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(treeUri,parent.id);
        String[] projection={DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE};
        try(Cursor c=context.getContentResolver().query(children,projection,null,null,null)){
            if(c!=null)while(c.moveToNext())if(DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2))){String name=c.getString(1);out.add(new Node(c.getString(0),name,parent.path+" / "+name));}
        }catch(Exception e){Toast.makeText(context,"无法读取这个文件夹："+(e.getMessage()==null?"权限不足":e.getMessage()),Toast.LENGTH_LONG).show();return null;}
        out.sort((a,b)->NaturalOrder.compare(a.name,b.name));return out;
    }

    private Node current(){return stack.get(stack.size()-1);}
    private String shortName(String name){return name.length()>10?name.substring(0,10)+"…":name;}
    private TextView text(String value,int size,int color,boolean bold){TextView v=new TextView(context);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setTypeface(Typeface.create("sans",bold?Typeface.BOLD:Typeface.NORMAL));return v;}
    private GradientDrawable round(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    private GradientDrawable roundStroke(int color,int radius,int stroke,int width){GradientDrawable g=round(color,radius);g.setStroke(dp(width),stroke);return g;}
    private int dp(int value){return (int)(value*context.getResources().getDisplayMetrics().density+.5f);}

    private static final class Node {
        final String id,name,path;
        Node(String id,String name,String path){this.id=id;this.name=name;this.path=path;}
    }
}
