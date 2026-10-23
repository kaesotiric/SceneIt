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

## Movie

| field       | type     | description                      | database suggestion      |
|-------------|----------|----------------------------------|--------------------------|
| id          | long     | the movie's unique id            | INTEGER PK AUTOINCREMENT |
| title       | String   | the movie's title                | TEXT NOT NULL            |
| directorId  | long     | the movie's director's id        | INTEGER NOT NULL         |
| duration    | Duration | the movie's duration, in seconds | INTEGER NOT NULL         |
| plotSummary | String   | the movie's plot summary         | TEXT NOT NULL            |

- movie shouldn't store castList or tagList, otherwise that's violating 1NF for database; we should use another table to store their relationships and query for that when needed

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
| movieId   | long    | the id of the movie being reviewed          | INTEGER NOT NULL         |
| createdAt | Instant | the instant when the review is created      | INTEGER NOT NULL         |
| updatedAt | Instant | the instant when the review is last updated | INTEGER NOT NULL         |
| title     | String  | the review's title                          | TEXT NOT NULL            |
| rating    | int     | the review's rating, ranged from 1 to 5     | INTEGER NOT NULL         |
| content   | String  | the review's content                        | TEXT NOT NULL            |

## UserList

| field     | type   | description                 | database suggestion      |
|-----------|--------|-----------------------------|--------------------------|
| listId    | long   | the list's unique id        | INTEGER PK AUTOINCREMENT |
| accountId | long   | the list owner's account id | INTEGER NOT NULL         |
| listName  | String | the list's name             | TEXT NOT NULL            |