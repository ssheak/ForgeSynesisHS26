``` mermaid
flowchart TD
A([Start])
B[Read BibEntry fields]
C[Convert LaTeX to Unicode]
D[Determine readable entry type]
E{Title available?}
F[Append title]
G[Append 'without title']
H{Publisher available?}
I[Append publisher]
J{Year or date available?}
K[Append year or date]
L{Abstract available?}
M[Append abstract]
N[Append 'No abstract available']
O([Return formatted sentence])

    A --> B --> C --> D --> E
    E -->|Yes| F --> H
    E -->|No| G --> H
    H -->|Yes| I --> J
    H -->|No| J
    J -->|Yes| K --> L
    J -->|No| L
    L -->|Yes| M --> O
    L -->|No| N --> O
```
