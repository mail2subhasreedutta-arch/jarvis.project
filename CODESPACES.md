# Development in Codespaces

1. Open the repository on GitHub and create a Codespace using the main branch.
2. In the editor choose Terminal > New Terminal.
3. To enable Grok, enter the key at the hidden prompt in the terminal. Do not paste it into a source file or chat.

```bash
read -s -p "Enter xAI API key: " XAI_API_KEY
echo
export XAI_API_KEY
mvn clean package
java -jar target/jarvis-brain-1.0.0.jar
```

For offline study tools only, you can skip the first three commands. Open port 3000 in the Ports tab. Keep the forwarded port private.

Stop the server with Ctrl+C and stop the Codespace when finished. Hosting and API usage may incur charges. Codespaces is a development environment and can stop when idle.