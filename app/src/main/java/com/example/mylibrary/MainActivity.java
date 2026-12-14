package com.example.mylibrary;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    String bookText, authorText, pagesText;
    FirebaseFirestore db;
    EditText etBook, etAuthor, etPages;
    TextView tvStatus;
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
        db = FirebaseFirestore.getInstance();

        tvStatus = findViewById(R.id.tvStatus);

        etBook = findViewById(R.id.etBook);
        etAuthor = findViewById(R.id.etAuthor);
        etPages = findViewById(R.id.etPages);

        Button btSave = findViewById(R.id.btSave);


        btSave.setOnClickListener(v -> {
            bookText = etBook.getText().toString().trim();
            authorText = etAuthor.getText().toString().trim();
            pagesText = etPages.getText().toString().trim();

            if (bookText.isEmpty()) {
                etBook.setError("You must fill in the book's name");
                etBook.requestFocus();
                return;
            }

            if (authorText.isEmpty()) {
                etAuthor.setError("You must fill in the book's name");
                etAuthor.requestFocus();
                return;
            }

            if (pagesText.isEmpty()) {
                etPages.setError("You must fill in the pages number");
                etPages.requestFocus();
                return;
            }

            Map<String, Object> book = new HashMap<>();
            book.put("title", etBook.getText().toString());
            book.put("author", etAuthor.getText().toString());
            book.put("pages", etPages.getText().toString());

            tvStatus.setText("saving...");

            db.collection("books").document("current").set(book)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            etBook.setText("");
                            etAuthor.setText("");
                            etPages.setText("");
                            
                            tvStatus.setText("saved!");
                            Toast.makeText(MainActivity.this, "book saved!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            tvStatus.setText("saving failed: " + e.getMessage());
                        }
                    });
        });
    }
}