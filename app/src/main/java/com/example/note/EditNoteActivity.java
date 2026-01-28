package com.example.note;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class EditNoteActivity extends AppCompatActivity {

    public static final String EXTRA_DATE = "extra_date";
    public static final String EXTRA_NOTE_ID = "extra_note_id";

    private TextView tvDate;
    private EditText etTitle, etContent;
    private android.widget.RadioGroup rgDisplayMode;
    private android.widget.RadioButton rbShowByDate, rbShowByTitle;
    private Button btnSave, btnDelete;
    private ImageButton btnBack;

    private NoteDbHelper dbHelper;
    private String date;
    private long noteId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        tvDate = findViewById(R.id.tvDate);
        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        rgDisplayMode = findViewById(R.id.rgDisplayMode);
        rbShowByDate = findViewById(R.id.rbShowByDate);
        rbShowByTitle = findViewById(R.id.rbShowByTitle);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new NoteDbHelper(this);

        // Lấy id note (nếu sửa note cũ) và ngày
        noteId = getIntent().getLongExtra(EXTRA_NOTE_ID, -1);
        date = getIntent().getStringExtra(EXTRA_DATE);

        if (noteId != -1) {
            // Sửa note cũ: load đầy đủ từ DB
            NoteDbHelper.NoteItem item = dbHelper.getNoteById(noteId);
            if (item != null) {
                date = item.date;
                etTitle.setText(item.title);
                etContent.setText(item.content);
                if (item.displayMode == 0) {
                    rbShowByDate.setChecked(true);
                } else {
                    rbShowByTitle.setChecked(true);
                }
            }
        } else {
            // Note mới
            if (date == null) {
                date = "";
            }
            // Mặc định tên theo tiêu đề
            rbShowByTitle.setChecked(true);
        }

        tvDate.setText("Ngày: " + date);

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String body = etContent.getText().toString();

            String combined = (title + body).trim();
            if (combined.isEmpty()) {
                // nếu trống hoàn toàn thì xóa note (nếu đang sửa)
                if (noteId != -1) {
                    dbHelper.deleteNote(noteId);
                }
            } else {
                int displayMode = rbShowByDate.isChecked() ? 0 : 1;
                if (noteId == -1) {
                    noteId = dbHelper.insertNote(date, title, body, displayMode);
                } else {
                    dbHelper.updateNote(noteId, date, title, body, displayMode);
                }
            }
            Toast.makeText(this, "Đã lưu ghi chú", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });

        btnDelete.setOnClickListener(v -> {
            // xóa hẳn ghi chú
            if (noteId != -1) {
                dbHelper.deleteNote(noteId);
            }
            etTitle.setText("");
            etContent.setText("");
            Toast.makeText(this, "Đã xóa ghi chú", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });

        btnBack.setOnClickListener(v -> finish());
    }
}


