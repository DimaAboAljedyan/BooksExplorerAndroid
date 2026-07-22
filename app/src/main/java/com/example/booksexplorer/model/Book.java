package com.example.booksexplorer.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


public class Book implements Serializable {

    private String key;
    private String title;
    private List<String> authorNames = new ArrayList<>();
    private Integer firstPublishYear;
    private Integer coverId;
    private List<String> subjects = new ArrayList<>();
    private List<String> publishers = new ArrayList<>();
    private Integer numberOfPagesMedian;
    private Double ratingsAverage;
    private Integer ratingsCount;
    private List<String> languages = new ArrayList<>();

    public Book() {
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTitle() {
        return title != null ? title : "بدون عنوان";
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getAuthorNames() {
        return authorNames;
    }

    public void setAuthorNames(List<String> authorNames) {
        this.authorNames = authorNames;
    }

    public String getAuthorsText() {
        if (authorNames == null || authorNames.isEmpty()) return "مؤلف غير معروف";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, authorNames.size()); i++) {
            if (i > 0) sb.append(", ");
            sb.append(authorNames.get(i));
        }
        return sb.toString();
    }

    public Integer getFirstPublishYear() {
        return firstPublishYear;
    }

    public void setFirstPublishYear(Integer firstPublishYear) {
        this.firstPublishYear = firstPublishYear;
    }

    public Integer getCoverId() {
        return coverId;
    }

    public void setCoverId(Integer coverId) {
        this.coverId = coverId;
    }

    /** رابط صورة الغلاف. size: S / M / L */
    public String getCoverUrl(String size) {
        if (coverId == null) return null;
        return "https://covers.openlibrary.org/b/id/" + coverId + "-" + size + ".jpg";
    }

    public List<String> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<String> subjects) {
        this.subjects = subjects;
    }

    public List<String> getPublishers() {
        return publishers;
    }

    public void setPublishers(List<String> publishers) {
        this.publishers = publishers;
    }

    public Integer getNumberOfPagesMedian() {
        return numberOfPagesMedian;
    }

    public void setNumberOfPagesMedian(Integer numberOfPagesMedian) {
        this.numberOfPagesMedian = numberOfPagesMedian;
    }

    public Double getRatingsAverage() {
        return ratingsAverage;
    }

    public void setRatingsAverage(Double ratingsAverage) {
        this.ratingsAverage = ratingsAverage;
    }

    public Integer getRatingsCount() {
        return ratingsCount;
    }

    public void setRatingsCount(Integer ratingsCount) {
        this.ratingsCount = ratingsCount;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }

    public String getOpenLibraryUrl() {
        return "https://openlibrary.org" + key;
    }
}
