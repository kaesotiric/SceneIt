Scene It Architecture Overview
=======

Scene It uses a 3-tier software architecture:
    - Presentation
    - Business (Logic)
    - Persistence

  Additionally, we have the Application layer as a middle layer

- Presentation: 
  - CreateAccountActivity.java
    - Visual activity that lets the user create a new account
  - MovieGridActivty.java
    - Visually displays the sceneItMovies in our system, specifically the poster and title of the sceneItMovie
    - As of Iteration 1, this is from the stub DB
  - MovieGridAdapter.java
    - Helper class for MovieGridActivity.java
    - Converts each sceneItMovie into a single cell for our sceneItMovie grid
  - Posters.java
    - Assigns a given poster to a sceneItMovie for visual display in other activities
  - SignInActivity.java
    - Visual activity that lets a user sign-in to their account
  - MovieDetailsActivity.java
    - Display more details about a sceneItMovie once clicked on, including cast, director, genre(s) and more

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
    - [ReviewValidationException.java and AccountValidationException.java live here; see below]
  - security (subfolder)
    - PasswordEncoder.java
        - Encodes/hashes the user's password using PBKDF2 with HMAC-SHA-256 before storage
  - services (subfolder)
    - account (subfolder)
      - dto (subfolder)
        - AccountInfo.java
            - Stores information about a user's account (Username, password, nickname) + 
        - CreateAccountRequest.java
            - Holds the information to be sent when creating a new account
        - LoginRequest.java
            - Holds the information to be sent when signing into an existing account
      - AccountService.java
        - Handles all account related operations, including creation, fetching, login, etc.
      - [AuthenticationException.java also lives here; See below]
    - MovieService.java
      - Handles all sceneItMovie related operations, including creation, fetching, etc.
    - ListService.java
      - Handles all list related operations, including creation, fetching, etc.
    - FilterService.java
      - Handles all filter related operations. Not much work here yet, this is for future iterations
  - session (subfolder)
    - SessionManager.java
        - Manages the user's login session

- Persistence
  - interfaces (subfolder)
    - Contains a _____Persistence.java interface for all DTOs
    - These are implemented by their respective ______PersistenceStub.java, and later by a real SQL database in the future iteration(s)
  - As of current, all DTOs have an associated ______PersistenceStub.java fake database that implements the associated _______Persistence.java class

- Finally, we have the following DTOs...
  - Account.java
  - Actor.java
  - Director.java
  - Movie.java
  - MovieTag.java
  - Review.java
  - UserList.java

- ...And the following Custom Exceptions
  - AccountValidationException.java
  - ReviewValidationException.java
  - AuthenticationException.java
  
<br> 

Architecture Diagram
=======

Below is the diagram depicting the architecture of our application. This includes all layers, the associated DTOs and the custom exceptions. This is only in the scope of what was completed in iteration 1

![iteration1ArchitectureDiagram.png](iteration1ArchitectureDiagram.png)
