# LinguaRelay

LinguaRelay is a Paper server plugin that translates player chat into each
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

1. Download or build `LinguaRelay.jar`.
2. Put the jar in the server's `plugins` directory alongside Hexalon.
3. Start or restart the server.
4. Configure the generated `plugins/LinguaRelay/config.yml` as needed, then
   restart the server to apply configuration changes.

LinguaRelay creates a SQLite database at
`plugins/LinguaRelay/translations.db` to save each player's language choice.

## Configure LibreTranslate

LinguaRelay does not include or host a translation service. Each server owner
must provide a LibreTranslate endpoint, either by running an instance
themselves or using a third party hosted service. The endpoint can be on the
same machine, another machine on the server's network, or an external host.
The Minecraft server must be able to reach it, and any firewall or provider
rules must allow the requests. Use HTTPS for an external service.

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
Minecraft server. For example, an external service might use
`https://translate.example.com/translate`. LinguaRelay also uses the matching
`/detect` endpoint at the same host, so both endpoints must be available. Set
`api_key` if your LibreTranslate instance or provider requires one.

The configured default language must be present in
`supported-languages`. Language codes in this list are offered to players;
ensure your LibreTranslate instance supports them.

## Use in game

**Running the `/linguarelay help` command will show this exact message**

- `/language <code>` or `/lang <code>` — set your preferred language, such as
  `/language es`.
- `/language list` — list configured languages.
- `/language current` — show your current language.
- `/language help` — show language command help.
- `/linguarelay info` — show plugin information.
- `/linguarelay reload` — reload the plugin configuration (requires
  `linguarelay.reload`).

The `linguarelay.language` permission is granted by default. The
`linguarelay.reload` permission is operator-only by default.
