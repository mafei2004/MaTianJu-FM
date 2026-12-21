package com.matianju.fm;

import org.junit.Test;
import static org.junit.Assert.*;

public class PlayerGeometryTest {
    @Test public void sectionsExactlyFitEveryViewport(){
        for(int h: new int[]{0,180,320,400,520,680,900,1400}) for(float density:new float[]{1,1.5f,2.75f,3.5f}){
            int[] parts=PlayerGeometry.heights(h,density);int sum=0;
            for(int part:parts){assertTrue(part>=0);sum+=part;}
            assertEquals(h,sum);
        }
    }
    @Test public void artworkAbsorbsExtraSpace(){
        int[] small=PlayerGeometry.heights(520,1),large=PlayerGeometry.heights(680,1);
        assertEquals(160,large[1]-small[1]);
        for(int i:new int[]{0,2,3,4,5})assertEquals(small[i],large[i]);
    }
}
