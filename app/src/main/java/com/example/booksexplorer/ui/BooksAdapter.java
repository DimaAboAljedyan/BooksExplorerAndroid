package com.example.booksexplorer.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.booksexplorer.R;
import com.example.booksexplorer.model.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class BooksAdapter extends RecyclerView.Adapter<BooksAdapter.BookViewHolder> {

    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    private List<Book> books = new ArrayList<>();
    private String selectedKey = null;
    private final OnBookClickListener listener;

    public BooksAdapter(OnBookClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Book> newBooks) {
        this.books = newBooks != null ? newBooks : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setSelectedKey(String key) {
        this.selectedKey = key;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.bind(book, book.getKey() != null && book.getKey().equals(selectedKey), listener);
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        ImageView cover;
        TextView title;
        TextView authors;
        TextView category;
        TextView rating;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card_book);
            cover = itemView.findViewById(R.id.img_cover);
            title = itemView.findViewById(R.id.txt_title);
            authors = itemView.findViewById(R.id.txt_authors);
            category = itemView.findViewById(R.id.txt_category);
            rating = itemView.findViewById(R.id.txt_rating);
        }

        void bind(Book book, boolean isSelected, OnBookClickListener listener) {
            title.setText(book.getTitle());
            authors.setText(book.getAuthorsText());

            String categoryText = "";
            if (book.getSubjects() != null && !book.getSubjects().isEmpty()) {
                categoryText = book.getSubjects().get(0);
            } else if (book.getFirstPublishYear() != null) {
                categoryText = String.valueOf(book.getFirstPublishYear());
            }
            category.setText(categoryText);
            category.setVisibility(categoryText.isEmpty() ? View.GONE : View.VISIBLE);

            if (book.getRatingsAverage() != null && book.getRatingsAverage() > 0) {
                rating.setVisibility(View.VISIBLE);
                rating.setText(String.format(Locale.getDefault(), "★ %.1f", book.getRatingsAverage()));
            } else {
                rating.setVisibility(View.GONE);
            }

            String coverUrl = book.getCoverUrl("M");
            Glide.with(itemView.getContext())
                    .load(coverUrl)
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .centerCrop()
                    .into(cover);

            card.setCardBackgroundColor(itemView.getResources().getColor(
                    isSelected ? R.color.secondary : R.color.card));

            itemView.setOnClickListener(v -> listener.onBookClick(book));
        }
    }
}
