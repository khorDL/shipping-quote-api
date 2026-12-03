# 04: Save and read Quotes

**What to build:** A sender can read a Quote again by its identifier, with its original price.

**Blocked by:** 01: First quote

**Status:** ready-for-agent

Work split: the author writes the logic.

- [ ] Creating a Quote returns an identifier
- [ ] Reading it returns the stored price and breakdown, without recalculating
- [ ] An unknown identifier returns 404
- [ ] Repeating the same request creates a separate Quote
- [ ] Quotes remain after a restart (H2 saved to a file)
