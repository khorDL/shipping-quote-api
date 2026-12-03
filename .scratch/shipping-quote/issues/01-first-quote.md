# 01: First quote

**What to build:** The project runs, and a sender who is not a Member can request a Quote for Zone A and get a price breakdown, with the Chargeable Weight rounded up.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

Work split: Claude sets up the project and writes failing tests. The author writes the pricing logic.

- [ ] The project builds and tests run with the Maven Wrapper
- [ ] Actual Weight 1.0 kg gives Chargeable Weight 1 kg and final price RM8.00
- [ ] Actual Weight 1.01 kg gives Chargeable Weight 2 kg and final price RM10.00
- [ ] The response shows Chargeable Weight, price before discount, discount and final price
