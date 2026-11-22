Scene It Architecture Overview
=======

Scene It uses a 3-tier software architecture:
    - Presentation
    - Business (Logic)
    - Persistence

  Additionally, we have the Application layer as a middle layer

- Presentation: 
  - AccountActivity.java
    - The account details screen, showing things like lists and other user information. Requires that the user is logged in
  - CreateAccountActivity.java
    - Visual activity that lets the user create a new account
  - CreateReviewActivity.java
    - Visual activity that lets the user creates a new reviews. Will prompt the user to log in if they are not already when attempting to access this activity
  - ExpandableGridView.java
    - A different way for our movies to be presented, allowing an expandable grid as we show more results
  - ListIcons.java
    - List icons for the buttons used in MovieDetailsLists and AccountActivity
  - ListMoviesActivity.java
    - Holds a single lists' movies
  - MovieDetailsActivity.java
    - Display more details about a movie once clicked on, including cast, director, genre(s) and more
  - MovieDetailsLists.java
    - The buttons found on Movie Details to add a movie to a given list
  - MovieDetailsReviews.java
    - Displays the reviews of a movie when the user accesses the extra details from MovieDetailsActivity
  - MovieGridActivty.java
    - Visually displays the movies in our system, specifically the poster and title of the movie
  - MovieRowAdapter.java
    - Turns each movie preview into one poster card in a home screen row for our new and improved way to show movies to the user
  - MovieSearchActivity.java
    - The search bar, which allows users to manually search for a particular movie
  - ReviewActionHandler.java
    - Handles all actions involving reviews, such as create, edit and delete, so that the user can attempt these actions
  - ReviewAdapter.java
    - Converts each individual review into a view of all reviews under the MovieDetailsReviews.java activity
  - SignInActivity.java
    - Visual activity that lets a user sign-in to their account
  - TextRowAdapter.java
    - One line of text per row, used for list names on the account page and movie titles in a list.

- Application Layer
  - Services.java
    - Creates the services and selects between real and stub DBs

- Business Layer
  - domain (subfolder)
    - entities (subfolder)
      - [All of our DTOs; Listed later]
    - validators (subfolder)
      - AccountValidators.java
        - Handles all validation in fetching and account creation
        - Includes handling empty/invalid input, too few characters and our decided illegal characters as input
      - ReviewValidators.java
        - Handles all validation in fetching and review creation
        - Includes handling empty/invalid descriptions, invalid ratings, etc.
      - ListNameValidators.java
        - Ensures that when creating a new list, the name provided is valid
    - [ReviewValidationException.java, AccountValidationException.java, ListNameValidationException.java and UnknownListType.java live here]
  - dto (subfolder)
    - AccountInfo.java
      - Holds the username, nickname and id of a given account. Passed into things like SessionManager.java
  - exceptions (subfolder)
    - AuthenticationException.java (see later)
    - AuthorizationException.java (see later)
  - security (subfolder)
    - PasswordEncoder.java
        - Encodes/hashes the user's password using PBKDF2 with HMAC-SHA-256 before storage
  - services (subfolder)
    - account (subfolder)
      - dto (subfolder)
        - CreateAccountRequest.java
            - Holds the information to be sent when creating a new account
        - LoginRequest.java
            - Holds the information to be sent when signing into an existing account
      - AccountService.java
        - Handles all account related operations, including creation, fetching, login, etc.
    - lists (subfolder)
      - ListService.java
        - Handles all list related operations, such as creating and deleting lists.
      - (ListNotFoundException.java and DuplicateMovieInSameListException.java live here.)
    - movie (subfolder)
      - MovieService.java
        - Handles all movie related operations, including creation, fetching, etc.
      - HomeDiscoveryService.java
        - Handles operations involving the movies found on the homepage (popular, now playing and upcoming movies, for example)
    - review (subfolder)
      - dto (subfolder)
        - CreateReviewRequest.java
          - Holds the information to make a request to create a review in our system
        - UpdateReviewRequest.java
          - Holds the information to make a request to update a review in our system
        - ReviewInfo.java
          - Holds the information of a particular review. Used in classes like ReviewService.java
      - ReviewService.java
        - Handles all review operations, such as creating, updating and deleting reviews
      - (InvalidReviewTimestampException.java and ReviewNotFoundException.java live here)
    - search (subfolder)
      - MovieSearchService.java
        - Handles the search bar operations
      - MovieRetrievalServiceException.java lives here too. See later
  - session (subfolder)
    - SessionManager.java
        - Manages the user's login session

- Persistence
  - dto (subfolder)
    - ReviewWithAuthor.java
      - Holds the author associated with a review for things like ReviewPersistenceReal
  - interfaces (subfolder)
    - Interfaces for the required stub and real databases for each DTO/concept we need one for
    - The following have a ______Persistence.java interface class:
      - Account
      - Actor
      - Director
      - MovieDiscovery
      - MovieList
      - Movie
      - Review
      - Tag
  - reals (subfolder)
    - The real databases for the following DTOs live here, under ____PersistenceReal.java:
      - Account
      - MovieList
      - Review
    - These are the necessary ones so far, since these are all objects users can attempt to instantiate themselves, and we need to store them
  - stubs (subfolder)
    - The fake, in-memory databases for the following DTOs live here under _____PersistenceStub.java:
      - Account
      - Actor
      - Director
      - MovieList
      - Movie
      - Tag
  - tmdpAPI (subfolder)
    - TmdbAndroidHttpClient.java
      - Used for some UI operations that were not supported by the API
    - TmdbMovieConverter.java
      - Turns specific movie objects from the API into ones recognized in our domain
    - TmdbMovieDiscoveryPersistence.java
      - Stores the movies currently under the popular, now playing and upcmoing categories from our APU
    - TmdbMovieFetcher.java
      - Gets movie information from the API
    - TmdbMoviePersistence.java
      - Holds and gets movies from the API
    - (InvalidDirectorException.java and MovieRetrievalException.java live here)
  - (PersistenceException.java lives here)

- Finally, we have the following entities...
  - Account.java
  - Actor.java
  - Director.java
  - ListType.java (as an enum, stores the type of list a MovieList is)
  - MoviePreview.java
  - MovieTag.java
  - Review.java
  - SceneItMovie.java
  - UserList.java

- ...And the following Custom Exceptions. The names are relatively self-explanatory
  - AccountValidationException.java
  - ReviewValidationException.java
  - AuthenticationException.java
  - ListNameValdiationException.java
  - UnknownListTypeException.java
  - AuthenticationException.java
  - AuthorizationException.java
  - AccountNotFoundException.java
  - ListNotFoundException.java
  - DuplcateMovieInSameListException.java
  - InvalidReviewTimestampException.java
  - ReviewNotFoundException.java
  - MovieRetrievalServiceException.java
  - InvalidDirectorException.java
  - MovieRetrievalException.java
  - PersistenceException.java
  
<br> 

Architecture Diagram
=======

Below is the diagram depicting the architecture of our application. This includes all layers, the associated DTOs and the custom exceptions. This is the current scope, both what was completed in iteration 1 and what was changed and added in the events of iteration 2

![Iteration2ArchitectureDiagram.jpg](Iteration2ArchitectureDiagram.jpg)
