# TTS API Specifications

This document provides comprehensive API specifications for three mainstream Text-to-Speech (TTS) services:

1. **Azure Speech Service (TTS) v1 API**
2. **OpenAI TTS API (/v1/audio/speech)**
3. **ElevenLabs TTS API**

## 1. Azure Speech Service (TTS) v1 API

### Base URL Patterns
- Regional endpoint format: `https://{region}.tts.speech.microsoft.com/cognitiveservices/v1`
- Regional codes: `eastus`, `westus`, `westeurope`, `southeastasia`, etc.

### Endpoints

#### Text-to-Speech Conversion
- **Endpoint**: `https://{region}.tts.speech.microsoft.com/cognitiveservices/v1`
- **HTTP Method**: POST
- **Request Headers**:
  - `Ocp-Apim-Subscription-Key`: Speech Service API key
  - `Content-Type`: `application/ssml+xml`
  - `X-Microsoft-OutputFormat`: Audio output format
  - `User-Agent`: Client identifier

**Simple Text Input (SSML format):**
```http
POST /cognitiveservices/v1 HTTP/1.1
Host: eastus.tts.speech.microsoft.com
Content-Type: application/ssml+xml
X-Microsoft-OutputFormat: audio-16khz-128kbitrate-mono-mp3
User-Agent: curl
Ocp-Apim-Subscription-Key: YOUR_API_KEY

<speak version='1.0' xml:lang='en-US'><voice xml:lang='en-US' xml:gender='Female' name='en-US-JennyNeural'>This is a simple text to speech conversion.</voice></speak>
```

**SSML with Enhanced Features:**
```http
POST /cognitiveservices/v1 HTTP/1.1
Host: eastus.tts.speech.microsoft.com
Content-Type: application/ssml+xml
X-Microsoft-OutputFormat: riff-24khz-16bit-mono-pcm
Ocp-Apim-Subscription-Key: YOUR_API_KEY

<speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" xmlns:mstts="http://www.w3.org/2001/mstts" xml:lang="en-US">
    <voice name="en-US-JennyNeural">
        <mstts:express-as style="cheerful" role="YoungAdultFemale">
            This is a cheerful text-to-speech conversion.
        </mstts:express-as>
    </voice>
</speak>
```

#### Voice Management API
**List All Voices:**
- **Endpoint**: `https://{region}.tts.speech.microsoft.com/cognitiveservices/voices/list`
- **HTTP Method**: GET
- **Request Headers**:
  - `Authorization`: `Bearer YOUR_ACCESS_TOKEN` (or use Ocp-Apim-Subscription-Key)

**Response (JSON array):**
```json
[
  {
    "Name": "en-US-JennyNeural",
    "DisplayName": "Jenny (Neural)",
    "LocalName": "Jenny",
    "ShortName": "en-US-JennyNeural",
    "Gender": "Female",
    "Locale": "en-US",
    "LocaleName": "English (United States)",
    "StyleList": ["cheerful", "sad", "angry", "fearful", "friendly", "serious"],
    "SampleRateHertz": "48000",
    "VoiceType": "Neural",
    "Status": "GA"
  },
  {
    "Name": "fr-FR-HenriNeural",
    "DisplayName": "Henri (Neural)",
    "LocalName": "Henri",
    "ShortName": "fr-FR-HenriNeural",
    "Gender": "Male",
    "Locale": "fr-FR",
    "LocaleName": "French (France)",
    "StyleList": ["cheerful", "sad", "angry", "fearful", "friendly", "serious"],
    "SampleRateHertz": "48000",
    "VoiceType": "Neural",
    "Status": "GA"
  }
]
```

### Response Formats
- **Audio Formats**: MP3, WAV, PCM, OGG, WebM
- **X-Microsoft-OutputFormat options**:
  - `audio-16khz-128kbitrate-mono-mp3` (default)
  - `riff-24khz-16bit-mono-pcm`
  - `ogg-16khz-16bit-mono-opus`
  - `webm-24khz-16bit-mono-opus`
  - And many more lossy/lossless formats

### Authentication
1. **API Key Authentication**:
   - Use `Ocp-Apim-Subscription-Key` header with your Speech Service key
2. **Token Authentication**:
   - Get token from: `https://{region}.api.cognitive.microsoft.com/sts/v1.0/issuetoken`
   - Use `Authorization: Bearer YOUR_ACCESS_TOKEN` header

