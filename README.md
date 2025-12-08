# Readroid App

## Collaborators

- Tin Tran
- Abdullah Mian
- Talon Dunbar

## Description

**Mobile Dev Project**

Readroid is a modern Android book reading application built with **Kotlin** and **Jetpack Compose**, designed to provide a comprehensive reading experience across all screen sizes. Users can **download books in HTML format** from a URL, and the app automatically **extracts, unzips, parses, and organizes** the content for seamless offline reading.

With features like **text-to-speech narration**, **in-book search**, **adaptive navigation layouts**, and persistent storage through **Room**, Readroid delivers a feature-rich yet intuitive reading experience. Full support for **light and dark themes** and **bilingual localization** (English and French) make it both beautiful and accessible.

## Key Features

- **Book Downloads:** Download and store ZIP files of HTML books using **OkHttp**.
- **Automatic Extraction:** Extract and organize book files into unique folders.
- **HTML Parsing:** Use **Jsoup** to process chapters, previews, and metadata.
- **Offline Persistence:** Save and load data through **Room DB** with reactive `Flow` updates.
- **Text-to-Speech:** Listen to your books with built-in narration.
- **Search Functionality:** Quickly find text within your books.
- **Adaptive UI:**
  - Bottom Nav Bar -> small screens
  - Navigation Rail -> medium screens
  - Navigation Drawer -> large screens
- **Localization:** English and French language support.
- **Dark Mode Support:** Fully themed light and dark UIs.
- **Testing:** Unit and instrumentation testing for data and UI layers.


## Technologies Used

- **Language:** Kotlin
- **Framework:** Jetpack Compose
- **Database:** Room Persistence Library
- **Networking:** OkHttp
- **Parsing:** Jsoup
- **Dependency Injection:** Hilt
- **Coroutines:** Asynchronous tasks and background I/O
- **Testing:** JUnit + Compose UI Instrumentation Tests

## Database Design

Readroid uses a **Room database** to persist books, chapters, and metadata for offline reading.

### ERD Diagram

<img src="screenImages/ReadroidERD.png" alt="ERD for Readroid App" width="550"/>

---

**Why this design?**
Each entity has a *clear responsibility* and *relationship* to the others.

- A **Book** has many **Chapters** and **Metadata** entries.
- Storing chapter HTML paths instead of full text keeps the database lightweight.
- This structure allows efficient updates and queries as the library grows.
- **Book:** Stores general information such as title, author, file paths, and download status.
- **Chapter:** Linked to a book, contains chapter-specific details including preview text, HTML path, and last read position.
- **Metadata:** Stores key/value pairs like “Subject” or “Rights” for flexibility.

Each entity is implemented with its own **DAO** connected to the `BookRepository`, following the
single-source-of-truth principle. Reactive `Flow` queries ensure automatic UI updates
whenever the database changes, keeping the bookshelf synchronized in real time.

## App Screens

### Home Screen

<img src="screenImages/image-1.png" alt="Home screen light mode" width="200"/>
<img src="screenImages/image-6.png" alt="Home screen dark mode" width="200"/>

### Download Screen

<img src="screenImages/image-2.png" alt="Download screen light mode" width="200"/>
<img src="screenImages/image-7.png" alt="Download screen dark mode" width="200"/>

### Table of Contents Screen

<img src="screenImages/image-3.png" alt="Table of contents light mode" width="200"/>
<img src="screenImages/image-8.png" alt="Table of contents dark mode" width="200"/>

### Reading Screen

<img src="screenImages/image-4.png" alt="Reading light mode" width="200"/>
<img src="screenImages/image-9.png" alt="Reading dark mode" width="200"/>

### Search Screen

<img src="screenImages/image-5.png" alt="Search light mode" width="200"/>
<img src="screenImages/image-10.png" alt="Search dark mode" width="200"/>

## How to Run

**1. Clone the repository**

```
git clone https://gitlab.com/dawson-cst-cohort-2026/511/section3/Abdullah-Tin-Talon/mobile-dev-project.git
```

**2. Open the project inside Android Studio**

**3. Run `MainActivity.kt`**


## References

* **Logo Image:** [Unsplash – Green Leafed Plant](https://unsplash.com/photos/green-leafed-plant-2zDw14yCYqk)
* **Project Gutenberg:** [https://www.gutenberg.org](https://www.gutenberg.org)
* **HTML Parser:** [Jsoup Library](https://jsoup.org)
* **Zip Utility:** Based on Nitin Prakash’s public [unzipping Gist](https://gist.github.com/NitinPraksash9911/dea21ec4b8ae7df068f8f891187b6d1e).