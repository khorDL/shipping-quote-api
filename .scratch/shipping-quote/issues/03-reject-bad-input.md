# 03: Reject bad input

**What to build:** A sender who sends invalid or missing values gets a clear message and no Quote.

**Blocked by:** 02: Zones and Members

**Status:** ready-for-agent

Work split: the author writes the logic.

- [ ] Weight of 0 or less returns 400 with a clear message
- [ ] Exactly 30 kg is accepted, and anything over 30 kg returns 400
- [ ] An unknown Zone returns 400
- [ ] A missing required value returns 400
