package com.example.eventapp2024_2025;

import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventapp2024_2025.databinding.ActivityAddEventBinding;
import com.example.eventapp2024_2025.databinding.BottomSheetImageSourceBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AddEventActivity extends AppCompatActivity {

    private static final int MAX_PHOTO_SIZE = 500;

    ActivityAddEventBinding binding;
    MyViewModel viewModel;
    Bitmap eventPhoto;
    Date eventDate;
    int userId;
    List<Category> categories = new ArrayList<>();
    boolean categoriesAdded = false;

    private final ActivityResultLauncher<Uri> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), success -> {
                File file = getCameraFile();
                if (success) {
                    setEventPhoto(Utils.loadScaledBitmap(this, getCameraUri(), MAX_PHOTO_SIZE));
                }
                file.delete();
            });

    private final ActivityResultLauncher<PickVisualMediaRequest> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    setEventPhoto(Utils.loadScaledBitmap(this, uri, MAX_PHOTO_SIZE));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAddEventBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        final int headerPaddingTop = binding.headerLayout.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            binding.headerLayout.setPadding(binding.headerLayout.getPaddingLeft(),
                    headerPaddingTop + systemBars.top,
                    binding.headerLayout.getPaddingRight(),
                    binding.headerLayout.getPaddingBottom());
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(MyViewModel.class);
        userId = getIntent().getIntExtra("userId", -1);

        if (userId <= 0) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.backIv.setOnClickListener(v -> {
            finish();
        });

        binding.chooseImageBt.setOnClickListener(v -> showImageSourceSheet());
        binding.eventPhotoIv.setOnClickListener(v -> showImageSourceSheet());

        binding.dateBt.setText("Use Today's Date");
        binding.dateBt.setOnClickListener(v -> {
            eventDate = new Date();
            binding.dateBt.setText(eventDate.toString());
        });

        viewModel.getAllCategories().observe(this, categoryList -> {
            if (categoryList != null) {
                categories = categoryList;
                if (categories.isEmpty() && !categoriesAdded) {
                    categoriesAdded = true;
                    viewModel.insertCategory(new Category("Technology"));
                    viewModel.insertCategory(new Category("Education"));
                    viewModel.insertCategory(new Category("Sports"));
                }

                ArrayList<String> names = new ArrayList<>();
                for (Category category : categories) {
                    names.add(category.getCategoryName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(AddEventActivity.this,
                        android.R.layout.simple_spinner_item, names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.categorySp.setAdapter(adapter);
            }
        });

        binding.saveEventBt.setOnClickListener(v -> {
            String title = binding.titleEt.getText().toString().trim();
            String location = binding.locationEt.getText().toString().trim();
            String price = binding.priceEt.getText().toString().trim();
            String tickets = binding.ticketsEt.getText().toString().trim();
            String description = binding.descriptionEt.getText().toString().trim();

            if (title.isEmpty() || location.isEmpty() || price.isEmpty()
                    || tickets.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Fill All Fields", Toast.LENGTH_SHORT).show();
            } else if (eventPhoto == null) {
                Toast.makeText(this, "Choose Event Image", Toast.LENGTH_SHORT).show();
            } else if (eventDate == null) {
                Toast.makeText(this, "Select Event Date", Toast.LENGTH_SHORT).show();
            } else if (categories.isEmpty() || binding.categorySp.getSelectedItemPosition() < 0) {
                Toast.makeText(this, "Select Category", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    double ticketPrice = Double.parseDouble(price);
                    int numberOfTickets = Integer.parseInt(tickets);
                    if (ticketPrice < 0 || numberOfTickets <= 0) {
                        Toast.makeText(this, "Invalid Price or Tickets", Toast.LENGTH_SHORT).show();
                    } else {
                        int categoryId = categories.get(binding.categorySp.getSelectedItemPosition()).getCategoryId();
                        Event event = new Event(title, location, eventDate, userId,
                                ticketPrice, description, categoryId, eventPhoto,
                                binding.virtualSwitch.isChecked(), numberOfTickets);
                        viewModel.insertEvent(event);
                        finish();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Enter Valid Numbers", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showImageSourceSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        BottomSheetImageSourceBinding sheet = BottomSheetImageSourceBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheet.getRoot());

        sheet.removeOptionLl.setVisibility(eventPhoto != null ? View.VISIBLE : View.GONE);

        sheet.cameraOptionLl.setOnClickListener(v -> {
            dialog.dismiss();
            openCamera();
        });

        sheet.galleryOptionLl.setOnClickListener(v -> {
            dialog.dismiss();
            galleryLauncher.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });

        sheet.removeOptionLl.setOnClickListener(v -> {
            dialog.dismiss();
            removeEventPhoto();
        });

        dialog.show();
    }

    private void openCamera() {
        try {
            cameraLauncher.launch(getCameraUri());
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    private File getCameraFile() {
        File dir = new File(getCacheDir(), "images");
        dir.mkdirs();
        return new File(dir, "event_photo.jpg");
    }

    private Uri getCameraUri() {
        return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", getCameraFile());
    }

    private void setEventPhoto(Bitmap bitmap) {
        if (bitmap == null) {
            Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            return;
        }
        eventPhoto = bitmap;
        binding.eventPhotoIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        binding.eventPhotoIv.setImageBitmap(eventPhoto);
        binding.chooseImageBt.setText("Change Image");
    }

    private void removeEventPhoto() {
        eventPhoto = null;
        binding.eventPhotoIv.setScaleType(ImageView.ScaleType.CENTER);
        binding.eventPhotoIv.setImageResource(R.drawable.ic_photo_placeholder);
        binding.chooseImageBt.setText("Choose Image");
    }
}
