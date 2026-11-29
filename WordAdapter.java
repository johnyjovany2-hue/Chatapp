package com.wordsphere.app;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.Holder> {
    public interface Listener { void onOpen(Word w); void onFavorite(Word w); void onSpeak(Word w); }
    private final List<Word> words=new ArrayList<>();
    private final Listener listener;
    private boolean reverse=false;
    public WordAdapter(Listener l){listener=l;}
    public void setWords(List<Word> data,boolean rev){words.clear();words.addAll(data);reverse=rev;notifyDataSetChanged();}
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p,int v){
        return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_word,p,false));
    }
    @Override public void onBindViewHolder(@NonNull Holder h,int pos){
        Word w=words.get(pos); h.primary.setText(reverse?w.english:w.oromo);
        h.secondary.setText(reverse?w.oromo:w.english); h.category.setText(w.category);
        h.favorite.setImageResource(w.favorite?android.R.drawable.btn_star_big_on:android.R.drawable.btn_star_big_off);
        h.itemView.setOnClickListener(v->listener.onOpen(w));
        h.favorite.setOnClickListener(v->listener.onFavorite(w));
        h.speak.setOnClickListener(v->listener.onSpeak(w));
    }
    @Override public int getItemCount(){return words.size();}
    static class Holder extends RecyclerView.ViewHolder {
        TextView primary,secondary,category; ImageButton favorite,speak;
        Holder(View v){super(v);primary=v.findViewById(R.id.wordPrimary);secondary=v.findViewById(R.id.wordSecondary);
            category=v.findViewById(R.id.wordCategory);favorite=v.findViewById(R.id.favoriteButton);speak=v.findViewById(R.id.speakButton);}
    }
}
