package com.example.mylibrary;

import android.content.Intent;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    String bookText, authorText, pagesText, readText, uid;
    FirebaseFirestore db;
    EditText etBook, etAuthor, etPages, etRead;
    TextView tvStatus, tvUser;

    void loadBook() {
        tvStatus.setText("Loading...");

        db.collection("users").document(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot doc) {
                        if (!doc.exists()) {
                            tvStatus.setText("no book saved...");
                            return;
                        }

                        etBook.setText(doc.getString("title"));
                        etAuthor.setText(doc.getString("author"));
                        Long pages = doc.getLong("pages");
                        Long read = doc.getLong("pagesRead");
                        if (pages != null) {
                            etPages.setText(String.valueOf(pages));
                        } else {
                            etPages.setText("");
                        }

                        if (read != null) {
                            etRead.setText(String.valueOf(read));
                        } else {
                            etRead.setText("");
                        }
                        if (pages == 0)
                            tvStatus.setText("you didn't start to read the book yet, good luck!");
                        else
                            tvStatus.setText("you read " + read +
                                    " out of " + pages +  "! \n that's " +
                                    (int) (((double) read / (double) pages) * 100) + "% of " +
                                    etBook.getText().toString().trim());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("failed loading:  " + e.getMessage());
                    }
                });
    }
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
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        tvStatus = findViewById(R.id.tvStatus);
        tvUser = findViewById(R.id.tvUser);

        etBook = findViewById(R.id.etBook);
        etAuthor = findViewById(R.id.etAuthor);
        etPages = findViewById(R.id.etPages);
        etRead = findViewById(R.id.etRead);

        Button btSave = findViewById(R.id.btSave);
        Button btLoad = findViewById(R.id.btLoad);
        Button btnLogout = findViewById(R.id.btnLogout);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String email = currentUser.getEmail();
            tvUser.setText("logged in as: " + email);
        }

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });


        btLoad.setOnClickListener(v -> {loadBook();});

        btSave.setOnClickListener(v -> {
            bookText = etBook.getText().toString().trim();
            authorText = etAuthor.getText().toString().trim();
            pagesText = etPages.getText().toString().trim();
            readText = etRead.getText().toString().trim();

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

            if (readText.isEmpty()) {
                etPages.setError("You must fill in the amount of pages you read");
                etPages.requestFocus();
                return;
            }

            else if (Integer.parseInt(readText) > Integer.parseInt(pagesText)){
                etRead.setError("the amount of pages you read has to be the same or less than the pages number");
                etRead.requestFocus();
                return;
            }

            Map<String, Object> book = new HashMap<>();
            book.put("title", bookText);
            book.put("author", authorText);
            book.put("pages", Integer.parseInt(pagesText));
            book.put("pagesRead", Integer.parseInt(readText));

            tvStatus.setText("saving...");

            db.collection("users").document(uid).set(book)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
//                            etBook.setText("");
//                            etAuthor.setText("");
//                            etPages.setText("");
//                            etRead.setText("");
                            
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

        loadBook();
    }
}