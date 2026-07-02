package com.example.simpledictionary;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAdd;
    ArrayList<WordModel> wordList;
    WordAdapter adapter;

    ActivityResultLauncher<Intent> launcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        if (savedInstanceState != null) {
            wordList = (ArrayList<WordModel>) savedInstanceState.getSerializable("words");
        } else {
            wordList = new ArrayList<>();
            wordList.add(new WordModel("Book", "كتاب"));
            wordList.add(new WordModel("Phone", "هاتف"));
            wordList.add(new WordModel("School", "مدرسة"));
        }

        adapter = new WordAdapter(wordList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                        Intent data = result.getData();

                        String word = data.getStringExtra("word");
                        String meaning = data.getStringExtra("meaning");
                        int position = data.getIntExtra("position", -1);

                        if (position == -1) {
                            wordList.add(new WordModel(word, meaning));
                            adapter.notifyItemInserted(wordList.size() - 1);
                            Toast.makeText(this, "Word Added", Toast.LENGTH_SHORT).show();
                        } else {
                            wordList.get(position).setWord(word);
                            wordList.get(position).setMeaning(meaning);
                            adapter.notifyItemChanged(position);
                            Toast.makeText(this, "Word Updated", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            launcher.launch(intent);
        });

        adapter.setOnItemClickListener(new WordAdapter.OnItemClickListener() {
            @Override
            public void onClick(int position) {

                Intent intent = new Intent(MainActivity.this, AddEditActivity.class);

                intent.putExtra("word", wordList.get(position).getWord());
                intent.putExtra("meaning", wordList.get(position).getMeaning());
                intent.putExtra("position", position);

                launcher.launch(intent);
            }

            @Override
            public void onLongClick(int position) {
                wordList.remove(position);
                adapter.notifyItemRemoved(position);

                Toast.makeText(MainActivity.this,
                        "Word Deleted",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putSerializable("words", wordList);
        super.onSaveInstanceState(outState);
    }
}