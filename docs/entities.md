## Account

| field        | type   | description                   | database suggestion      |
|--------------|--------|-------------------------------|--------------------------|
| id           | long   | the account's unique id       | INTEGER PK AUTOINCREMENT |
| username     | String | the account's username        | TEXT UNIQUE NOT NULL     |
| nickname     | String | the user(account)'s nickname  | TEXT NOT NULL            |
| passwordHash | String | the account's hashed password | TEXT NOT NULL            |

- for passwordHash, if too complicated to do in iteration 1, then maybe save for later iterations, and pretend it is hashed for now

## Movie

| field       | type     | description                      | database suggestion      |
|-------------|----------|----------------------------------|--------------------------|
| id          | long     | the movie's unique id            | INTEGER PK AUTOINCREMENT |
| title       | String   | the movie's title                | TEXT NOT NULL            |
| director    | String   | the movie's director's name      | TEXT NOT NULL            |
| duration    | Duration | the movie's duration, in seconds | INTEGER NOT NULL         |
| plotSummary | String   | the movie's plot summary         | TEXT NOT NULL            |

- movie shouldn't store castList or tagList, otherwise that's violating 1NF for database; we should use another table to store their relationships and query for that when needed

## Cast

| field       | type     | description                      | database suggestion      |
|-------------|----------|----------------------------------|--------------------------|
| id          | long     | the actor's unique id             | INTEGER PK AUTOINCREMENT |
| name        | String   | the actor's name                  | TEXT NOT NULL            |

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
| rating    | int     | the review's rating, ranged from 1 to 5     | INTEGER NOT NULL         |
| content   | String  | the review's content                        | TEXT NOT NULL            |

## Notes

- Create: presentation passes information needed (dto) to application, application construct instance then pass to persistence to write to database, then persistence returns the result
- Read: presentation gets the information read by application from persistence
- Update: presentation already got an entity instance when updating; presentation calls application methods which calls domain and persistence methods
- Delete: presentation calls application to delete in persistence, domain not participated for simple deletion

## Questions

- I'm not sure what's the relationship between a MovieTag and a genre? if a MovieTag is just genre why don't we just call it Genre?
- For movie, do we store director in another table (ie. make director an entity)?



