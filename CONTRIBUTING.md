# Contributing to Compose Spotlight

Thanks for your interest in contributing to Compose Spotlight.

Compose Spotlight is a Jetpack Compose showcase and walkthrough library for highlighting UI elements and guiding users through app features.

## Project Structure

```text
compose-spotlight/
 ├── spotlight/      # Library module
 ├── app/            # Sample app
 ├── README.md
 ├── CHANGELOG.md
 └── LICENSE
```

## Running the Project

Clone the repository and open it in Android Studio.

To run the sample app:

```bash
./gradlew :app:assembleDebug
```

To publish the library locally:

```bash
./gradlew :spotlight:publishToMavenLocal
```

## Development Guidelines

* Keep public APIs simple and Compose-friendly.
* Avoid adding unnecessary Android-only dependencies unless required.
* Prefer customization through `SpotlightStyle`, `SpotlightContentStyle`, and target parameters.
* Keep the sample app updated when adding new features.
* Update `README.md` and `CHANGELOG.md` for public-facing changes.

## Pull Requests

Before opening a pull request:

* Make sure the project builds successfully.
* Test the sample app.
* Add documentation for any new public API.
* Keep changes focused and easy to review.

## Roadmap Areas

* Compose Multiplatform support.
* Advanced animations.
* Arrow and pointer support.
* Accessibility improvements.
* Custom composable content slots.
* Maven Central publishing.
