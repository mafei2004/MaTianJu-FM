package com.matianju.fm;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Consistent vector geometry instead of device-dependent Unicode control glyphs. */
final class PlayerIcon extends Drawable {
    private final String kind;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    PlayerIcon(String kind, int color, int size) { this.kind=kind;paint.setColor(color);setBounds(0,0,size,size); }
    @Override public void draw(Canvas canvas) {
        canvas.save();canvas.translate(getBounds().left,getBounds().top);
        canvas.scale(getBounds().width()/24f,getBounds().height()/24f);
        paint.setStrokeWidth(1.8f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStyle(Paint.Style.FILL);
        if (kind.equals("pause")) {canvas.drawRoundRect(6,4,10,20,1,1,paint);canvas.drawRoundRect(14,4,18,20,1,1,paint);}
        else if (kind.equals("play") || kind.equals("next") || kind.equals("previous")) {
            if(kind.equals("previous")){canvas.translate(24,0);canvas.scale(-1,1);}
            Path p=new Path();p.moveTo(5,4);p.lineTo(18,12);p.lineTo(5,20);p.close();canvas.drawPath(p,paint);
            if(!kind.equals("play"))canvas.drawRoundRect(19,4,21,20,1,1,paint);
        } else {
            paint.setStyle(Paint.Style.STROKE);
            if(kind.equals("timer")){canvas.drawCircle(12,13,8,paint);canvas.drawLine(12,8,12,13,paint);canvas.drawLine(12,13,16,15,paint);canvas.drawLine(9,2,15,2,paint);}
            else if(kind.equals("directory")){canvas.drawLine(3,5,21,5,paint);canvas.drawLine(3,10,16,10,paint);canvas.drawLine(3,15,12,15,paint);canvas.drawLine(18,13,18,21,paint);canvas.drawLine(18,13,22,12,paint);canvas.drawOval(14,19,18,22,paint);}
            else if(kind.equals("folder")){Path p=new Path();p.moveTo(3,6);p.lineTo(10,6);p.lineTo(12,9);p.lineTo(21,9);p.lineTo(21,20);p.lineTo(3,20);p.close();canvas.drawPath(p,paint);}
            else {Path p=new Path();p.moveTo(12,6);p.cubicTo(8,3,4,4,2,5);p.lineTo(2,20);p.cubicTo(6,18,9,18,12,21);p.cubicTo(15,18,19,18,22,20);p.lineTo(22,5);p.cubicTo(18,4,15,3,12,6);p.lineTo(12,21);canvas.drawPath(p,paint);}
        }
        canvas.restore();
    }
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
