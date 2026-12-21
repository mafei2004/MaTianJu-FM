package com.matianju.fm;

import org.junit.Test;
import static org.junit.Assert.*;

public class EpisodeTitleTest {
    @Test public void ignoresExtensionDigits(){assertEquals("本地音频",EpisodeTitle.fromFilename("Theme from -Knight Rider.mp3"));assertEquals("本地音频",EpisodeTitle.fromFilename("访谈.m4a"));}
    @Test public void recognizesEpisode(){assertEquals("第 1035 集",EpisodeTitle.fromFilename("DFDJR_1035_洛玉衡.mp3"));assertEquals("第 17 集",EpisodeTitle.fromFilename("庆余年_17_81-85.m4a"));}
    @Test public void emptyIsSafe(){assertEquals("本地音频",EpisodeTitle.fromFilename(null));}
}
