package com.wordsphere.app;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

public class DictionaryDb extends SQLiteOpenHelper {
    public DictionaryDb(Context c) { super(c, "wordsphere.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE words(id INTEGER PRIMARY KEY AUTOINCREMENT, oromo TEXT NOT NULL, english TEXT NOT NULL, definition TEXT, example TEXT, category TEXT, favorite INTEGER DEFAULT 0)");
        String[][] rows = {
            {"nagaa","peace","A state of calm, safety, and freedom from conflict.","Nagaan siif haa ta'u.","Greeting"},
            {"jaalala","love","A strong feeling of care and affection.","Jaalalli jireenya bareechisa.","Feeling"},
            {"mana","house","A building where people live.","Mana koo keessatti nan jiraadha.","Home"},
            {"bishaan","water","A clear liquid essential for life.","Bishaan dhugi.","Nature"},
            {"barumsa","education","The process of learning and gaining knowledge.","Barumsi furtuu milkaa'inaati.","Learning"},
            {"hiriyyaa","friend","A person whom you know and like.","Inni hiriyyaa koo ti.","People"},
            {"galatoomi","thank you","Words used to show gratitude.","Gargaarsa keetiif galatoomi.","Greeting"},
            {"beekumsa","knowledge","Information and understanding gained through learning.","Beekumsi humna dha.","Learning"},
            {"gammachuu","happiness","The feeling of being happy.","Gammachuun barbaachisaa dha.","Feeling"},
            {"nyaata","food","Things that people or animals eat.","Nyaata fayya qabeessa nyaadhu.","Food"},
            {"adduu","sun","The star that gives Earth light and heat.","Adduun ni baati.","Nature"},
            {"barreessuu","to write","To form letters or words on a surface.","Maqaa kee barreessi.","Learning"},
            {"dubbisuu","to read","To look at and understand written words.","Kitaaba dubbisuu nan jaalladha.","Learning"},
            {"guddaa","big","Large in size or amount.","Manni guddaa dha.","Description"},
            {"xiqqaa","small","Little in size or amount.","Kitaabni xiqqaa dha.","Description"},
            {"boru","tomorrow","The day after today.","Boru wal argina.","Time"},
            {"har'a","today","The present day.","Har'a baranna.","Time"},
            {"biyya","country","An area of land with its own government.","Itoophiyaan biyya koo ti.","Place"},
            {"maatii","family","A group of people related to one another.","Maatii koo nan jaalladha.","People"},
            {"hojii","work","An activity involving mental or physical effort.","Hojii gaarii hojjedhu.","Daily life"}
        };
        for (String[] r : rows) {
            ContentValues v=new ContentValues(); v.put("oromo",r[0]); v.put("english",r[1]);
            v.put("definition",r[2]); v.put("example",r[3]); v.put("category",r[4]);
            db.insert("words",null,v);
        }
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldV,int newV) {}
    private Word read(Cursor c) {
        return new Word(c.getInt(0),c.getString(1),c.getString(2),c.getString(3),
            c.getString(4),c.getString(5),c.getInt(6)==1);
    }
    public List<Word> search(String q, boolean reverse, String filter) {
        List<Word> out=new ArrayList<>(); SQLiteDatabase db=getReadableDatabase();
        String col=reverse?"english":"oromo";
        String sql="SELECT * FROM words WHERE ("+col+" LIKE ? OR "+(reverse?"oromo":"english")+" LIKE ?)";
        if ("favorites".equals(filter)) sql+=" AND favorite=1";
        if ("all".equals(filter)) sql="SELECT * FROM words";
        sql+=" ORDER BY oromo LIMIT 150";
        try(Cursor c=db.rawQuery(sql,new String[]{"%"+q+"%","%"+q+"%"})) {
            while(c.moveToNext()) out.add(read(c));
        }
        return out;
    }
    public List<Word> all() { return search("",false,"all"); }
    public Word daily() {
        try(Cursor c=getReadableDatabase().rawQuery("SELECT * FROM words ORDER BY (CAST(strftime('%d','now') AS INTEGER) % (SELECT COUNT(*) FROM words)) LIMIT 1",null)) {
            if(c.moveToFirst()) return read(c);
        } return null;
    }
    public void favorite(int id,boolean value) {
        ContentValues v=new ContentValues(); v.put("favorite",value?1:0);
        getWritableDatabase().update("words",v,"id=?",new String[]{String.valueOf(id)});
    }
    public void addHistory(int id) {
        ContentValues v=new ContentValues(); v.put("word_id",id); v.put("viewed_at",System.currentTimeMillis());
        getWritableDatabase().execSQL("CREATE TABLE IF NOT EXISTS history(word_id INTEGER, viewed_at INTEGER)");
        getWritableDatabase().insert("history",null,v);
    }
    public List<Word> history() {
        List<Word> out=new ArrayList<>();
        String sql="SELECT words.* FROM history JOIN words ON words.id=history.word_id GROUP BY words.id ORDER BY MAX(history.viewed_at) DESC LIMIT 40";
        try(Cursor c=getReadableDatabase().rawQuery(sql,null)){while(c.moveToNext())out.add(read(c));}
        return out;
    }
}
