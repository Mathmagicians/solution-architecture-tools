---
type: Story
labels: trench
priority: High
assignee: @Greta.Gnome
components: Shoring, Water Works
is blocked by: TRENCH-2
---
# Build the ladder

One pipeline for every service, as [ADR001](https://your-site.atlassian.net/wiki/spaces/TRENCH) decides.

1. The pipeline runs `make check`.
2. A red check stops the merge.

```yaml
steps:
  - run: make check
```
