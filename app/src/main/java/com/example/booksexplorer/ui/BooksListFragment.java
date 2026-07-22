package com.example.booksexplorer.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.booksexplorer.R;
import com.example.booksexplorer.model.Book;
import com.example.booksexplorer.network.FetchBooksTask;
import com.example.booksexplorer.util.NotificationHelper;
import com.example.booksexplorer.viewmodel.SharedBooksViewModel;

import java.util.List;


public class BooksListFragment extends Fragment {

    public interface OnBookSelectedListener {
        void onBookSelected();
    }

    private static final String DEFAULT_QUERY = "bestsellers";

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyStateText;
    private Button retryButton;
    private EditText searchInput;
    private Button searchButton;

    private BooksAdapter adapter;
    private SharedBooksViewModel viewModel;
    private OnBookSelectedListener bookSelectedListener;

    private FetchBooksTask currentTask;
    private String currentQuery = DEFAULT_QUERY;
    private String currentSort = "relevance"; // or "newest"

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnBookSelectedListener) {
            bookSelectedListener = (OnBookSelectedListener) context;
        }
        setHasOptionsMenu(true); // Options Menu (متطلب: menu من نوع Options/Context/Popup)
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_books_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SharedBooksViewModel.class);

        recyclerView = view.findViewById(R.id.recycler_books);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        emptyStateText = view.findViewById(R.id.txt_empty_state);
        retryButton = view.findViewById(R.id.btn_retry);
        searchInput = view.findViewById(R.id.input_search);
        searchButton = view.findViewById(R.id.btn_search);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BooksAdapter(this::handleBookClick);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(() -> loadBooks(currentQuery, currentSort, false));

        searchButton.setOnClickListener(v -> performSearch());

        retryButton.setOnClickListener(v -> loadBooks(currentQuery, currentSort, true));

        viewModel.getSelectedBook().observe(getViewLifecycleOwner(), book -> {
            if (book != null) adapter.setSelectedKey(book.getKey());
        });

        loadBooks(currentQuery, currentSort, true);
    }

    private void performSearch() {
        String q = searchInput.getText().toString().trim();
        if (q.isEmpty()) return;
        currentQuery = q;
        loadBooks(currentQuery, currentSort, true);
    }

    private void handleBookClick(Book book) {
        viewModel.setSelectedBook(book);
        if (bookSelectedListener != null) bookSelectedListener.onBookSelected();
    }

    private void loadBooks(String query, String sortOrder, boolean showFullLoader) {
        if (currentTask != null) currentTask.cancel(true);

        if (showFullLoader) {
            progressBar.setVisibility(View.VISIBLE);
            emptyStateText.setVisibility(View.GONE);
            retryButton.setVisibility(View.GONE);
        }

        currentTask = new FetchBooksTask(query, sortOrder, new FetchBooksTask.Callback() {
            @Override
            public void onSuccess(List<Book> books) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                adapter.submitList(books);
                viewModel.setBooks(books);

                if (books.isEmpty()) {
                    emptyStateText.setVisibility(View.VISIBLE);
                    emptyStateText.setText(R.string.empty_results);
                    retryButton.setVisibility(View.GONE);
                } else {
                    emptyStateText.setVisibility(View.GONE);
                    retryButton.setVisibility(View.GONE);
                }

                NotificationHelper.showSuccess(requireContext(),
                        "تم جلب " + books.size() + " كتاب بنجاح");
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText(message);
                retryButton.setVisibility(View.VISIBLE);

                NotificationHelper.showError(requireContext(), message);
            }
        });
        currentTask.execute();
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_main, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_relevance) {
            currentSort = "relevance";
            loadBooks(currentQuery, currentSort, true);
            return true;
        } else if (id == R.id.sort_newest) {
            currentSort = "newest";
            loadBooks(currentQuery, currentSort, true);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (currentTask != null) currentTask.cancel(true);
    }
}
