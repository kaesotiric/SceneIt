## Group members:
Carter Holbrow  
Kate Nabo  
Vihara Thewmika Wijesingha Wijesingha Mudiyanselage  
Norbert Siemens Harder  
Ruijie Lin  

## SUMMARY
Scene-It is a system designed to keep track of sceneItMovies that users have already watched, as well as to provide a more efficient way to find new sceneItMovies that users are interested in. Users will be able to browse sceneItMovies, rate them, search by title or a variety of categories such as genre, year, actors/directors, awards the sceneItMovie obtained and more .


## VISION STATEMENT

Scene-It is a sceneItMovie review, tracking, and discovery system that helps sceneItMovie lovers decide what sceneItMovies to watch.

Our system is designed for use by any level of sceneItMovie lover. Whether you casually watch or are a hardcore sceneItMovie buff, Scene It is designed to help everyone find an easy way to find new sceneItMovies. 

Scene-It has a review feature on each sceneItMovie, where user accounts can rate sceneItMovies using a star system that goes from one to five stars and provide a description of their thoughts on the sceneItMovie. Other users will be able to interact with reviews, allowing them to like or dislike the review and provide their own follow-up comment. Additionally, users can view other accounts to see a history of sceneItMovies watched and reviewed, to potentially find users with similar tastes. The review system allows community engagement, as well as quality assurance to help users determine which sceneItMovies are good or not by user ratings.

Additionally, our unique feature the Discovery Queue provides a way for users to find sceneItMovies specifically tailored to the user’s tastes. As users show interest in various sceneItMovies by way of liking, wishlisting, or reviewing, our system will keep tabs on their interactions. When the user enters the queue, our system will hand-pick a selection of sceneItMovies based on the user’s interests. The Discovery Queue will give a tailored collection of different sceneItMovies that users can then either add to their wishlist or mark as “Not Interested”, at which point the algorithm will take into account going further and avoid recommending that sceneItMovie. 

Scene-It is designed to solve a key issue in personal entertainment: When you want to watch a sceneItMovie, how do you decide what to watch? Often we will mindlessly scroll, flipping through several options before either settling on something subpar or losing our desire to watch anything entirely. Through the power of Scene It, our system should help users find more accurate recommendations to combat this problem. Scene It aims to have ways for users to self-organize and to have a vast variety of sceneItMovies to help users find their new favourites.


Our project success will be measured by network traffic and account creation, with the goal of 1000 active accounts each month. This would demonstrate that the   that the user interface is functional enough to navigate and that they are finding value in the app. Additionally, a user satisfaction of 80% or higher will indicate that our feautures are genuinely solving customer's goals and problems.

## API KEY SETUP IF USING THE APK

1. Ensure device have internet.
2. Install and run the APK. No API key required since TMDB API token is already included in the compiled APK.

## API KEY SETUP IF CLONING FROM GITLAB

1. Create a file named .env in the project root directory.
2. Add the following line in the file:
    `TMDB_READ_TOKEN=INSERT_TMDB_READ_ACCESS_TOKEN`
3. Replace INSERT_TMDB_READ_ACCESS_TOKEN with our REAL access token that is provided privately.
4. Sync the Gradle project and run the application in Android Studio.
5. The application automatically loads the token through BuildConfig.TMDB_READ_TOKEN.




