# Reassembly note: general_purpose_acts_300_426.clips

GitHub rejects any single file over 100 MB via git push. This file is
132111704 bytes (125.99 MiB), so it is stored as two parts. Concatenate them
in order to recover the original file byte-for-byte.

Original: general_purpose_acts_300_426.clips
  size: 132111704 bytes
  sha256: 0f346fc018d407b7b3704793189411e5226ff439150ba58f9019a10405f8d992

Parts (in this directory):
  general_purpose_acts_300_426.clips.part01 — 66055852 bytes — sha256: de1915b73c9183a2541d06e6051ee0bbe903ce5f707d8bb4ccc56e83095b4f75
  general_purpose_acts_300_426.clips.part02 — 66055852 bytes — sha256: 737ee3c53e5562959ab8bd3e7ae1b9c43497a6ef5bc35a40664a63261f8da396

Reassemble:
  cat general_purpose_acts_300_426.clips.part01 general_purpose_acts_300_426.clips.part02 > general_purpose_acts_300_426.clips
  sha256sum general_purpose_acts_300_426.clips   # must equal 0f346fc018d407b7b3704793189411e5226ff439150ba58f9019a10405f8d992
