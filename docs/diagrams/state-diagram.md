```mermaid
stateDiagram-v2
    direction TB

    [*] --> IDLE

    state "IDLE" as IDLE
    state "LOADING" as LOADING
    state "PLAYING" as PLAYING
    state "PAUSED" as PAUSED

    IDLE --> LOADING : Play clicked / start synthesis

    LOADING --> PLAYING : Speech started
    LOADING --> IDLE : Error / show error message
    LOADING --> IDLE : Stop or entry changed

    PLAYING --> PAUSED : Pause clicked / pause speech
    PLAYING --> IDLE : Speech finished / clear highlight
    PLAYING --> IDLE : Stop or entry changed / clear highlight

    PAUSED --> LOADING : Resume clicked / restart from last word
    PAUSED --> IDLE : Stop or entry changed / clear highlight

    note right of IDLE
        No active entry playback.
        Audio tooltips are allowed.
    end note

    note right of PLAYING
        Speech runs in background.
        Current spoken word is highlighted.
        Audio tooltips are ignored.
    end note

    note right of PAUSED
        Last highlighted word stays selected.
        Audio tooltips are ignored.
    end note
```