### Rate Limiting
- **Headers**:
  - `X-RateLimit-Limit`: Maximum requests per time window
  - `X-RateLimit-Remaining`: Remaining requests in current window
  - `X-RateLimit-Reset`: Time (Unix epoch) when window resets
  - `Retry-After`: Seconds to wait before retrying (on 429 errors)
- **Response Status**: 429 Too Many Requests

### Error Response Format
```http
HTTP/1.1 401 Unauthorized
Content-Type: application/json

{
  "error": {
    "code": "401",
    "message": "Access denied due to invalid subscription key or wrong API endpoint."
  }
}
```

---

## 2. OpenAI TTS API (/v1/audio/speech)

### Base URL
- **API Endpoint**: `https://api.openai.com/v1/audio/speech`

### Endpoints

#### Text-to-Speech Conversion
- **Endpoint**: `POST /v1/audio/speech`
- **HTTP Method**: POST
- **Request Headers**:
  - `Authorization`: `Bearer YOUR_API_KEY`
  - `Content-Type`: `application/json`

**Request Body (JSON):**
```json
{
  "model": "tts-1",
  "input": "The quick brown fox jumped over the lazy dog.",
  "voice": "alloy",
  "response_format": "mp3",
  "speed": 1.0
}
```

**Parameters:**
- `model`: TTS model (required, "tts-1" or "tts-1-hd")
- `input`: Text to synthesize (required, max 4096 characters)
- `voice`: Voice identifier (required)
- `response_format`: Audio format (optional, default: mp3)
- `speed`: Speech rate (optional, 0.25 to 4.0, default: 1.0)

#### List Available Voices
- **Endpoint**: `GET /v1/audio/voices`
- **HTTP Method**: GET
- **Request Headers**:
  - `Authorization`: `Bearer YOUR_API_KEY`

**Response (JSON array):**
```json
[
  {
    "id": "alloy",
    "name": "Alloy",
    "gender": "male"
  },
  {
    "id": "echo",
    "name": "Echo",
    "gender": "male"
  },
  {
    "id": "fable",
    "name": "Fable",
    "gender": "male"
  },
  {
    "id": "onyx",
    "name": "Onyx",
    "gender": "male"
  },
  {
    "id": "nova",
    "name": "Nova",
    "gender": "female"
  },
  {
    "id": "shimmer",
    "name": "Shimmer",
    "gender": "female"
  }
]
```

### Response Format
- **Audio Response**: Binary audio data (MP3, opus, aac, or flac format)
- **Content-Type**: `audio/mpeg` (or appropriate audio type)

**Example cURL Request:**
```bash
curl https://api.openai.com/v1/audio/speech \
  -H "Authorization: Bearer YOUR_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "tts-1",
    "input": "Today is a wonderful day to build something amazing.",
    "voice": "echo",
    "response_format": "mp3",
    "speed": 0.9
  }' \
  --output speech.mp3
```

