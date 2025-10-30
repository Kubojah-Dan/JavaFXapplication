# Photo & Video Sharing Platform (Instagram Clone)

This is a desktop application, built with Java, that mimics the core functionality of a photo and video sharing platform like Instagram. Users can create an account, log in, upload media, scroll through a main feed, and engage with posts by liking and commenting.


---

## ✨ Core Features

* **User Authentication:** Secure user registration and login with **jBCrypt** password hashing.
* **Media Upload:** Users can upload image and video files (stored as BLOBs in the database) with a caption.
* **Main Feed:** A dynamic, scrolling main feed that displays all posts from all users, sorted chronologically.
* **Story System:** A simple story feature where users can post temporary media (expires after 24 hours).
* **Engagement:**
    * **Likes:** Like and unlike posts, with a real-time like count.
    * **Comments:** Post comments on media, with all comments displayed under each post.

---

## 🛠️ Tech Stack

* **Language:** Java 17+
* **Framework:** JavaFX (for the desktop UI)
* **Database:** MySQL
* **Database Connector:** JDBC (using `mysql-connector-j`)
* **Build Tool:** Apache Maven
* **Libraries:**
    * `org.openjfx:javafx-controls`, `javafx-fxml`
    * `com.mysql:mysql-connector-j`
    * `org.mindrot:jbcrypt` (for password hashing)

---

## 🚀 How to Run This Project

### Prerequisites

* [Java JDK 17](https://www.oracle.com/java/technologies/downloads/) or newer
* [Apache Maven](https://maven.apache.org/download.cgi)
* [MySQL Server](https://dev.mysql.com/downloads/mysql/) (running on `localhost:3306`)
* An IDE like [IntelliJ IDEA](https://www.jetbrains.com/idea/download/)

