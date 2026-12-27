# Run JARVIS in GitHub Codespaces

No Java or Maven installation is needed on your computer. Codespaces runs the project in a cloud development environment. Codespaces usage and xAI API requests may incur charges. Check account eligibility and usage limits first.

1. Upload the extracted project files to your GitHub repository, including the .devcontainer folder and its devcontainer.json file. Make sure pom.xml is at the repository root.
2. On the repository page select Code, then Codespaces, then Create codespace on main (or your branch).
3. Wait for the workspace to open. In its terminal, enter the following commands.

```bash
read -s -p "Enter your xAI API key: " XAI_API_KEY
echo
export XAI_API_KEY
mvn clean package
java -jar target/jarvis-brain-1.0.0.jar
```

The key stays in that terminal session. Never put it in a file or upload it to GitHub. If your xAI account uses a different model, set XAI_MODEL in the terminal before starting the app.

4. Open the forwarded port 3000 when Codespaces offers to open it. You can also use the Ports tab and select the browser icon. The console should connect to /chat automatically. If needed, enter /chat in Settings and save.
5. Stop the app with Ctrl+C. Stop the codespace from GitHub when finished to avoid ongoing usage.

The application is intended for personal use. Keep the forwarded port private. If the API returns an error, check your model access and xAI account usage.