"""SB-30b B6: summary of one ladder (six pairs of LevelLadder JSON files).

Usage: python analyze.py <dir with FN.json FD.json ND.json FM.json NM.json DM.json> [out.json]
Shares are of decided games (draws apart, D76); 95% Wilson intervals; Bradley-Terry by MM on decided games, Facile = 0,
shown on the Elo scale (400 / ln 10). Cells: stronger starter vs weaker starter, 25 per pair; a cell below 50% is listed.
"""
import json
import math
import sys
from pathlib import Path

LEVELS = ["F", "N", "D", "M"]
PAIRS = ["FN", "ND", "DM", "FD", "NM", "FM"]
TARGET = {"FN": "60-70", "ND": "60-70", "DM": "60-70", "FD": ">=80", "NM": ">=80", "FM": ">95"}


def wilson(w, n, z=1.96):
    if n == 0:
        return (0.0, 0.0)
    p = w / n
    d = 1 + z * z / n
    c = (p + z * z / (2 * n)) / d
    h = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n)) / d
    return (c - h, c + h)


def bradley_terry(results):
    """results: {(i, j): wins of i over j}; returns strengths (log scale) with F = 0."""
    s = {lv: 1.0 for lv in LEVELS}
    for _ in range(2000):
        new = {}
        for i in LEVELS:
            wins = sum(v for (a, b), v in results.items() if a == i)
            den = 0.0
            for j in LEVELS:
                if i == j:
                    continue
                n = results.get((i, j), 0) + results.get((j, i), 0)
                if n:
                    den += n / (s[i] + s[j])
            new[i] = wins / den if den else s[i]
        f = new["F"]
        s = {k: v / f for k, v in new.items()}
    return {k: math.log(v) for k, v in s.items()}


def wld(text):
    parts = text.split(" ")[0].split("-")
    return int(parts[0]), int(parts[1]), int(parts[2])


def main():
    d = Path(sys.argv[1])
    out = {"pairs": {}, "cellsBelowHalf": {}}
    results = {}
    for pair in PAIRS:
        f = d / (pair + ".json")
        if not f.exists():
            continue
        j = json.loads(f.read_text(encoding="utf-8"))
        w, l, dr = j["strongerWins"], j["weakerWins"], j["draws"]
        n = w + l
        lo, hi = wilson(w, n)
        weak, strong = pair[0], pair[1]
        results[(strong, weak)] = w
        results[(weak, strong)] = l
        cells = {}
        for cell, v in j["byCell"].items():
            cw, cl, cd = wld(v)
            cells[cell] = cw / (cw + cl) if cw + cl else None
        below = {c: j["byCell"][c] for c, v in cells.items() if v is not None and v < 0.5}
        out["pairs"][pair] = {
            "games": j["games"], "seeds": j["seeds"], "strongerWins": w, "weakerWins": l, "draws": dr,
            "turnLimit": j.get("turnLimit", 0), "share": round(w / n, 4) if n else None,
            "wilson95": [round(lo, 4), round(hi, 4)], "target": TARGET[pair], "meanTurns": round(j["meanTurns"], 2),
            "byStrongerStarter": j["byStrongerStarter"], "byWeakerStarter": j["byWeakerStarter"],
            "minCell": min((v, c) for c, v in cells.items() if v is not None), "seconds": round(j["seconds"], 1),
        }
        out["cellsBelowHalf"][pair] = below
    if len(results) >= 6:
        bt = bradley_terry(results)
        out["bradleyTerryElo"] = {k: round(v * 400 / math.log(10), 1) for k, v in bt.items()}
    text = json.dumps(out, ensure_ascii=False, indent=1)
    if len(sys.argv) > 2:
        Path(sys.argv[2]).write_text(json.dumps(out, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(text)


if __name__ == "__main__":
    main()