### Authentication
- **API Key Authentication**: Use `Authorization: Bearer YOUR_API_KEY` header
- **API keys obtained from**: OpenAI dashboard (https://platform.openai.com/api-keys)

### Rate Limiting
- **Rate Limits**: Varies by plan (free vs. paid)
- **Headers**:
  - `X-RateLimit-Limit`: Total requests per minute/day
  - `X-RateLimit-Remaining`: Remaining requests
  - `X-RateLimit-Reset`: Reset time
  - `Retry-After`: Seconds to wait (on 429 errors)
- **Response Status**: 429 Too Many Requests

### Error Response Format
```http
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "error": {
    "message": "The model 'tts-invalid' does not exist.",
    "type": "invalid_request_error",
    "param": "model",
    "code": null
  }
}
```

**Common Error Types:**
- `invalid_request_error`: Invalid parameters
- `rate_limit_error`: Quota or rate limit exceeded
- `api_error`: Server-side errors
- `authentication_error`: Invalid API key

---

## 3. ElevenLabs TTS API

### Base URL
- **API Base**: `https://api.elevenlabs.io/v1`

### Endpoints

#### Text-to-Speech Conversion
- **Endpoint**: `POST /text-to-speech/{voice_id}`
- **HTTP Method**: POST
- **Request Headers**:
  - `xi-api-key`: Your ElevenLabs API key
  - `Content-Type`: `application/json`

**Request Body (JSON):**
```json
{
  "text": "Hello, this is an example of text to speech using the ElevenLabs API.",
  "voice_settings": {
    "stability": 0.5,
    "similarity_boost": 0.5
  },
  "model_id": "eleven_monolingual_v1"
}
```

**Parameters:**
- `text`: Text to synthesize (required)
- `voice_settings.stability`: Voice stability (0-1, default 0.5)
- `voice_settings.similarity_boost`: Voice similarity to training data (0-1, default 0.5)
- `model_id`: Model identifier (default: "eleven_monolingual_v1")

#### Streaming Text-to-Speech
- **Endpoint**: `POST /text-to-speech/{voice_id}/stream`
- **HTTP Method**: POST
- **Features**: Real-time streaming with chunked transfer encoding
- **Response Header**: `Transfer-Encoding: chunked`

**Python Streaming Example:**
```python
import requests
import io
from pydub import AudioSegment
from pydub.playback import play

API_KEY = "YOUR_API_KEY"
VOICE_ID = "YOUR_VOICE_ID"
TEXT = "Hello, this is a streaming test!"

response = requests.post(
    f"https://api.elevenlabs.io/v1/text-to-speech/{VOICE_ID}/stream",
    headers={
        "xi-api-key": API_KEY,
        "Content-Type": "application/json"
    },
    json={
        "text": TEXT,
        "model_id": "eleven_monolingual_v1"
    },
    stream=True
)

audio_buffer = io.BytesIO()
for chunk in response.iter_content(chunk_size=1024):
    if chunk:
        audio_buffer.write(chunk)
audio_buffer.seek(0)

audio = AudioSegment.from_file(audio_buffer, format="mp3")
play(audio)
```

#### Voice Management

**List All Voices:**
- **Endpoint**: `GET /voices`
- **HTTP Method**: GET

**Response (JSON):**
```json
{
  "voices": [
    {
      "voice_id": "21m00Tcm4TlvDq8ikWAM",
      "name": "Rachel",
      "samples": [],
      "category": "premade",
      "fine_tuning": {
        "model_id": null,
        "is_available": false,
        "language": null
      }
    },
    {
      "voice_id": "AZnzlk1XvdvUeBnXmlld",
      "name": "Domi",
      "samples": [],
      "category": "premade",
      "fine_tuning": {
        "model_id": null,
        "is_available": false,
        "language": null
      }
    },
    {
      "voice_id": "EXAVITQu4vr4xnSDxMaL",
      "name": "Bella",
      "samples": [],
      "category": "premade",
      "fine_tuning": {
        "model_id": null,
        "is_available": false,
        "language": null
      }
    }
  ]
}
```

**Get Voice Details:**
- **Endpoint**: `GET /voices/{voice_id}`
- **HTTP Method**: GET

**Create Custom Voice:**
- **Endpoint**: `POST /voices/add`
- **HTTP Method**: POST
- **Request Body**: Form data with voice name and audio samples

**Delete Custom Voice:**
- **Endpoint**: `DELETE /voices/{voice_id}`
- **HTTP Method**: DELETE

### Response Format
- **Audio Output**: MP3 (default), with various bitrates and sample rates
- **Streaming**: Chunked audio data with `Transfer-Encoding: chunked`

### Authentication
- **API Key Authentication**:
  - Use `xi-api-key` header with your API key
  - Obtain from: ElevenLabs dashboard → Profile → API Key

### Rate Limiting
- **Headers**:
  - `Retry-After`: Seconds to wait before retrying (on 429 errors)
- **Response Status**: 429 Too Many Requests
- **Limits vary by subscription plan**: Free tier has lower limits than paid plans

### Error Response Format
```http
HTTP/1.1 401 Unauthorized
Content-Type: application/json

{
  "detail": "Invalid API key"
}
```

**Common Error Codes:**
- 401: Invalid API key
- 404: Voice not found
- 429: Rate limit exceeded
- 400: Invalid parameters

**Rate Limit Error:**
```http
HTTP/1.1 429 Too Many Requests
Retry-After: 60
Content-Type: application/json

{
  "detail": "Rate limit exceeded"
}
```

---

## Summary

Each TTS service offers unique features:
- **Azure Speech Service**: Comprehensive regional support, SSML with advanced features, wide language/voice selection
- **OpenAI TTS API**: Simple, high-quality voices, easy integration, built on OpenAI's technology
- **ElevenLabs**: Exceptional voice quality, voice cloning, custom voice creation, real-time streaming

All three services follow RESTful API patterns with JSON request bodies and audio responses in common formats like MP3 and WAV.