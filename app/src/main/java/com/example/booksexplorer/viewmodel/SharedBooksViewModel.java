package com.example.booksexplorer.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.booksexplorer.model.Book;

import java.util.List;


public class SharedBooksViewModel extends ViewModel {

    private final MutableLiveData<Book> selectedBook = new MutableLiveData<>();
    private final MutableLiveData<List<Book>> books = new MutableLiveData<>();
    private boolean hasAutoSelected = false;

    public LiveData<Book> getSelectedBook() {
        return selectedBook;
    }

    public void setSelectedBook(Book book) {
        selectedBook.setValue(book);
    }

    public LiveData<List<Book>> getBooks() {
        return books;
    }

    public void setBooks(List<Book> newBooks) {
        books.setValue(newBooks);

        if (!hasAutoSelected && newBooks != null && !newBooks.isEmpty()) {
            hasAutoSelected = true;
            selectedBook.setValue(newBooks.get(0));
        }
    }
}
