package com.example.note;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView lvDates;
    private FloatingActionButton fabAdd;

    private NoteDbHelper dbHelper;
    private ArrayAdapter<String> datesAdapter;
    private ArrayList<NoteDbHelper.NoteItem> notes = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new NoteDbHelper(this);

        lvDates = findViewById(R.id.lvDates);
        fabAdd = findViewById(R.id.fabAdd);

        loadDatesList();

        lvDates.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < notes.size()) {
                NoteDbHelper.NoteItem item = notes.get(position);
                openEditScreen(item.id, item.date);
            }
        });

        fabAdd.setOnClickListener(v -> {
            // Mở lịch, chọn ngày để tạo/chỉnh ghi chú
            Calendar cal = Calendar.getInstance();
            int y = cal.get(Calendar.YEAR);
            int m = cal.get(Calendar.MONTH);
            int d = cal.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        // tháng +1 vì Calendar đếm từ 0
                        int realMonth = month + 1;
                        String date = String.format("%02d-%02d-%04d", dayOfMonth, realMonth, year);
                        // Tạo note mới cho ngày được chọn
                        openEditScreen(-1, date);
                    },
                    y, m, d
            );
            dialog.show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // mỗi lần quay lại màn hình chính thì load lại danh sách ngày
        loadDatesList();
    }

    private void loadDatesList() {
        List<NoteDbHelper.NoteItem> allNotes = dbHelper.getAllNotes();
        notes.clear();
        notes.addAll(allNotes);

        // Xây danh sách hiển thị: theo mode của từng note
        ArrayList<String> displayList = new ArrayList<>();
        for (NoteDbHelper.NoteItem item : notes) {
            String label;
            if (item.displayMode == 0) { // theo ngày
                label = item.date;
            } else { // theo tiêu đề
                if (item.title != null && !item.title.trim().isEmpty()) {
                    label = item.title.trim();
                } else {
                    label = item.date;
                }
            }
            displayList.add(label);
        }

        if (datesAdapter == null) {
            datesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
            lvDates.setAdapter(datesAdapter);
        } else {
            datesAdapter.clear();
            datesAdapter.addAll(displayList);
            datesAdapter.notifyDataSetChanged();
        }
    }

    private void openEditScreen(long noteId, String date) {
        android.content.Intent intent = new android.content.Intent(this, EditNoteActivity.class);
        intent.putExtra(EditNoteActivity.EXTRA_NOTE_ID, noteId);
        intent.putExtra(EditNoteActivity.EXTRA_DATE, date);
        startActivity(intent);
    }
}