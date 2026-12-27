# JARVIS Study Assistant

A mobile-friendly assistant console with an online Grok connection and an offline study desk.

## What works

- Online chat through the Java backend and the xAI Responses API
- Voice input and read-aloud where the browser supports them
- Notes and flashcards saved in browser storage
- Installable web app on supported browsers when served over HTTPS
- Offline notes and flashcards after the hosted app has loaded and its service worker has cached the app

Grok requires an internet connection and a configured xAI API key. Offline study tools use your own notes and cards. This project does not include an offline AI model or an always-listening wake word.

## Run the backend

Build with Java 17 and Maven in a cloud development environment or on a host that supports Java.

    mvn clean package
    java -jar target/jarvis-brain-1.0.0.jar

Set XAI_API_KEY in the server environment before starting to enable Grok. XAI_MODEL can override the default model. Keep the key out of source files and GitHub. API usage may cost money.

The starter listens on 127.0.0.1:3000. It is intended for local development or private port forwarding. A permanent personal deployment needs a hosting service and additional deployment setup. Do not publish the unmodified chat endpoint as a public service.

## Use on your phone or laptop

Open the hosted HTTPS address in your browser. Use the browser's Install app or Add to Home screen option if available. Open Study desk to write notes and create flashcards. The first visit must be online for offline caching. Browser storage is specific to each device and can be cleared by the browser.

## Codespaces

See CODESPACES.md for a development run. Codespaces can stop after inactivity and may consume paid usage. It is not an always-on hosting service.