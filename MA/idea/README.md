e-book reader app that will allow users to easily manage and read their digital books on the go. 
It will provide a seamless experience for adding new books, organizing their library, and enjoying their favorite stories even when offline.
The app focuses on user-friendliness and reliable access to their reading material.

The core entity in my application is the Book. Here are its details:

    Book ID (Text): A unique identifier for each book, automatically generated when a book is added.

    Title (Text): The name of the e-book (e.g., "The Adventures of Sherlock Holmes").

    Author (Text): The name of the author(s) of the book.

    File Path (Text): The location on the device where the e-book file (e.g., PDF, EPUB) is stored.

    Cover Image URL (Text/Optional): A link to the book's cover image for display in the library.

    Current Page (Number): The last page the user was reading in the book, allowing them to resume easily.

    Genre (Text/Optional): A category for the book (e.g., "Mystery", "Fantasy").


3. CRUD Operations

Here's how users will interact with their Book entities:

    Create (Add a New Book):

        The user will tap an "Add Book" button.

        They will be prompted to select a book file from their device storage.

        Once selected, the app will extract basic details (title, author if available) and allow the user to manually enter or edit information like the cover image URL and genre.

        The book will then be saved to their library.

    Read (View Books and Content):

        View Library: Users will see a list or grid of their added books with their titles, authors, and cover images.

        Open Book: Tapping on a book in the library will open the e-book reader interface, displaying the book's content from the last read page.

    Update (Edit Book Details):

        Users can long-press or tap an "Edit" option on a book in their library.

        This will open a form pre-filled with the book's current details (title, author, genre, etc.).

        Users can modify these details and save the changes.

        The "Current Page" will be automatically updated by the reading interface.

    Delete (Remove a Book):

        Users can long-press or tap a "Delete" option on a book in their library.

        A confirmation prompt will appear to prevent accidental deletion.

        Confirming will remove the book's entry from the library and potentially delete the associated file from the device (user choice).

4.Persistent Details
MY app will use both a local database (on the device) and a server-side database to ensure data availability and synchronization.

When the user is offline CRUD operations will be the following:
C and R caching U and D `blocked` until internet access!
