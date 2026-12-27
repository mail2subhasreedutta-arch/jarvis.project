# Render preparation

This project includes a Dockerfile for building the Java service on Render.
The server uses the host-provided PORT when deployed. Without PORT it listens locally on port 3000.

The xAI key belongs in the server environment as XAI_API_KEY. Never put the key in a repository or browser file.

Important: this starter does not include personal sign-in or usage controls. Do not deploy its Grok endpoint publicly until a suitable private-access solution and spending limits are in place. A Render web service normally has a public URL.

Render may charge for hosting and xAI may charge for API usage. Check account eligibility and costs before deployment.