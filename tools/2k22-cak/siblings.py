#!/usr/bin/env python3
"""Sibling / type-change analysis for the 27 gone names, against RAW 2K26 names."""
import csv
import json
import re


def load_tsv(path):
    with open(path) as f:
        return list(csv.DictReader(f, delimiter="\t"))


def base(nm):
    return re.sub(r"\s+\d+\s*$", "", nm).strip().lower()


def main():
    g = json.load(open("cam22-gone.json"))["gone"]
    r26 = load_tsv("cam26.tsv")
    raw26 = [x["name"] for x in r26
             if x["name"] and x["name"].strip().lower() != "tbd"]
    for x in g:
        nm = x["name"]
        sibs = [n for n in raw26
                if base(n) == base(nm) and n.strip().lower() != nm.lower()]
        print(repr(nm), "| raw siblings:", sibs[:8] if sibs else "NONE")
    print()
    for pat in ["Somersault Legdrop", "Venom Strike", "Big Show Comeback",
                "Boxing Down Punch", "Combination Cutter"]:
        print(pat, "->",
              [n for n in raw26 if pat.lower() in n.lower()][:8])


if __name__ == "__main__":
    main()
