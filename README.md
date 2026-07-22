# Books Explorer — Android (Java)

تطبيق Android أصلي (Java) لمشروع **Mobile App Development 2 — Final Project**، مبني حسب متطلبات د. Ibrahim O. I. Kaware بالضبط.

## كيف تفتحينه
1. افتحي Android Studio → **Open** → اختاري مجلد `BooksExplorerAndroid`.
2. خليه يعمل Gradle Sync (لازم إنترنت أول مرة عشان يحمّل الاعتماديات).
3. شغّلي على محاكي أو جهاز Android حقيقي (minSdk 24).

## API المستخدم
**Open Library API** (مجاني بالكامل، بدون API key، بدون rate-limit مزعج مثل Google Books):
```
https://openlibrary.org/search.json?q=bestsellers&limit=20&fields=...
```

> إذا الدكتور يشترط استخدام API من القائمة (Google Books / YouTube / News / Movie DB) بالحرف، هاي تعتبر **Custom API** وتحتاج موافقته المذكورة في نص المشروع ("Custom API (Requires instructor approval)"). لو ما وافق، بقدر أبدلها بسهولة بـ Google Books API — خبريني بس.

## ربط كل متطلب بمكان تنفيذه في الكود

| المتطلب | مكان التنفيذ |
|---|---|
| API Integration | `network/FetchBooksTask.java` |
| AsyncTask | `network/FetchBooksTask.java` (يمتد من `AsyncTask`) |
| TabLayout + ViewPager | `activity_main.xml` + `MainActivity.java` + `ui/ViewPagerAdapter.java` |
| RecyclerView (Tab 1) | `ui/BooksListFragment.java` + `ui/BooksAdapter.java` |
| Tab 2 تفاصيل + اختيار أول عنصر تلقائياً | `ui/BookDetailsFragment.java` + `viewmodel/SharedBooksViewModel.java` |
| Fragments | `BooksListFragment` و `BookDetailsFragment` |
| تمرير بيانات بين Fragments | `viewmodel/SharedBooksViewModel.java` (ViewModel مشترك — الطريقة الموصى بها رسمياً من Google) |
| Menu (Options Menu) | `res/menu/menu_main.xml` + `onCreateOptionsMenu`/`onOptionsItemSelected` في `BooksListFragment` |
| Notifications (نجاح/خطأ) | `util/NotificationHelper.java` |
| Loading Indicator | `ProgressBar` في `fragment_books_list.xml` |
| Pull-to-Refresh (إضافي) | `SwipeRefreshLayout` في `fragment_books_list.xml` |
| Search (إضافي) | `EditText` + `Button` في `fragment_books_list.xml` |
| Custom UI Element | `CardView` في `item_book.xml` + نظام ألوان مخصص |
| Error State + Retry | `txt_empty_state` + `btn_retry` في `fragment_books_list.xml` |

## ملاحظات مهمة قبل التسليم
1. **AsyncTask deprecated رسمياً** من Android API 30 فما فوق، بس المشروع يطلبها بالنص صراحة، فهي مستخدمة كما هي مطلوبة. إذا حبيتي أذكر بديل حديث (WorkManager / ExecutorService) بالتقرير كـ "ملاحظة تطوير مستقبلي" بيقوّي علامة الكود.
2. جربي التطبيق على جهاز/محاكي حقيقي قبل التسجيل — فيه ملاحظة بالمشروع "Debug your app before submission".
3. لتسجيل الفيديو (8-10 دقائق): اشرحي التابين، الـ Menu، الإشعارات، الـ Pull-to-refresh، والبحث — هاي بالضبط بنود التصحيح (Grading Criteria).
4. لو بدك أضيفلك Context Menu أو Popup Menu بدل Options Menu، أو أبدل الـ API، قوليلي.
