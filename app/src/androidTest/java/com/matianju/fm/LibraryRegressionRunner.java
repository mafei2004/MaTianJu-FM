package com.matianju.fm;

import android.app.Instrumentation;
import android.os.Bundle;
import java.util.*;

/** Real Android SQLite regression checks; uses an isolated database, never the user's library. */
public final class LibraryRegressionRunner extends Instrumentation {
    private LibraryDb db;
    private static final String TEST_DB="library-selection-regression.db";
    private static final String TREE="content://com.android.externalstorage.documents/tree/primary%3ABooks";
    private int passed;
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            reset();select("");scan("A",null);scan("B",null);check(!has("A")&&!has("B"),"reproduced scanned-but-unregistered legacy case");select("A");select("B");check(has("A")&&has("B"),"explicit registration fixes covered selections");pass();
            reset();select("A");scan("A",null);select("B");scan("B",null);check(has("A")&&has("B"),"two sibling selections both visible");pass();
            select("");check(has("A")&&has("B"),"selecting parent does not remove explicit children");pass();
            select("B");check(count("B")==1,"same directory is not duplicated");pass();
            db.saveProgress(trackUri("A"),23000,90000,false);db.removeScanRoot(id("B"));check(has("A")&&!has("B")&&db.track(trackUri("A")).position==23000,"removing second book preserves first and progress");pass();

            reset();select("");scan("A",null);scan("B",null);db.saveProgress(trackUri("B"),17000,90000,false);
            db.setSetting("detached_selections_repaired_v1","0");
            check(has("A")&&has("B")&&db.track(trackUri("B")).position==17000,"upgrade recovers detached invisible selections without losing progress");pass();
            db.excludeFolder(db.folder(id("B")));check(!has("B"),"excluded selection is not resurrected");pass();

            reset();select("");select("B");scanParent();check(has("B"),"explicit child remains visible under registered parent");
            db.removeScanRoot(id(""));check(has("B")&&db.track(trackUri("B"))!=null,"removing parent preserves independently added child");pass();
            Bundle ok=new Bundle();ok.putString("stream","\nLibrary regression checks: "+passed+" passed\n");finish(-1,ok);
        }catch(Throwable error){result.putString("stream","\nFAILED after "+passed+": "+error+"\n");finish(1,result);}
        finally{if(db!=null)db.close();getTargetContext().deleteDatabase(TEST_DB);}
    }
    private void reset(){if(db!=null)db.close();getTargetContext().deleteDatabase(TEST_DB);db=new LibraryDb(getTargetContext(),TEST_DB);db.upsertRoot(TREE,"Books");db.setSetting("scan_roots_migrated","1");db.setSetting("detached_selections_repaired_v1","1");}
    private String doc(String name){return "primary:Books"+(name.isEmpty()?"":"/"+name);}
    private String id(String name){return TREE+"#"+doc(name);}
    private String trackUri(String name){return "content://regression/"+name+"/001.mp3";}
    private void select(String name){db.upsertScanRoot(TREE,doc(name),name.isEmpty()?"Books":name,"Books/"+name);}
    private LibraryDb.Folder folder(String name,String parent){LibraryDb.Folder f=new LibraryDb.Folder();f.id=id(name);f.rootUri=TREE;f.parentId=parent;f.name=name;f.path="Books/"+name;return f;}
    private LibraryDb.Track track(String name){LibraryDb.Track t=new LibraryDb.Track();t.uri=trackUri(name);t.name="001.mp3";t.folderId=id(name);t.duration=90000;return t;}
    private void scan(String name,String parent){db.replaceSubtree(id(name),Collections.singletonList(folder(name,parent)),Collections.singletonList(track(name)));}
    private void scanParent(){db.replaceSubtree(id(""),Arrays.asList(folder("",null),folder("B",id(""))),Collections.singletonList(track("B")));}
    private int count(String name){int count=0;for(LibraryDb.Folder f:db.topLevelFolders())if(f.id.equals(id(name)))count++;return count;}
    private boolean has(String name){return count(name)==1;}
    private void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private void pass(){passed++;}
}
