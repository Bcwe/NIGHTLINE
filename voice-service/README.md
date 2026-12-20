# NIGHTLINE AI narrator service

This small Node service keeps the ElevenLabs API key on the server. The Android app only receives generated audio; it never contains the provider key.

## Environment variables

Set these on the hosting service:

- `ELEVENLABS_API_KEY` — your private ElevenLabs API key (server secret; never put it in the Android app or GitHub source).
- `ELEVENLABS_VOICE_ID` — `TGYKmwHXOb9GvkZOKPC9` (NIGHTLINE's selected narrator voice).
- `PORT` — supplied automatically by most Node hosts.

Start command: `npm start` (or `node server.js`).

## Connect the Android app

After deploying this service over HTTPS, add a GitHub Actions repository secret named `NIGHTLINE_VOICE_URL` containing only the base URL, for example `https://your-voice-service.example` (no trailing path required). The APK build reads this secret and uses `/api/narrate`. If the URL is empty or the service is unavailable, the app falls back to the phone's installed English speech engine.

Check service configuration at `/health`. It reports whether the server has the API key configured without exposing the key.

## Safety

The service limits each client IP to 12 narration requests per minute and limits each script to 2,000 characters. Keep the host's own rate and usage limits enabled as well.
