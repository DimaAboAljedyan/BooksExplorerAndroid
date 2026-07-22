package com.example.booksexplorer.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.booksexplorer.R;
import com.example.booksexplorer.model.Book;
import com.example.booksexplorer.viewmodel.SharedBooksViewModel;

import java.util.List;
import java.util.Locale;

/**
 * Tab 2: يعرض تفاصيل الكتاب المختار. يعرض الكتاب الأول تلقائياً إذا لم يتم اختيار شيء
 * (يتم هذا فعلياً داخل SharedBooksViewModel.setBooks).
 */
public class BookDetailsFragment extends Fragment {

    private View emptyState;
    private View detailsContainer;
    private ImageView cover;
    private TextView title, authors, rating, publishYear, publisher, pages, language;
    private TextView subjectsText;
    private Button openLibraryButton;

    private SharedBooksViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_book_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SharedBooksViewModel.class);

        emptyState = view.findViewById(R.id.layout_empty_state);
        detailsContainer = view.findViewById(R.id.layout_details_content);
        cover = view.findViewById(R.id.img_cover_large);
        title = view.findViewById(R.id.txt_book_title);
        authors = view.findViewById(R.id.txt_book_authors);
        rating = view.findViewById(R.id.txt_book_rating);
        publishYear = view.findViewById(R.id.txt_publish_year);
        publisher = view.findViewById(R.id.txt_publisher);
        pages = view.findViewById(R.id.txt_pages);
        language = view.findViewById(R.id.txt_language);
        subjectsText = view.findViewById(R.id.txt_subjects);
        openLibraryButton = view.findViewById(R.id.btn_open_library);

        viewModel.getSelectedBook().observe(getViewLifecycleOwner(), this::renderBook);
    }

    private void renderBook(Book book) {
        if (book == null) {
            emptyState.setVisibility(View.VISIBLE);
            detailsContainer.setVisibility(View.GONE);
            return;
        }

        emptyState.setVisibility(View.GONE);
        detailsContainer.setVisibility(View.VISIBLE);

        title.setText(book.getTitle());
        authors.setText(book.getAuthorsText());

        if (book.getRatingsAverage() != null && book.getRatingsAverage() > 0) {
            rating.setVisibility(View.VISIBLE);
            String countText = book.getRatingsCount() != null
                    ? " · " + book.getRatingsCount() + " تقييم" : "";
            rating.setText(String.format(Locale.getDefault(), "★ %.1f%s",
                    book.getRatingsAverage(), countText));
        } else {
            rating.setVisibility(View.GONE);
        }

        setRow(publishYear, R.string.publish_year,
                book.getFirstPublishYear() != null ? String.valueOf(book.getFirstPublishYear()) : null);

        String publisherText = (book.getPublishers() != null && !book.getPublishers().isEmpty())
                ? String.join(", ", book.getPublishers().subList(0, Math.min(2, book.getPublishers().size())))
                : null;
        setRow(publisher, R.string.publisher, publisherText);

        setRow(pages, R.string.pages,
                book.getNumberOfPagesMedian() != null ? book.getNumberOfPagesMedian() + " صفحة" : null);

        String langText = (book.getLanguages() != null && !book.getLanguages().isEmpty())
                ? String.join(", ", book.getLanguages()).toUpperCase(Locale.ROOT)
                : null;
        setRow(language, R.string.language, langText);

        List<String> subjects = book.getSubjects();
        if (subjects != null && !subjects.isEmpty()) {
            subjectsText.setVisibility(View.VISIBLE);
            int limit = Math.min(8, subjects.size());
            subjectsText.setText(String.join("  •  ", subjects.subList(0, limit)));
        } else {
            subjectsText.setVisibility(View.GONE);
        }

        Glide.with(requireContext())
                .load(book.getCoverUrl("L"))
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .into(cover);

        openLibraryButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(book.getOpenLibraryUrl()));
            startActivity(intent);
        });
    }

    private void setRow(TextView view, int labelResId, @Nullable String value) {
        if (value == null || value.isEmpty()) {
            view.setVisibility(View.GONE);
            return;
        }
        view.setVisibility(View.VISIBLE);
        view.setText(getString(labelResId) + "  ·  " + value);
    }
}
