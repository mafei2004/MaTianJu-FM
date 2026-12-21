package com.matianju.fm;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class EpisodeTitle {
    private EpisodeTitle() {}
    static String fromFilename(String name) {
        String stem=(name==null?"":name).replaceFirst("(?i)\\.(mp3|m4a|aac|wav|flac|ogg|opus|mp4|wma)$", "");
        Matcher m=Pattern.compile("(?<!\\d)(\\d{1,6})(?!\\d)").matcher(stem);
        return m.find()?"第 "+Long.parseLong(m.group(1))+" 集":"本地音频";
    }
}
