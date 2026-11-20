## Purpose

The purpose of this document is to document the structure and attributes of the domain entities used 
in business layer. It provides a shared reference for the development team to ensure a consistent understanding
and implementation of the domain model entities.

## Account

| field        | type   | description                   | database suggestion      |
|--------------|--------|-------------------------------|--------------------------|
| id           | long   | the account's unique id       | INTEGER PK AUTOINCREMENT |
| username     | String | the account's username        | TEXT UNIQUE NOT NULL     |
| nickname     | String | the user(account)'s nickname  | TEXT NOT NULL            |
| passwordHash | String | the account's hashed password | TEXT NOT NULL            |

## SceneItMovie

| field       | type     | description                         |
|-------------|----------|-------------------------------------|
| movieId     | long     | unique id for each movie            |
| title       | String   | title of each movie                 |
| directorId  | long     | the id of the movie's main director |
| duration    | Duration | duration of the movie               |
| plotSummary | String   | the plot summary of the movie       |

- Business movie entity.
- This won't be stored in our database, since we are getting movie information through TMDb api.

## MoviePreview

| field     | type   | description                                                           |
|-----------|--------|-----------------------------------------------------------------------|
| movieId   | long   | unique id for each movie                                              |
| tiitle    | String | title of each movie                                                   |
| overview  | String | the overview of each movie                                            |
| posterUrl | String | the url to the poster, need to fetch the eact picture when displaying |
| rating    | Double | the TMDb rating of each movie                                         |

- Preview version of each movie.
- This won't be stored in our database, since we are getting movie information through TMDb api.

## Actor

| field    | type   | description                 | database suggestion      |
|----------|--------|-----------------------------|--------------------------|
| id       | long   | the actor's unique id       | INTEGER PK AUTOINCREMENT |
| name     | String | the actor's name            | TEXT NOT NULL            |
| knownFor | String | what is the actor known for | TEXT NOT NULL            |

## Director
| field      | type   | description              | database suggestion      |
|------------|--------|--------------------------|--------------------------|
| directorId | long   | the director's unique id | INTEGER PK AUTOINCREMENT |
| name       | String | the director's name      | TEXT NOT NULL            |

## MovieTag

| field | type     | description         | database suggestion      |
|-------|----------|---------------------|--------------------------|
| id    | long     | the tag's unique id | INTEGER PK AUTOINCREMENT |
| genre | String   | the genre's name    | TEXT NOT NULL            |

## Review

| field     | type    | description                                 | database suggestion      |
|-----------|---------|---------------------------------------------|--------------------------|
| id        | long    | the review's unique id                      | INTEGER PK AUTOINCREMENT |
| accountId | long    | the reviewer's account id                   | INTEGER NOT NULL         |
| movieId   | long    | the id of the sceneItMovie being reviewed   | INTEGER NOT NULL         |
| createdAt | Instant | the instant when the review is created      | INTEGER NOT NULL         |
| updatedAt | Instant | the instant when the review is last updated | INTEGER NOT NULL         |
| rating    | int     | the review's rating, ranged from 1 to 5     | INTEGER NOT NULL         |
| content   | String  | the review's content                        | TEXT NOT NULL            |

## UserList

| field     | type     | description                 | database suggestion      |
|-----------|----------|-----------------------------|--------------------------|
| listId    | long     | the list's unique id        | INTEGER PK AUTOINCREMENT |
| accountId | long     | the list owner's account id | INTEGER NOT NULL         |
| listName  | String   | the list's name             | TEXT NOT NULL            |
| listType  | ListType | the list's type             | TEXT NOT NULL            |

- for ListType see below

### ListType

| field       | type   | description                          |
|-------------|--------|--------------------------------------|
| defaultName | String | the default name of the type of list |

- Enumeration that represents all possible types of lists, for now including CUSTOM, FAVOURITES, WISHLIST, and WATCHED. 
- This won't stored in our database as a separate table, when reading and writing to database we will store it as text and do the type conversion in code.
