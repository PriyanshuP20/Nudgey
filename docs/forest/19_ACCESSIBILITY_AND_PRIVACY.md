# 19 — Accessibility and Privacy

## Accessibility

- The collection route provides a non-gesture list of every active/completed tree.
- My Forest controls have content descriptions and 46 dp circles; back/recenter/zoom/collection/
  lighting are explicit controls.
- Tree details show text species/stage, sessions and focus time.
- Reduced motion stops the forest frame clock and disables sway/particles.
- **Gaps:** no complete TalkBack order audit, no 200%/RTL pass, no keyboard/D-pad pan, no alpha-mask
  hit testing, and the Canvas scene has no full alternative description beyond the collection.

## Privacy

- No new Android permissions, no location, no network, no analytics payloads.
- Forest data is local; export includes it; delete-all clears all forest tables.
- No account merge or server forest in V1.
- Art provenance/licensing review remains a release gate.
- If cloud sync is added, update privacy/Data Safety and consent before shipping.
