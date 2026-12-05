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
| stream | Boolean | No | true | Upstream hint; these legacy routes still return a complete audio file |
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
| stream | Boolean | No | true | Upstream hint; these legacy routes still return a complete audio file |
| speed | Double | No | 1.0 | Speech speed (0.5 - 2.0) |
| gain | Double | No | 0.0 | Volume gain in dB (-10.0 to 10.0) |

**Example Request:**
```bash
curl "http://localhost:7790/api/tts/speech?input=Hello%20world&voice=voice://preset/male_1&responseFormat=mp3" \
  --output speech.mp3
```

**Response:** Binary audio data

---

### OpenAI-compatible MP3 streaming

Opt in with `stream_format: "audio"` on `POST /v1/audio/speech`. The response is an
`audio/mpeg` byte stream, not server-sent events. Its first chunk is forwarded as soon
as the upstream sends audio. Omit `stream_format` for the original buffered download.
The legacy `stream` field alone does not enable gateway streaming.

```bash
curl --fail-with-body --no-buffer http://localhost:8080/v1/audio/speech \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_GATEWAY_TOKEN" \
  -d '{"model":"FunAudioLLM/CosyVoice2-0.5B","input":"你好！","voice":"FunAudioLLM/CosyVoice2-0.5B:alex","response_format":"mp3","stream_format":"audio"}' \
  --output speech.mp3
```

- This version streams MP3 only (32 or 44.1 kHz, 44.1 kHz by default). SSE, other audio formats and `stream: false` with `stream_format: "audio"` return a 400 error. GET and Azure-compatible synthesis retain their existing behavior.
- Use a streaming HTTP reader for playback or processing before completion; waiting for the full response in the client negates the latency improvement.
- The bundled Nginx honors the gateway's `X-Accel-Buffering: no` header. Ensure any additional reverse proxy also forwards chunks without buffering.
- Concurrent MP3 streams are capped per instance (`TTS_MP3_MAX_CONCURRENT`, default 8). Excess requests get a 503. If a stream fails after audio has started, treat the audio as incomplete instead of expecting a JSON error midstream.
- To roll back the behavior without reverting code, set `TTS_MP3_STREAMING_ENABLED=false` and restart the backend. Explicit stream requests then return 503; buffered downloads continue to work.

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

## Azure Speech Compatible API

