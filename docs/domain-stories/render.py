"""Render stories.json to SVG: python3 render.py (no dependencies)."""
import json
from html import escape
from pathlib import Path

HERE = Path(__file__).parent
W, ROW, TOP = 1040, 92, 58
SX, UX, OX = 80, W - 80, W // 2
FA = str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹")
LETTERS = ["الف", "ب", "پ", "ت"]
ICONS = {
    "form": '<rect x="-15" y="-15" width="30" height="30" rx="4"/><path d="M-8-5H8M-8 2H8M-8 9H2"/>',
    "rule": '<circle cx="-3" cy="-3" r="11"/><path d="M5 5L15 15M-8-3L-4 1L3-7"/>',
    "key": '<circle cx="-7" cy="0" r="7"/><path d="M0 0H16M10 0V7M15 0V6"/>',
    "account": '<rect x="-17" y="-13" width="34" height="26" rx="4"/><circle cx="-7" cy="-3" r="4"/>'
               '<path d="M-13 8C-13 2-1 2-1 8M4-4H12M4 3H12"/>',
    "list": '<path d="M-6-10H15M-6 0H15M-6 10H15M-14-10H-12M-14 0H-12M-14 10H-12"/>',
    "task": '<rect x="-14" y="-14" width="28" height="28" rx="5"/><path d="M-7 0L-2 6L8-6"/>',
    "msg": '<path d="M-16-12H16V8H-3L-10 15V8H-16Z"/><path d="M-9-5H9M-9 1H4"/>',
}


def text(x, y, value, size=14, weight=400, color="#1f2937", anchor="middle"):
    return (f'<text x="{x}" y="{y}" font-size="{size}" font-weight="{weight}" fill="{color}" '
            f'text-anchor="{anchor}" direction="rtl">{escape(value)}</text>')


def actor(x, y, label, person):
    shape = ('<circle cx="0" cy="-14" r="11"/><path d="M-20 22C-20-4 20-4 20 22Z"/>' if person else
             '<rect x="-24" y="-22" width="48" height="33" rx="4"/><path d="M-12 21H12M0 11V21M-15-12L-9-6L-15 0M-4 1H6"/>')
    return (f'<g transform="translate({x},{y})" fill="#eef4ff" stroke="#1d4ed8" stroke-width="2.2" '
            f'stroke-linecap="round" stroke-linejoin="round">{shape}</g>' + text(x, y + 44, label, 15, 700))


def arrow(x1, y1, x2, y2):
    """Curve near the actor, straight near the work object so that labels sit on the line."""
    actor_first = abs(x1 - OX) > abs(x2 - OX)
    ax, ay, ox, oy = (x1, y1, x2, y2) if actor_first else (x2, y2, x1, y1)
    knee = OX + (265 if ax > OX else -265)
    mid = (ax + knee) / 2
    if actor_first:
        path = f"M{ax} {ay}C{mid} {ay} {mid} {oy} {knee} {oy}H{ox}"
    else:
        path = f"M{ox} {oy}H{knee}C{mid} {oy} {mid} {ay} {ax} {ay}"
    return f'<path d="{path}" fill="none" stroke="#64748b" stroke-width="1.6" marker-end="url(#a)"/>'


def label(x, y, value, number=None):
    """Verb next to the work object, with the activity number on its right (reading start)."""
    width = len(value.replace("\u200c", "")) * 6.9 + 12
    half = width / 2
    out = f'<rect x="{x - half:.0f}" y="{y - 12}" width="{width:.0f}" height="22" rx="4" fill="#fff"/>'
    out += text(x, y + 4, value, 13, 500, "#334155")
    if number:
        w = 24 if len(number) < 3 else 50
        nx = x + half + w / 2
        out += (f'<rect x="{nx - w / 2:.0f}" y="{y - 12}" width="{w}" height="24" rx="12" fill="#1d4ed8"/>'
                + text(f"{nx:.0f}", y + 5, number, 12, 700, "#fff"))
    return out


def panel(steps, numbers, user, y0):
    height = max(len(steps) * ROW, 104)
    first = y0 + (height - len(steps) * ROW) / 2 + ROW / 2 - 12
    mid = y0 + height / 2 - 12
    used = {s[0] for s in steps} | {s[5] for s in steps}
    lines, marks, objects = "", "", ""
    count = len(steps)
    for i, (who, verb, kind, obj, prep, to) in enumerate(steps):
        y = first + i * ROW
        off = (i - (count - 1) / 2) * 11
        port = {"U": UX - 30, "S": SX + 32}
        edge = {"U": OX + 30, "S": OX - 30}
        spot = {"U": OX + 150, "S": OX - 150}
        lines += arrow(port[who], mid + off, edge[who], y)
        marks += label(spot[who], y, verb, numbers[i])
        if to:
            lines += arrow(edge[to], y, port[to], mid + off)
            marks += label(spot[to], y, prep)
        objects += (f'<g transform="translate({OX},{y})" fill="#fff7ed" stroke="#c2410c" stroke-width="2" '
                    f'stroke-linecap="round" stroke-linejoin="round">{ICONS[kind]}</g>' + text(OX, y + 37, obj, 13.5, 600))
    who = actor(SX, mid, "سامانه", False) if "S" in used else ""
    who += actor(UX, mid, user, True) if "U" in used else ""
    return lines + marks + objects + who, height


def svg(body, height, title):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {height:.0f}" width="{W}" height="{height:.0f}" '
            f'font-family="Vazirmatn, Tahoma, sans-serif"><title>{escape(title)}</title>'
            f'<defs><marker id="a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0L10 5L0 10Z" fill="#64748b"/></marker></defs>'
            f'<rect width="100%" height="100%" fill="#fff"/>{body}</svg>\n')


def main():
    for story in json.loads((HERE / "stories.json").read_text(encoding="utf-8")):
        name = f'داستان {story["id"].lstrip("0").translate(FA)}: {story["title"]}'
        numbers = [str(i + 1).translate(FA) for i in range(len(story["main"]))]
        body, height = panel(story["main"], numbers, story["user"], TOP)
        title = name + " (مسیر اصلی)"
        (HERE / f'story-{story["id"]}-main.svg').write_text(
            svg(text(W - 20, 32, title, 18, 700, anchor="start") + body, TOP + height + 8, title), encoding="utf-8")
        y, body, title = TOP, "", name + " (مسیرهای جایگزین)"
        for k, (condition, at, steps) in enumerate(story["alts"]):
            if k:
                body += f'<path d="M20 {y}H{W - 20}" stroke="#cbd5e1" stroke-dasharray="5 5"/>'
            body += text(W - 20, y + 26, f"{LETTERS[k]}) {condition}؛ انشعاب از فعالیت {at}", 14.5, 600, "#b45309", "start")
            nums = [f"{LETTERS[k]}{str(i + 1).translate(FA)}" for i in range(len(steps))]
            part, height = panel(steps, nums, story["user"], y + 34)
            body += part
            y += 34 + height + 12
        (HERE / f'story-{story["id"]}-alternatives.svg').write_text(
            svg(text(W - 20, 32, title, 18, 700, anchor="start") + body, y, title), encoding="utf-8")


if __name__ == "__main__":
    main()
