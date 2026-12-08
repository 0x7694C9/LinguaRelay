# Translation

Translation is a Paper server plugin that translates player chat into each
recipient's preferred language using a LibreTranslate server. Players choose
their language individually, so one chat message can be delivered in different
languages to different players. The original message is still sent to the
server console.

## Requirements

- A Paper server running 26.x
- Java 25 or newer.
- A reachable LibreTranslate server with language detection and translation
  enabled. The server must support the source and target languages you want to
  use. An API key is optional if your LibreTranslate instance requires one.

## Install

1. Download or build `Translation.jar`.
2. Put the jar in the server's `plugins` directory alongside Hexalon.
3. Start or restart the server.
4. Configure the generated `plugins/Translation/config.yml` as needed, then
   restart the server to apply configuration changes.

Translation creates a SQLite database at
`plugins/Translation/translations.db` to save each player's language choice.

## Configure LibreTranslate

The default configuration expects LibreTranslate on the same machine at
`http://localhost:5000`:

```yaml
translation:
  default-language: "en"
  supported-languages:
    en: "English"
    es: "Spanish"
    fr: "French"
    de: "German"
    it: "Italian"
    pt: "Portuguese"
    ru: "Russian"
    ja: "Japanese"
    ko: "Korean"
    zh: "Chinese"

libretranslate:
  url: "http://localhost:5000/translate"
  api_key: ""

debug-mode: false
```

Set `libretranslate.url` to the full `/translate` endpoint reachable from the
Minecraft server. Translation also uses the corresponding `/detect` endpoint
at the same host. Set `api_key` if your LibreTranslate instance requires one.
The configured default language must be present in `supported-languages`.
Language codes in this list are offered to players; ensure your LibreTranslate
instance supports them.

## Use in game

- `/language <code>` or `/lang <code>` — set your preferred language, such as
  `/language es`.
- `/language list` — list configured languages.
- `/language current` — show your current language.
- `/language help` — show language command help.
- `/translation info` — show plugin information.
- `/translation reload` — reload the plugin configuration (requires
  `translation.reload`).

The `translation.language` permission is granted by default. The
`translation.reload` permission is operator-only by default.
