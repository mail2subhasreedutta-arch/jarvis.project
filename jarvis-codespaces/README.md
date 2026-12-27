# JARVIS Java Assistant

A local Java 17 server that serves the JARVIS console and sends conversation messages to the xAI Grok API.

## What you need

- Java Development Kit 17 or newer
- Apache Maven
- An xAI API key with access to a Grok model. API usage may incur charges. Check the provider's eligibility and billing terms before using it.

## Run on Windows

Open PowerShell in this project folder. Check that Java and Maven are available.

    java -version
    mvn -version

Set your API key in the current PowerShell session. This prompt hides the key while you type it.

    $key = Read-Host "Enter your xAI API key" -AsSecureString
    $env:XAI_API_KEY = [System.Net.NetworkCredential]::new("", $key).Password

The default model is grok-4.6. If your account uses a different available model, set it before starting.

    $env:XAI_MODEL = "your-model-id"

Build and start the app.

    mvn clean package
    java -jar target/jarvis-brain-1.0.0.jar

Open http://localhost:3000 in your browser. The console connects to /chat automatically on its first visit. If Settings shows demo mode, set the chat endpoint to /chat and save.

Press Ctrl+C in PowerShell to stop the server. Close the terminal to discard its environment variables.

## Put it on GitHub

Extract the project and open the folder containing pom.xml in your editor. Add these files to your repository using GitHub's upload files feature or your editor's Git integration. If your repository already contains code, keep that code and review the files before merging.

Never commit your API key. The .gitignore excludes build output and common local files. No key is included in this project.

## Project layout

- src/main/java/jarvis/Main.java — local server and Grok connection
- src/main/resources/jarvis-console.html — interface, voice input and browser conversation history
- pom.xml — Maven build and dependencies

## Customize

Edit INSTRUCTIONS in Main.java to change the assistant's behavior. The browser sends the current conversation with each request. History is saved in browser storage, and you can clear it in Memory. Voice input depends on browser support and microphone permission.

This starter answers questions using the configured model. Accuracy depends on the model and available context. It has no live web search or computer-control tools. Run it locally for personal use. Do not expose this starter as a public service.

## Troubleshooting

- If java or mvn is not recognized, install the corresponding JDK or Maven and reopen PowerShell.
- If Grok returns an error, check your API key, model access and account usage in the xAI dashboard.
- If port 3000 is already in use, stop the other local application using that port before starting JARVIS.
