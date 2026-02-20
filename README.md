# 📚 BookStore REST API (CRUD)

## 📌 Overview

This project is a small RESTful CRUD application built with **Java Servlets**, **JDBC**, and **PostgreSQL**.

It provides REST endpoints for managing:

* Authors
* Books

The project demonstrates understanding of:

* Servlets lifecycle
* JDBC database interaction
* Layered architecture
* DTO pattern
* Validation logic
* JSON serialization with Jackson
* Foreign key relationships in PostgreSQL

This project was built as a practice step before moving to Spring Framework.


### Layers Explanation

* **entity** – Database models (Author, Book)
* **dto** – Data Transfer Objects used for API communication
* **dao** – Direct database access logic using JDBC
* **service** – Business logic layer
* **mapper** – Converts Entity ↔ DTO
* **validator** – Input validation logic
* **servlet** – REST controllers (handle HTTP requests)
* **exception** – Custom exceptions (e.g., ValidationException)
* **util** – Utility classes (ConnectionManager, PropertiesUtil)

This separation makes the project scalable and maintainable.

---

## 🛠 Technologies Used

* Java
* Java Servlets
* JDBC
* PostgreSQL
* Apache Tomcat 8.5.89
* Jackson (JSON processing)
* Postman (API testing)


## 🗄 Database Structure

### Authors Table

* id (PK)
* first_name
* last_name
* phone
* email

### Books Table

* id (PK)
* title
* publication_year
* genre
* author_id (FK → authors.id)

This project includes a foreign key relationship between Book and Author.


## 🚀 Features

### 👤 Author

* Get all authors
* Get author by ID
* Create new author

### 📖 Book

* Get all books
* Get book by ID
* Get book by title
* Create new book
* Update book
* Delete book