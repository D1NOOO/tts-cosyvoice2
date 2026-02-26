# TTS API Documentation

Complete API reference for the TTS (Text-to-Speech) service.

## Base URL

- **Local Development:** `http://localhost:7790/api/tts`
- **Docker Deployment:** `http://localhost:7790/api/tts` or `http://localhost/api/tts`

## Authentication

All API requests require authentication using a Bearer token in the `Authorization` header. The token is configured via the `TTS_API_AUTH_TOKEN` environment variable and is automatically included by the backend service.

## Endpoints

### Health Check

#### `GET /health`

Check if the service is running.

**Response:**
```json
"OK"
```

---

### Voice Management

#### `POST /voice/upload`

Upload a custom voice sample for personalized TTS.

**Content-Type:** `multipart/form-data`

**Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| file | File | Yes | Audio file (WAV, MP3, etc.) max 10MB |
| model | String | Yes | TTS model to use |
| customName | String | Yes | Custom name for the voice |
| text | String | Yes | Sample text that matches the voice recording |

**Example Request:**
```bash
curl -X POST http://localhost:7790/api/tts/voice/upload \
  -F "file=@voice_sample.wav" \
  -F "model=FunAudioLLM/CosyVoice2-0.5B" \
  -F "customName=MyVoice" \
  -F "text=Hello, this is a sample voice recording."
```

**Response:**
```json
{
  "uri": "voice://custom/abc123",
  "customName": "MyVoice",
  "model": "FunAudioLLM/CosyVoice2-0.5B",
  "text": "Hello, this is a sample voice recording."
}
```

---

#### `GET /voice/list`

Get list of all available voices (system and custom).

**Example Request:**
```bash
curl http://localhost:7790/api/tts/voice/list
```

**Response:**
```json
{
  "result": [
    {
      "uri": "voice://preset/male_1",
      "customName": "Male Voice 1",
      "model": "FunAudioLLM/CosyVoice2-0.5B",
      "text": "Default male voice"
    },
    {
      "uri": "voice://custom/abc123",
      "customName": "MyVoice",
      "model": "FunAudioLLM/CosyVoice2-0.5B",
      "text": "Hello, this is a sample voice recording."
    }
  ]
}
```

---

#### `POST /voice/delete`

Delete a custom voice.

**Content-Type:** `application/json`

**Request Body:**
```json
{
  "uri": "voice://custom/abc123"
}
```

**Example Request:**
```bash
curl -X POST http://localhost:7790/api/tts/voice/delete \
  -H "Content-Type: application/json" \
  -d '{"uri":"voice://custom/abc123"}'
```

**Response:**
```json
{
  "success": true,
  "message": "Voice deleted successfully"
}
```

---

### Speech Generation

#### `POST /speech`

Generate speech from text (JSON request).

**Content-Type:** `application/json`

**Request Body:**
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| model | String | No | FunAudioLLM/CosyVoice2-0.5B | TTS model to use |
| input | String | Yes | - | Text to convert to speech |
| voice | String | Yes | - | Voice URI to use |
| responseFormat | String | No | mp3 | Audio format: mp3, wav, opus, pcm |
| sampleRate | Integer | No | 44100 | Sample rate in Hz |
| stream | Boolean | No | true | Enable streaming response |
| speed | Double | No | 1.0 | Speech speed (0.5 - 2.0) |
| gain | Double | No | 0.0 | Volume gain in dB (-10.0 to 10.0) |

**Example Request:**
```bash
curl -X POST http://localhost:7790/api/tts/speech \
  -H "Content-Type: application/json" \
  -d '{
    "model": "FunAudioLLM/CosyVoice2-0.5B",
    "input": "Hello, how are you today?",
    "voice": "voice://preset/male_1",
    "responseFormat": "mp3",
    "sampleRate": 44100,
    "speed": 1.0,
    "gain": 0.0
  }' \
  --output speech.mp3
```

**Response:** Binary audio data

---

#### `GET /speech`

Generate speech from text (GET request with query parameters).

**Query Parameters:**
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| model | String | No | FunAudioLLM/CosyVoice2-0.5B | TTS model to use |
| input | String | Yes | - | Text to convert to speech |
| voice | String | Yes | - | Voice URI to use |
| responseFormat | String | No | mp3 | Audio format: mp3, wav, opus, pcm |
| sampleRate | Integer | No | 44100 | Sample rate in Hz |
| stream | Boolean | No | true | Enable streaming response |
| speed | Double | No | 1.0 | Speech speed (0.5 - 2.0) |
| gain | Double | No | 0.0 | Volume gain in dB (-10.0 to 10.0) |

**Example Request:**
```bash
curl "http://localhost:7790/api/tts/speech?input=Hello%20world&voice=voice://preset/male_1&responseFormat=mp3" \
  --output speech.mp3
```

**Response:** Binary audio data

---

### Monitoring

#### `GET /actuator/health`

Get detailed health status.

**Example Request:**
```bash
curl http://localhost:7790/api/actuator/health
```

**Response:**
```json
{
  "status": "UP",
  "components": {
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 500107862016,
        "free": 200107862016,
        "threshold": 10485760,
        "exists": true
      }
    }
  }
}
```

---

## Error Responses

All errors follow a consistent format:

```json
{
  "error": "Error type",
  "message": "Detailed error message",
  "statusCode": 400
}
```

### Common HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | Success |
| 400 | Bad Request - Invalid parameters |
| 404 | Not Found - Resource does not exist |
| 413 | Payload Too Large - File exceeds 10MB |
| 500 | Internal Server Error |
| 502 | Bad Gateway - TTS API error |

## Rate Limiting

The application does not impose rate limiting, but the underlying TTS API may have its own limits. Please consult the SiliconFlow API documentation for details.

## Audio Format Details

| Format | MIME Type | Description |
|--------|-----------|-------------|
| mp3 | audio/mpeg | Compressed, widely supported |
| wav | audio/wav | Uncompressed, high quality |
| opus | audio/opus | Compressed, efficient |
| pcm | audio/pcm | Raw audio data |

## Sample Rate Options

Common sample rates:
- **8000 Hz** - Telephone quality
- **16000 Hz** - Wideband audio
- **22050 Hz** - FM radio quality
- **44100 Hz** - CD quality (default)
- **48000 Hz** - Professional audio

## Example Workflows

### Complete Voice Cloning Workflow

1. **Upload voice sample:**
```bash
curl -X POST http://localhost:7790/api/tts/voice/upload \
  -F "file=@my_voice.wav" \
  -F "model=FunAudioLLM/CosyVoice2-0.5B" \
  -F "customName=MyClonedVoice" \
  -F "text=The quick brown fox jumps over the lazy dog"
```

2. **Get voice URI from response and generate speech:**
```bash
curl -X POST http://localhost:7790/api/tts/speech \
  -H "Content-Type: application/json" \
  -d '{
    "input": "This is a test using my cloned voice!",
    "voice": "voice://custom/your_voice_id",
    "responseFormat": "mp3"
  }' \
  --output cloned_speech.mp3
```

3. **Play or download the generated audio**

---

For more information, see the [README](README.md) and [troubleshooting guides](DOCKER_DEPLOYMENT.md#troubleshooting).
