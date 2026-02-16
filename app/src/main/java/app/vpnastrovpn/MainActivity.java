package app.vpnastrovpn;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextStorageGB, editTextPhotoMB;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPhotoStorageCountResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextStorageGB = findViewById(R.id.editTextStorageGB);
        editTextPhotoMB = findViewById(R.id.editTextPhotoMB);
        btnCalculate = findViewById(R.id.btnCalculatePhotoStorageCount);
        btnCopy = findViewById(R.id.btnCopyPhotoStorageCount);
        btnShare = findViewById(R.id.btnSharePhotoStorageCount);
        btnReset = findViewById(R.id.btnResetPhotoStorageCount);
        resultCard = findViewById(R.id.resultCardPhotoStorageCount);
        textPhotoStorageCountResult = findViewById(R.id.textPhotoStorageCountResult);

        resultCard.setVisibility(View.VISIBLE);
        textPhotoStorageCountResult.setText("Photos storable will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePhotoStorageCount();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculatePhotoStorageCount() {
        String gbStr = editTextStorageGB.getText().toString().trim();
        String mbStr = editTextPhotoMB.getText().toString().trim();

        if (gbStr.isEmpty() || mbStr.isEmpty()) {
            Toast.makeText(this, "Enter storage and photo size.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double storageGB = Double.parseDouble(gbStr);
            double photoMB = Double.parseDouble(mbStr);

            if (storageGB <= 0 || photoMB <= 0) {
                resultText = "Storage and photo size must be > 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double totalMB = storageGB * 1024;
                int photoCount = (int)(totalMB / photoMB);
                resultText = "Photos Storable: " + photoCount;
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textPhotoStorageCountResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textPhotoStorageCountResult.setText("Photos storable will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PhotoStorageCount Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextStorageGB.setText("");
        editTextPhotoMB.setText("");
        resultText = "";
        textPhotoStorageCountResult.setText("Photos storable will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}