# Shelf

## Browse folders and scan options

In **Books**, tap the folder icon (**Browse folders**) or select **Menu → Browse
folders**. Open a source, then its book-containing subfolders. Breadcrumbs and
the back arrow move up the tree. Books directly inside the current folder appear
below its subfolders. Search inside a folder also searches its descendants;
**All Books** remains the flat view of every included book.

Open **Scan options** to change **Include subfolders** for each source. The same
switch above **Add a folder** controls new sources (on by default). Turn it off
to scan only EPUBs directly in that source. Previously indexed descendant books
are hidden, with their progress and saved data retained for when it is enabled
again. Disable a whole source with its separate enable switch.

Older libraries get their folder paths indexed on first opening Browse folders;
**Refresh folder list** retries indexing. Same-named subfolders in different
branches remain separate. Disconnected/unreadable sources retain cached books
instead of treating a failed listing as deletion. Storage access still uses
Android's folder picker and requires no broad storage permission.

## Chinese reading integration

The bottom bar switches between **Books**, **Internet**, and **Dictionary**.
Chinese EPUB chapters and Internet pages translate to Vietnamese by default,
using the bundled Smooth Xianxia / QuickTranslator dictionary from TangThu Studio.
Translation runs on the device and does not need a translation server.

The Internet tab opens Sáng Tác Việt. Its Android adaptation of the supplied
extension translates visible text nodes and newly inserted page content. Use
**Reader** for a clean article view and Vietnamese read-aloud. Browser history
is saved when switching tabs.

The Internet toolbar includes **Tabs**, **Extensions**, and a favorite star.
The menu opens searchable **History** and **Favorites**, and **Navigation bar**
settings. Open/close/switch browser tabs, or long-press a link to open a new tab.
Up to 20 tab URLs, titles and reading positions are kept locally across restarts;
history keeps the latest 1,000 visits. Recent tabs keep their live pages, while
older tabs may reload with their saved navigation stack and scroll position.
Clear history or remove individual entries without removing favorites.

**Extensions → Smooth Xianxia / QT** turns web translation on/off and restores
the original page text when off. This setting is independent of Reader mode.
The bottom bar's gear opens size (65–140%) and show/hide settings. When hidden,
use the small bottom arrow to bring it back. These preferences are remembered.

Tap a word to highlight it and open the compact translation popup: **Dịch global**,
**Dịch riêng**, **Cụm gốc** (review only), and **Hoa đầu** (capitalize the first
letter of the final translation). Expand left/right to include adjacent words.
A tick immediately saves and applies the edit to the Dictionary tab; X discards
unsaved edits. This also works with text supplied in Vietnamese.

Rules use literal `$[word(s)]=translation` lines. Within each stage, rules run once
in line order, and later rules see earlier results. Chinese source rules run
first, Smooth translates the remaining/new Chinese, then Vietnamese rules run
on the result. Any Chinese introduced by those rules is translated before the
next rule. Capitalization runs last. Story definitions override the same global
source. Legacy `Chinese=Vietnamese` lines are read and displayed in the new format.

The **Name** panel and **Dictionary** tab now have only **Global**, **Riêng truyện**,
**Lưu lại**, and **Chạy**. Story rules override global rules. Rules and appearance
are stored atomically in the private local `translation-names.json` file, and are
included in manual reading-data backups. STV chapter links and its .app/.com
mirrors share the same story key.

The appearance panel is hidden while reading. In a book, open it with the gear
on the bottom bar and close it with X. For web articles, use the typography button. It controls background, text colour, shadow, font,
text size, line spacing, alignment and original/translated display. **Nghe sách**
opens the sentence list with play/pause/stop, sentence jump, speed and installed
voice selection. The active sentence is highlighted and brought into view.
Speech uses Android's TTS engine and requires an installed Vietnamese/Chinese
voice; the translation dictionary itself stays offline.

Turn off **Translate Chinese by default** to view original text; the same switch
is available in the reader's settings. Existing continuous chapter scrolling,
font/page controls, saved positions, bookmarks and notes remain available.
Book search uses the displayed translation. Unknown characters remain visible.

This is deterministic QT phrase translation, not an AI rewriting model. Data
provenance is recorded in `app/src/main/assets/dictionaries/PROVENANCE.md`.

