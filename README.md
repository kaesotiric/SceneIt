# SceneIt

## Overview
SceneIt is a movie application designed to help find your favourite movies. We offer many services such as tailored recommendations, the latest and most popular movies, a search function, lists for organizing and reviews to share your thoughts on movies

### Website Link: https://scene-it-website.netlify.app/
### Website folder: [website](https://code.cs.umanitoba.ca/3350/comp3350-fall2026/a01-g09-scene_it/-/tree/ae6b8a9b0f2739c42aceef15b15ff3faa23fe277/website)
The project's website. Instructions here:

To run the website:
- Install Ruby and run `gem install bundler` in the terminal
- Download the website folder and open it in a terminal. Then run `bundle install` and `bundle exec jekyll serve`.
- Then click the provided link in the terminal. (Website was created through the static website generator jekyll).

## Android Studio + SDK Requirements
- Android Studio Version: Quail4[2026.1.4]
- Compile SDK: Android API 37
- Target SDK: Android API 37
- Minimum SDK: Android API 24

# Instructions
Clone the repository to your local device and make sure that main is selected as the branch
- Import into android studio
- Ensure the app configuration is selected. MovieGridActivity.java is the entry point
- Press the green play button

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

## Default Account(s)
User: DrRobotnik
Pass: abcde123

User: Tony
Pass: password

# Tests
All tests can be run with coverage in the test folder found next to the app folder

## Vision: [VISION.md](https://code.cs.umanitoba.ca/3350/comp3350-fall2026/a01-g09-scene_it/-/blob/ef609a40cc054bc0d40a716f9771d7db929c1763/VISION.md)
## Architecture: [ARCHITECTURE_V3.md](https://code.cs.umanitoba.ca/3350/comp3350-fall2026/a01-g09-scene_it/-/blob/ebaa05d30c18815a00c2ba105428d7ad50333180/docs/ARCHITECTURE_V3.md)
## Retrospective: [RETROSPECTIVE.md](https://code.cs.umanitoba.ca/3350/comp3350-fall2026/a01-g09-scene_it/-/blob/ebaa05d30c18815a00c2ba105428d7ad50333180/docs/RETROSPECTIVE.md)
