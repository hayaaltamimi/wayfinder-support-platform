# WayFinder Support Platform

WayFinder is a moderated support platform designed for families and individuals navigating medical or developmental conditions after diagnosis. It brings together condition-specific information, approved personal experiences, local resources, and AI-guided support in one organized place.

The goal is to reduce the confusion of searching through scattered websites, social media posts, and unreliable recommendations by giving users a structured way to learn from others, find nearby support, and ask questions based on approved platform content.


The project focuses on turning real user needs into a working system flow with user accounts, condition search, experience sharing, regional resource discovery, admin moderation, and role-based access.



## Preview

### Login

![Login screen](screenshots/login.png)

### User Dashboard

![User dashboard](screenshots/user-home.png)

### Condition Search

![Condition search](screenshots/search-conditions.png)

### AI Support

![AI support screen](screenshots/ai-support.png)

### Admin Dashboard

![Admin dashboard](screenshots/admin-dashboard.png)

### Content Review

![Content review screen](screenshots/review-content.png)

## Key Features

* User registration and login
* Role-based user and administrator views
* Condition search with region filtering
* Condition details, resources, and shared experiences
* Experience submission with pending review status
* Admin dashboard for approving, rejecting, and removing submitted content
* AI-style support panel that generates rule-based responses from approved experiences and resources
* Local data persistence using serialized storage
* Optional MySQL/JDBC storage support

## Why This Project Matters

Families and individuals looking for condition-specific support often have to search across scattered websites, social media posts, and informal recommendations. WayFinder addresses this by organizing information around conditions, experiences, resources, and moderated user contributions.

The goal is not to replace professional advice. The goal is to make support information easier to find, structure, and review.

## Tech Stack

* Java
* Java Swing
* Object-oriented programming
* Local serialized storage
* Optional MySQL/JDBC storage

## Demo Accounts

```text
User:  demo / demo123
Admin: admin / admin123
```

## How to Run

From the project root folder:

### macOS/Linux

```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out wayfinder.WayFinderApp
```

### Windows PowerShell

```powershell
Remove-Item -Recurse -Force out -ErrorAction SilentlyContinue
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out wayfinder.WayFinderApp
```

## Optional MySQL Mode

By default, the app uses local file storage. To use MySQL, set these environment variables before running:

```text
WAYFINDER_DB=mysql
WAYFINDER_MYSQL_URL=jdbc:mysql://localhost:3306/wayfinder?createDatabaseIfNotExist=true
WAYFINDER_MYSQL_USER=root
WAYFINDER_MYSQL_PASSWORD=your_password
```

## Main Entry Point

```text
src/wayfinder/WayFinderApp.java
```

## Design Highlights

* Requirement-driven system flow based on user support needs
* Clear separation between user and administrator workflows
* Moderation process to prevent unapproved experiences from being published
* Region-based resource discovery
* Modular object-oriented structure for future database and AI integration
* Prototype design that can later be expanded into a web or mobile platform

## Future Improvements

* Replace local serialized storage with a full database backend
* Add secure password hashing and stronger authentication
* Connect the AI support feature to a real LLM or retrieval-based system
* Add Arabic and English bilingual support
* Improve accessibility and responsive UI design
* Deploy the platform as a web or mobile application

## Disclaimer

WayFinder is a prototype support platform. It is not a medical diagnosis tool and does not provide professional medical advice.
