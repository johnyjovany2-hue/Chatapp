package com.wordsphere.app;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.*;

public class MainActivity extends AppCompatActivity implements WordAdapter.Listener {
    private DictionaryDb db;
    private WordAdapter adapter;
    private boolean reverse=false, favorites=false, dark=false;
    private String currentFilter="all";
    private TextToSpeech tts;
    private EditText search;
    private TextView count, dailyOromo, dailyEnglish, dailyDefinition, resultsTitle;
    private MaterialButtonToggleGroup toggle;

    @Override protected void onCreate(Bundle state){
        super.onCreate(state); setContentView(R.layout.activity_main);
        db=new DictionaryDb(this);
        search=findViewById(R.id.searchInput); count=findViewById(R.id.resultCount);
        dailyOromo=findViewById(R.id.dailyOromo); dailyEnglish=findViewById(R.id.dailyEnglish);
        dailyDefinition=findViewById(R.id.dailyDefinition); resultsTitle=findViewById(R.id.resultsTitle);
        toggle=findViewById(R.id.languageToggle);
        RecyclerView list=findViewById(R.id.wordList); list.setLayoutManager(new LinearLayoutManager(this));
        adapter=new WordAdapter(this); list.setAdapter(adapter);
        tts=new TextToSpeech(this,status->{});
        showDaily(); refresh();
        toggle.addOnButtonCheckedListener((g,id,checked)->{if(checked){reverse=id==R.id.englishToOromo;refresh();}});
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){refresh();}
            public void afterTextChanged(Editable e){}
        });
        findViewById(R.id.themeButton).setOnClickListener(v->{
            dark=!dark;
            getDelegate().setLocalNightMode(dark?androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES:androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        });
        BottomNavigationView nav=findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item->{
            int id=item.getItemId();
            if(id==R.id.nav_home){currentFilter="all";resultsTitle.setText("Explore words");}
            else if(id==R.id.nav_favorites){currentFilter="favorites";resultsTitle.setText("Your favorites");}
            else if(id==R.id.nav_history){showHistory();return true;}
            else if(id==R.id.nav_settings){showSettings();return true;}
            refresh(); return true;
        });
    }
    private void showDaily(){
        Word w=db.daily(); if(w!=null){dailyOromo.setText(w.oromo);dailyEnglish.setText(w.english);dailyDefinition.setText(w.definition);}
        findViewById(R.id.dailyCard).setOnClickListener(v->{if(w!=null)onOpen(w);});
    }
    private void refresh(){
        List<Word> words=db.search(search.getText()==null?"":search.getText().toString().trim(),reverse,currentFilter);
        adapter.setWords(words,reverse); count.setText(words.size()+" words");
    }
    private void showHistory(){currentFilter="all";resultsTitle.setText("Recently viewed");adapter.setWords(db.history(),reverse);count.setText("Recent words");}
    @Override public void onOpen(Word w){
        db.addHistory(w.id);
        String primary=reverse?w.english:w.oromo;
        String secondary=reverse?w.oromo:w.english;
        new MaterialAlertDialogBuilder(this).setTitle(primary+"  •  "+secondary)
            .setMessage("Meaning\n"+w.definition+"\n\nExample\n"+w.example+"\n\nCategory: "+w.category)
            .setPositiveButton("Speak", (d,x)->onSpeak(w)).setNegativeButton("Close",null).show();
    }
    @Override public void onFavorite(Word w){db.favorite(w.id,!w.favorite);refresh();Toast.makeText(this,w.favorite?"Removed from favorites":"Added to favorites",Toast.LENGTH_SHORT).show();}
    @Override public void onSpeak(Word w){
        if(tts!=null){String text=reverse?w.english:w.oromo;tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"wordsphere");}
    }
    private void showSettings(){
        String[] options={"About WordSphere","Share WordSphere","App information"};
        new MaterialAlertDialogBuilder(this).setTitle("Settings").setItems(options,(d,which)->{
            if(which==0)new MaterialAlertDialogBuilder(this).setTitle("About WordSphere").setMessage("WordSphere is an Afaan Oromoo ↔ English dictionary designed for learning and everyday use.\n\nThis starter version includes a small sample dictionary and offline search.").setPositiveButton("OK",null).show();
            else if(which==1){android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(android.content.Intent.EXTRA_TEXT,"Try WordSphere, Afaan Oromoo ↔ English Dictionary!");startActivity(android.content.Intent.createChooser(i,"Share"));}
            else new MaterialAlertDialogBuilder(this).setTitle("App information").setMessage("Version 1.0\nOffline sample database\nJava + SQLite").setPositiveButton("OK",null).show();
        }).show();
    }
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
