package app.pingvox;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** Small, decorative 24-unit line icons; the surrounding control provides its name. */
final class UiIcon extends Drawable {
    enum Shape { WAVE, HEADPHONES, CHAT, BELL, CHEVRON, DOWN, PLAY, SHIELD, LANGUAGE, SETTINGS }
    private static final int[] WAVE_HEIGHTS = {2,5,8,5,2};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Shape shape;
    UiIcon(Shape shape, int color, int size) {
        this.shape=shape;
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setBounds(0,0,size,size);
    }
    @Override public void draw(Canvas c) {
        c.save();
        c.translate(getBounds().left,getBounds().top);
        c.scale(getBounds().width()/24f,getBounds().height()/24f);
        switch(shape) {
            case WAVE:
                for(int i=0;i<5;i++) { int x=4+4*i, h=WAVE_HEIGHTS[i]; c.drawLine(x,12-h,x,12+h,paint); }
                break;
            case HEADPHONES:
                c.drawArc(4,4,20,20,180,180,false,paint);
                c.drawRoundRect(4,11,8,19,2,2,paint); c.drawRoundRect(16,11,20,19,2,2,paint);
                break;
            case CHAT:
                line(c,5,18,3,20,3,6,6,3,18,3,21,6,21,15,18,18,5,18);
                c.drawLine(7,9,17,9,paint); c.drawLine(7,13,14,13,paint); break;
            case BELL:
                line(c,3,17,6,14,6,9,7,6,10,4,14,4,17,6,18,9,18,14,21,17,3,17);
                c.drawArc(9,17,15,21,0,180,false,paint); break;
            case CHEVRON: line(c,10,6,16,12,10,18); break;
            case DOWN: line(c,6,9,12,15,18,9); break;
            case PLAY: line(c,8,4,20,12,8,20,8,4); break;
            case SHIELD: line(c,12,3,20,6,20,12,18,16,12,21,6,16,4,12,4,6,12,3); line(c,8,12,11,15,16,9); break;
            case SETTINGS:
                line(c,4,6,20,6); line(c,4,12,20,12); line(c,4,18,20,18);
                line(c,8,4,8,8); line(c,15,10,15,14); line(c,10,16,10,20); break;
            case LANGUAGE:
                c.drawCircle(12,12,8,paint); c.drawOval(9,4,15,20,paint); c.drawLine(4,12,20,12,paint); break;
        }
        c.restore();
    }
    private void line(Canvas c,int... xy) {
        Path path=new Path(); path.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2) path.lineTo(xy[i],xy[i+1]);
        c.drawPath(path,paint);
    }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