The gateway implements the text-to-speech subset of the
[Azure Speech REST API](https://learn.microsoft.com/azure/ai-services/speech-service/rest-text-to-speech),
so tools and SDK code written against Azure can be pointed at this server by changing the endpoint URL.

### Authentication

Identical to Azure. Either header works on the synthesis and voices endpoints:

| Header | Value |
|--------|-------|
| `Ocp-Apim-Subscription-Key` | Your gateway secret (`TTS_WEB_SECRET`) |
| `Authorization` | `Bearer <token>` obtained from `/sts/v1.0/issueToken` |

If `TTS_WEB_SECRET` is not configured, authentication is disabled (local development mode).

### `POST /sts/v1.0/issueToken`

Exchanges a subscription key for a bearer token (valid 10 minutes by default,
configurable via `TTS_AZURE_TOKEN_TTL_MINUTES`).

```bash
curl -X POST "http://localhost:7790/sts/v1.0/issueToken" \
  -H "Ocp-Apim-Subscription-Key: $TTS_WEB_SECRET"
```

**Response:** the token as `text/plain`.

### `POST /cognitiveservices/v1`

Synthesizes speech from an SSML document.

**Headers:**

| Header | Required | Description |
|--------|----------|-------------|
| `Content-Type` | Yes | `application/ssml+xml` |
| `X-Microsoft-OutputFormat` | No | Output format (default `riff-24khz-16bit-mono-pcm`) |

**Body:** SSML. The first `<voice>` element is synthesized; `<prosody rate>` maps to speed
(named values `x-slow`…`x-fast`, percentages like `+20%`, or bare multipliers like `1.5`).

```bash
curl -X POST "http://localhost:7790/cognitiveservices/v1" \
  -H "Ocp-Apim-Subscription-Key: $TTS_WEB_SECRET" \
  -H "Content-Type: application/ssml+xml" \
  -H "X-Microsoft-OutputFormat: audio-24khz-96kbitrate-mono-mp3" \
  -d "<speak version='1.0' xml:lang='zh-CN'><voice name='alex'><prosody rate='+10%'>你好，世界</prosody></voice></speak>" \
  --output speech.mp3
```

**Voice name resolution order:**

1. Built-in CosyVoice2 short names: `alex`, `anna`, `bella`, `benjamin`, `charles`, `claire`, `david`, `diana`
2. Full upstream references passed through unchanged (`speech:...` URIs, `model:voice`)
3. Uploaded custom voices, matched by name
4. Fallback to the configured default voice (`TTS_AZURE_DEFAULT_VOICE`)

**Supported output formats:**

| `X-Microsoft-OutputFormat` | Mapped to |
|----------------------------|-----------|
| `audio-{16\|24\|48}khz-*-mono-mp3` | MP3 at 16/24/48 kHz |
| `riff-{8\|16\|24\|48}khz-16bit-mono-pcm`, `riff-44100hz-16bit-mono-pcm` | WAV |
| `raw-{8\|16\|24\|48}khz-16bit-mono-pcm`, `raw-44100hz-16bit-mono-pcm` | Raw PCM |
| `ogg-{16\|24\|48}khz-16bit-mono-opus`, `audio-{16\|24}khz-16bit-mono-opus` | Opus |

Unsupported format strings return `400`.

### `GET /cognitiveservices/voices/list`

Returns available voices in the Azure voices-list JSON shape (PascalCase fields):
the 8 built-in CosyVoice2 voices plus any custom voices uploaded to the upstream provider.

```bash
curl "http://localhost:7790/cognitiveservices/voices/list" \
  -H "Ocp-Apim-Subscription-Key: $TTS_WEB_SECRET"
```

```json
[
  {
    "Name": "FunAudioLLM/CosyVoice2-0.5B:alex",
    "DisplayName": "Alex",
    "LocalName": "Alex",
    "ShortName": "alex",
    "Gender": "Male",
    "Locale": "zh-CN",
    "LocaleName": "Chinese (Mainland)",
    "SampleRateHertz": "24000",
    "VoiceType": "Neural",
    "Status": "GA"
  }
]
```

**Compatibility notes:**

- SSML is parsed with DOCTYPE declarations disabled (XXE protection); documents containing a DOCTYPE are rejected with `400`.
- Error bodies use this gateway's JSON error format rather than Azure's, but status codes match (`401` unauthorized, `400` bad SSML/format).
- Azure regional hostnames obviously don't apply — point clients directly at this server.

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

### Optional Azure Speech upstream

The gateway still defaults to SiliconFlow. To opt in, configure
`TTS_AZURE_UPSTREAM_ENABLED=true`, `TTS_AZURE_UPSTREAM_REGION` (such as `eastasia`)
and `TTS_AZURE_UPSTREAM_KEY` on the backend. Keep the key in your deployment
secrets, not in Git. The existing inbound Azure-compatible endpoints are unchanged.

Use the same authenticated `POST /v1/audio/speech` endpoint. Select Azure with
`model: "azure-speech"` and use an Azure voice name; there is no provider fallback:

```json
{
  "model": "azure-speech",
  "input": "你好，欢迎使用语音接口。",
  "voice": "zh-CN-XiaoxiaoNeural",
  "response_format": "mp3",
  "stream_format": "audio"
}
```

Azure supports mono MP3 (streamed or downloaded) and 16-bit PCM WAV (download
only) at 16000, 24000 or 48000 Hz; without a preset the default is 24000 Hz.
Supported speed range is 0.5 to 2. Omit `stream_format` for a buffered download.
Only `response_format` MP3 supports binary streaming; there is no SSE. The
`web-mp3` preset remains 44100 Hz and requires an explicit Azure-compatible
sample rate override when using the Azure alias.

Run with `TTS_AZURE_UPSTREAM_ENABLED=false` (default) to disable the alias
without changing the SiliconFlow default. Set `TTS_MP3_STREAMING_ENABLED=false`
to disable explicit streaming across both providers.
