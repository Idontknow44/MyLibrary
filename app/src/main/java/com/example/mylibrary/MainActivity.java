package com.example.mylibrary;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    String bookText;
    String authorText;
    String pagesText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etBook = findViewById(R.id.etBook);
        EditText etAuthor = findViewById(R.id.etAuthor);
        EditText etPages = findViewById(R.id.etPages);

        Button btSave = findViewById(R.id.btSave);


        btSave.setOnClickListener(v -> {
            bookText = etBook.getText().toString().trim();
            if (pagesText.isEmpty()) {
                etBook.setError("You must fill in the book's name");
                etBook.requestFocus();
                return;
            }
        });
        btSave.setOnClickListener(v -> {
            authorText = etAuthor.getText().toString().trim();
            if (pagesText.isEmpty()) {
                etAuthor.setError("You must fill in the book's name");
                etAuthor.requestFocus();
                return;
            }
        });

        btSave.setOnClickListener(v -> {
            pagesText = etPages.getText().toString().trim();
            if (pagesText.isEmpty()) {
                etPages.setError("You must fill in the pages number");
                etPages.requestFocus();
                return;
            }
        });
        int book = Integer.parseInt(bookText);
        int author = Integer.parseInt(authorText);
        int pages = Integer.parseInt(pagesText);
    }
}