package com.matianju.fm;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Reduce decoration before sacrificing controls on shorter displays. */
final class ArtworkPanel extends LinearLayout {
    ArtworkPanel(Context context){super(context);setOrientation(VERTICAL);}
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        float density=getResources().getDisplayMetrics().density;
        int height=MeasureSpec.getSize(heightSpec);
        if(getChildCount()==3){
            getChildAt(0).setVisibility(height<165*density?View.GONE:View.VISIBLE);
            getChildAt(2).setVisibility(height<110*density?View.GONE:View.VISIBLE);
            TextView episode=(TextView)getChildAt(1);
            episode.setTextSize(height<165*density?22:28);
            episode.setPadding(0,height<165*density?0:(int)(12*density),0,0);
        }
        super.onMeasure(widthSpec,heightSpec);
    }
}
