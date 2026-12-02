---
parent: '[[Welcome]]'
permalink: diploma/inbox
---

```base
views:
  - type: table
    name: Inbox
    filters:
      and:
        - parent == this
        - '!file.name.startsWith("@")'

```