<p align="center"><strong>A private, local-first EPUB reader for Android.</strong></p>

<p align="center">
  <a href="https://github.com/Vengeful-Pancake/ShelfAndroid/releases/latest"><strong>Download latest Shelf</strong></a>
  &nbsp;|&nbsp;
  Android 8.0 or newer
  &nbsp;|&nbsp;
  No account required
</p>

<p align="center">
  <img src="docs/images/02-library.png" width="31%" alt="Shelf library with three books">
  <img src="docs/images/06-reader.png" width="31%" alt="A book open in the Shelf reader">
  <img src="docs/images/07-reading-settings.png" width="31%" alt="Shelf reading and font settings">
</p>

Shelf reads the `.epub` books already on your phone, tablet, SD card, USB drive,
or any storage location exposed by Android's file picker. Your books, reading
position, bookmarks, highlights, and notes stay on your device unless you
choose to export them.

> The sample book covers and text in these screenshots are demonstrations for
> this guide. Shelf does not include copyrighted books or download books by
> itself.

## Download and install

1. Download the APK from the [latest release](https://github.com/Vengeful-Pancake/ShelfAndroid/releases/latest).
2. Open the downloaded APK on your Android device.
3. If Android asks, allow your browser or file manager to **Install unknown
   apps**, then return to the installer.
4. Tap **Install**, then open Shelf.

Installing a later Shelf release over 0.1 keeps your library and reading data.
Do not uninstall the app first unless you have made a backup; Android normally
removes an app's private data when it is uninstalled.

## Start your library

<p align="center">
  <img src="docs/images/01-library-empty.png" width="42%" alt="Shelf's empty-library screen with the Choose a folder button">
  <img src="docs/images/03-folders.png" width="42%" alt="Shelf's folder management screen">
</p>

1. Tap **Choose a folder** on the empty-library screen. You can also open
   **More (three dots) -> Folders -> Add a folder** later.
2. In Android's folder picker, open a folder containing `.epub` files and tap
   **Use this folder**.
3. Confirm the access request. Shelf scans that folder and its subfolders, then
   shows the books it finds.

Shelf remembers the folder permission after a restart. Add as many folders as
you need. Internal storage, SD cards, USB storage, and storage-provider apps are
supported. For an SMB/NAS/network folder, first expose the share through an
Android file-manager or document-provider app; Android cannot select a raw UNC
path directly.

### Folder screen controls

| Control | What it does |
|---|---|
| **Add a folder** | Opens Android's folder picker and adds another source. |
| Circular **rescan** arrow | Rechecks every enabled folder immediately. |
| Pink switch | Enables or disables that source in Shelf. The EPUB files themselves are not changed. |
| Trash can beside a folder | Makes Shelf forget that source and its indexed books; the actual EPUB files stay in the folder. |

Shelf normally performs a quick incremental scan, so unchanged books do not
need to be parsed again. **Rescan folders** is useful after copying, renaming,
editing, or deleting EPUB files outside Shelf.

## Library screen

<p align="center"><img src="docs/images/02-library.png" width="390" alt="Shelf library screen showing filters, covers, favourites, search, and menu controls"></p>

### Top bar and filters

| Control | What it does |
|---|---|
| Three-line **library** button | Opens tags, folders, detected series, duplicate books, and your custom libraries. |
| **Search** | Finds books by title, author, filename, folder, series, or tag. |
| Three-dot **More** button | Opens sorting, display, backup, settings, browser, catalogue, folder, and rescan tools. |
| **All** | Shows every book in the selected library/category. |
| **Reading** | Shows books you have started but not finished. |
| **Not started** | Shows books without a saved reading position. |
| **Finished** | Shows books at 98% progress or later. |

The number on each filter is the number of matching books. A progress line on a
book card shows how far you have read.

### Book cards

| Action | Result |
|---|---|
| Tap or long-press a cover/card | Opens the book overview. |
| Tap the star | Pins or unpins the book as a favourite. |
| Tap **Continue reading** at the top of All Books | Returns to your most recently read unfinished book. |
| Pull down on the library | Starts a normal rescan. |

A **Won't open** label means the EPUB is damaged, unsupported, or protected by
DRM. Shelf reads normal DRM-free EPUB 2 and EPUB 3 files; it cannot remove DRM.

### Library navigation

<p align="center"><img src="docs/images/05-navigation-drawer.png" width="390" alt="Shelf library navigation drawer"></p>

| Section | Purpose |
|---|---|
| **All Books** | Your complete indexed collection. |
| **Duplicates** | Appears when Shelf finds books with matching title/author information. |
| **Series** | Automatically groups books that contain series metadata. |
| **Tags** | Lists tags from EPUBs and the TangThu Studio catalog. Tap a tag to see its books. |
| **Folders** | Lets you view only the books from one source folder. |
| **Custom Libraries** | Named collections you create yourself. Tap the **+** to create one. |

Custom libraries do not move or duplicate EPUB files. They are simply your own
groups, such as “To Read”, “Research”, or “Favourites for the trip”.

### Book details and actions

<p align="center"><img src="docs/images/14-book-details.png" width="390" alt="Shelf book details panel with read, pin, collection, and delete actions"></p>

Tap a book to see its cover, full description, tags, metadata, and reading progress.
Tap a tag to browse matching books, or open the three-dot book menu for library actions.

| Action | What it does |
|---|---|
| Tap the cover | Enlarges the cover. |
| **Start reading** | Opens the first chapter. |
| **Continue reading** | Returns to the saved reading position. |
| **Start from beginning** | Restarts a book you've already opened. |
| **Contents** | Opens the chapter list and lets you jump to a chapter. |
| **Pin book / Unpin book** | Adds or removes the favourite star. |
| **Add to library** | Adds or removes the book from one or more custom libraries. |
| **Forget my place** | Clears the saved reading position and returns the book to Not started. |
| **Delete from device** | Permanently deletes the source EPUB after confirmation, then removes its progress, bookmarks, highlights, statistics, and collection membership. |

Some storage providers initially grant read-only access. If deletion needs
write access, Shelf asks you to select the same source folder again. It never
deletes a different folder or removes the library data if the EPUB could not be
deleted.

## The More menu

<p align="center"><img src="docs/images/04-library-menu.png" width="390" alt="Shelf's More menu"></p>

| Menu item | What it does |
|---|---|
| **Sort** | Choose Recently read, Title A–Z, Author A–Z, Newest file, Favourites first, or Tags A–Z. |
| **View** | Choose Fit to screen, Large, Medium, Small, or Tiny covers, List, or Detailed List. |
| **Reading statistics** | Shows your streak, reading time, started books, and finished books. |
| **Back up reading data** | Saves a portable JSON file containing your Shelf reading data and preferences. |
| **Restore reading data** | Replaces current reading data and preferences from a Shelf backup after confirmation. |
| **Library Settings** | Opens reader typography plus library appearance and word-replacement settings. |
| **Web browser** | Opens Shelf's optional browser and article reader. |
| **OPDS catalog** | Browses an OPDS 1 catalogue and saves selected EPUBs through Android's file picker. |
| **Folders** | Adds, enables, disables, removes, or rescans source folders. |
| **Rescan folders** | Looks for changed, added, or removed EPUBs now. |

For TangThu Studio tags, place `book-pairs.json` at the root of the selected
folder, keep the EPUBs at the paths recorded in the catalog, and rescan.

Tap **Filter tags** to include or exclude several tags at once. **All included**
requires every included tag, while **Any included** accepts one or more. A book
with any excluded tag is hidden. Tag filters also work with book search and the
reading-status filters. Use **Clear all** and **Apply filters** to reset them.

Choose **Save shelf** in the tag filter or **More → Create smart shelf** to save
tag rules, reading status, and sort order. Open it from **Smart shelves** in the
library menu. The editor previews how many books match.

Use **More → Import EPUB**, or open an EPUB with Shelf from Android Files, to
read one file. These books appear in **Imported EPUBs** and use a private copy.

When replacing a TangThu export, copy the updated `book-pairs.json` with the EPUB
and rescan. Shelf can match a previously indexed edition by catalog ID and
language role, then reconnect saved positions using chapter headings or paths.
Keep a single current copy of an edition for unambiguous matching.

## Reading a book

<p align="center">
  <img src="docs/images/06-reader.png" width="39%" alt="Dark reading page with matching toolbars">
  <img src="docs/images/06-reader-sepia.png" width="39%" alt="Sepia reading page with the reader menu open">
</p>

The toolbars, menus and reading panels use your page background. Change it
from the gear or **⋮ → Reader preferences**. Controls adjust their contrast
automatically and your chosen book text colour stays separate.

**Scroll up to bring both bars back.** Scrolling down hides them. You can also
tap the middle of the page to toggle them.

The top bar shows the book title, current section, section number and time.
Tap the title to search the book. The back arrow saves your place and returns
to the library. The three-dot menu opens contents, bookmark and highlight
actions, and **Reader preferences**.

### Bottom bar

The slider shows progress through the current section. Drag it to move within
the section and release to save your position.

| Control | What it does |
|---|---|
| Left and right arrows | Go to the previous or next section. |
| Speech bubble | Opens **Highlights and notes** for this book. |
| Headphones | Starts or pauses **Read aloud** and opens the sentence list. |
| Gear | Opens the appearance and translation controls. |

### Reading gestures

| Gesture | Result |
|---|---|
| Tap the middle | Show or hide both reader bars. |
| Tap the left/right edge | Move one screenful backward/forward when edge turning is enabled. |
| Scroll vertically | Read normally; with Continuous scrolling enabled, the next section is appended below. |
| Swipe sideways | Offers to move to the previous/next section and asks for confirmation to avoid accidents. |
| Tap an internal book link | Jumps to its target section or heading. |
| Tap a web link | Opens it outside the protected book reader. |

Shelf saves progress while you read and again when the app pauses or you leave
the reader. Covers, title pages, contents, copyright pages, and other front
matter are kept out of the reading-progress calculation when the EPUB identifies
them clearly.

## Font, colours, layout, and library appearance

Tap the gear to adjust colours, text size, line spacing, typeface and alignment
while reading. Scroll inside the panel to see more controls on smaller screens.

<p align="center"><img src="docs/images/06-reader-appearance.png" width="390" alt="Quick appearance controls above the reader toolbar"></p>

Open **⋮ → Reader preferences** for margins, gestures, continuous scrolling,
full screen and library settings.

<p align="center"><img src="docs/images/07-reading-settings.png" width="390" alt="Reading settings showing page colour, text colour, typeface, text size, line spacing, margin, and paragraph controls"></p>

All changes are saved automatically and applied immediately.

| Setting | What it changes |
|---|---|
| **Page** | Chooses the reading-page colour, including light, warm, green, brown, dark, and near-black choices. Shelf keeps the text readable when switching between light and dark pages. |
| **Text** | Chooses the reading-text colour. |
| **Typeface** | Selects Serif, Sans, Condensed, Mono, or the Android System font. |
| **Text size** | Changes body text from 12 to 40 px. |
| **Line spacing** | Changes line height from compact to widely spaced. |
| **Side margin** | Changes the left and right page gutter. |
| **Left** | Uses normal left-aligned paragraphs. |
| **Justify** | Aligns paragraph text to both page edges. |
| **Indent** | Toggles first-line paragraph indentation. |
| **Tap the edges to turn pages** | Enables/disables left- and right-edge page taps. Middle taps still control the bars. |
| **Continuous scrolling** | Appends the next section underneath the current one as you reach the end. |
| **Keep the screen on** | Stops the display sleeping while a book is open. |
| **Full screen** | Hides Android's status/navigation bars after Shelf's reader bars hide. |
| **Tablet Mode** | Uses two text columns on wide screens. |
| **Show filename as title** | Displays the `.epub` filename instead of the title stored inside the EPUB. |

<p align="center">
  <img src="docs/images/08-library-settings.png" width="42%" alt="Shelf library appearance settings">
  <img src="docs/images/09-word-replacements.png" width="42%" alt="Shelf word replacement settings">
</p>

| Library/advanced setting | What it changes |
|---|---|
| **Hide all thumbnails** | Uses text-only book cards and hides cover art in the library and details. |
| **View Mode** | Selects adaptive Fit, Large/Medium/Small/Tiny covers, List, or Detailed view. |
| **Title max lines** | Controls how many lines a book title can occupy on a card. |
| **Title font size** | Changes title size in the library. |
| **Word Replacements** | Rewrites visible book/library text with `old=new` rules. Enter quick rules directly or link a `.txt` file with one rule per line. EPUB markup and image links are left alone. |

You can also open the same panel from **More -> Library Settings** without
opening a book.

## Contents, search, bookmarks, highlights, and notes

<p align="center">
  <img src="docs/images/10-contents.png" width="23%" alt="Table of contents panel">
  <img src="docs/images/11-search.png" width="23%" alt="Search this book panel">
  <img src="docs/images/12-bookmarks.png" width="23%" alt="Saved bookmarks panel">
  <img src="docs/images/13-highlights-notes.png" width="23%" alt="Highlights and notes panel">
</p>

- **Contents:** uses the EPUB's navigation list and marks your current section
  in pink. Tap an entry to jump there.
- **Search:** enter at least two characters. Shelf searches the text of every
  reading section and shows the section title plus a matching excerpt.
- **Bookmarks:** choose **⋮ → Save my place here** to save your position. Open
  **⋮ → Bookmarks** to revisit or remove saved positions.
- **Highlights:** select text in the page, then choose **⋮ → Highlight selected text**.
  Shelf lets you save the quote by itself or attach an optional note.
- **Highlights & notes:** tap an item to return to it, remove it with the close
  button, or choose **Export Markdown** to save all notes for that book as a
  `.md` file.

## Read aloud

<p align="center"><img src="docs/images/18-read-aloud.png" width="390" alt="Shelf read-aloud controls with voice, speed, and progress"></p>

Tap the headphones on the bottom bar. Shelf highlights the active sentence
and scrolls it into view. Tap a sentence or enter its number to jump to it.
The player includes play, pause, stop, speed and voice controls. Use the minus
button to collapse it or **×** to stop playback and close it.

Install a Vietnamese or Chinese voice in Android's text-to-speech settings
for the language you want to hear.

## Reading statistics

<p align="center"><img src="docs/images/15-reading-statistics.png" width="390" alt="Shelf reading statistics panel"></p>

Shelf shows:

- your current reading-day streak;
- active reading time from the last seven days;
- number of started and finished books; and
- total tracked reading time.

Only active reader sessions of at least five seconds are counted. Statistics
stay on the device and are included in a Shelf backup.

## Backup and restore

Choose **More -> Back up reading data** and select where to save the JSON backup.
It contains:

- reader and library settings;
- progress and last-read positions;
- bookmarks, highlights, and notes;
- favourites and custom-library membership; and
- reading sessions/statistics.

The backup does **not** contain EPUB files or folder permissions. Keep the books
themselves backed up separately.

Choose **More -> Restore reading data** to restore a backup. Shelf first asks
for confirmation because current reading data and preferences will be replaced.
It matches backup entries to books already present in your current folders; it
does not copy or overwrite the source EPUBs.

## OPDS catalogue

<p align="center"><img src="docs/images/16-opds-catalog.png" width="390" alt="Shelf OPDS catalogue screen"></p>

1. Open **More -> OPDS catalog**.
2. Enter an OPDS 1 catalogue address and tap **Load**.
3. Tap a listed book, then choose where Android should save the EPUB.
4. Save it inside one of Shelf's watched folders and rescan the library.

Shelf contacts the catalogue only after you tap **Load**. Prefer HTTPS catalogue
addresses. Catalogue availability, authentication, and book rights are managed
by the catalogue provider, not Shelf.

## Web browser and article reader

<p align="center"><img src="docs/images/17-web-browser.png" width="390" alt="Shelf web browser toolbar"></p>

Open **More -> Web browser** to use the optional browser:

- type a web address or search phrase in the address field;
- use Back, Forward, Reload, and Home in the second toolbar; and
- tap **Reader** when available to extract the main article into a clean reading
  view.

The article reader can speak the extracted article, change speed from 0.75x to
2.0x, and seek through the speech. It is separate from the protected EPUB
reader. The browser can access the internet; opening a local EPUB does not upload
the book.

## Updates and security

Version 0.3.5 shows the installed version on Books. Tap it, or open **Phiên bản
và cập nhật** from the library/browser menu, to see the build number, release/debug
channel, last successful check, latest known release and errors. The library menu
also has **Kiểm tra cập nhật**, with progress and an explicit result.

Checks run at every cold start and return to the foreground, then every 15 minutes
while active. Failures retry after one minute or GitHub's longer server backoff.
The updater reads the public `releases/latest/download/update.json` asset first,
avoiding the shared anonymous REST API quota. Older releases without a manifest
can use the API fallback. Failed checks are recorded rather than treated as
"up to date", and an older build's check timestamp does not suppress a new build.
Metadata redirects stay on GitHub's HTTPS download hosts. Debug apps do not
offer production updates.

Starting in **0.3.6**, Shelf only discovers and announces updates. After you tap
**Tải qua trình duyệt**, the system browser opens the version's GitHub release
page containing the APK, source and SHA-256. Download the APK there and confirm
installation in Android. Shelf has no install-packages permission, APK downloader
or update FileProvider. Android enforces matching package/signing identity and
version ordering. The publisher still verifies the release certificate, build
identity and non-debuggable flag before publishing. Keep Play Protect enabled.
If an older updater cannot find this release, install 0.3.6 over it without
uninstalling. Offline errors remain visible in version/update details.

EPUB content is restricted to reading markup and archive-local images. Book
scripts, forms, frames, event handlers and publisher UI attributes are removed;
book anchors are namespaced. Generated reader pages also use a per-document
script nonce and a restrictive Content Security Policy. Inline SVG cover images
are converted to ordinary images; other inline vector markup is omitted while
its text is preserved. These changes reduce attack surface; they do not establish
the cause of the reported 0.3.5 Play Protect block or guarantee Google clearance.

The signing key remains on the maintainer's machine and is never published.
See `docs/RELEASING.md` for the reviewed-source and signed-release workflow.

Internet connections require HTTPS; HTTP addresses entered in the browser are
upgraded to HTTPS. Sites cannot launch arbitrary app intents. Only tapped
telephone and email links can open their corresponding external apps.
The translation bridge accepts only bounded text requests from the main HTTPS
frame, with one request processed at a time. Book sections have a 32 MiB
per-entry safety limit and malformed or oversized ZIP data is rejected.

## Privacy and storage behaviour

- **No account:** Shelf has no sign-in and no Shelf cloud service.
- **Local library:** EPUB files remain in the folders you selected.
- **Private reading data:** progress, bookmarks, notes, settings, cover cache,
  and statistics are stored in the app's private data unless you export them.
- **Protected EPUB reader:** publisher scripts, remote frames, event handlers,
  and publisher CSS are removed. Book resources are loaded only from the open
  EPUB. External web links open only after you tap them.
- **Optional network features:** OPDS catalogues and the
  web browser use the network. Ordinary local reading does not require it.
- **Deletion is explicit:** only **Delete from device** removes a source EPUB,
  and Shelf shows a confirmation first.

## Supported books and common questions

### What can Shelf open?

Shelf supports DRM-free `.epub` files, including EPUB 2/EPUB 3 navigation,
covers, metadata, internal images, and large ZIP64 archives. PDF, MOBI, AZW,
Kindle DRM, Adobe DRM, and audiobook formats are not supported in 0.1.

### Why is a book missing?

Make sure the filename ends in `.epub`, its folder is enabled, and Android still
grants Shelf access. Then use **More -> Rescan folders**. A damaged or protected
book may appear with **Won't open** instead.

### Why can Shelf not see my network share?

Android's picker can show only locations exposed by installed storage-provider
apps. Connect the share in a compatible file manager first, then choose it from
Shelf's folder picker.

### Does removing a folder delete my books?

No. Removing a source from the Folders screen only makes Shelf forget that
source. **Delete from device** in a book's detail panel is the action that
permanently deletes an EPUB.

### Where should I report a problem?

Open a [GitHub issue](https://github.com/Vengeful-Pancake/ShelfAndroid/issues)
and include your Android version, Shelf version, what you tapped, and what you
expected. Do not attach a copyrighted book; describe its source and whether it
uses DRM instead.

---

Shelf 0.1 is the first public release. See all downloads and release notes on
the [Releases page](https://github.com/Vengeful-Pancake/ShelfAndroid/releases).
