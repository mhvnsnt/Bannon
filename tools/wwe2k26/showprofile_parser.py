#!/usr/bin/env python3
"""showprofile_parser.py — parse + write Bannon .showprofile files.

Bannon-defined format, modelled on the decoded .arenaprofile CSV (see
docs/2K26_SHOWS.md). Single-line CSV, ';' terminator. 19 fields:
  [0] ShowProfileStart  [1] version  [2] name  [3] brand  [4] day  [5] arenaKey
  [6] themeSong  [7] slogan  [8] color1  [9] color2  [10] graphics  [11] gm
  [12] participants (|)  [13] card (| of type~a~b~title~main)
  [14] titles (| of title=champion)  [15] mitb
  [16] divisions (| of title:m1+m2)  [17] matchTable (| of type=weight)
  [18] powerRankings (| of roster names, rank order — v1.1; older 18-field
  files still parse, rankings default to participant order)

No real 2K .showprofile exists — 2K keeps shows in save data. This is Bannon's
own portable show file. Mirrors the JS parseShowProfile/writeShowProfile in
the BANNON_CREATE_SHOW_2K26 brick.
"""
import sys

MAGIC = 'ShowProfileStart'
VERSION = '1'
FIELD_COUNT = 19
MIN_FIELD_COUNT = 18  # pre-v1.1 files have 18 fields (no powerRankings); still parse
ESCAPE_CHARS = ',;|~=:+'

DEFAULT_MATCH_TABLE = {'Singles': 3, 'Tag Team': 2, 'Triple Threat': 1,
                       'Fatal 4-Way': 1, 'Elimination': 1, 'Ladder': 1,
                       'Cage': 1, 'Last Man Standing': 1, 'Royal Rumble': 0}


def blank_show():
    return {'name': 'NEW SHOW', 'brand': 'CUSTOM', 'day': 'FRIDAY',
            'arenaKey': 'BUC', 'themeSong': 'bannon_theme', 'slogan': '',
            'color1': '#e31837', 'color2': '#111111', 'graphics': 'DEFAULT',
            'gm': '', 'participants': [], 'card': [], 'titles': [],
            'mitb': '', 'divisions': {}, 'powerRankings': [],
            'matchTable': dict(DEFAULT_MATCH_TABLE)}


def _esc(v):
    for c in ESCAPE_CHARS:
        v = str(v if v is not None else '').replace(c, ' ')
    return str(v if v is not None else '').strip()


def write_showprofile(s):
    f = [MAGIC, VERSION, _esc(s.get('name')), _esc(s.get('brand')),
         _esc(s.get('day')), _esc(s.get('arenaKey')), _esc(s.get('themeSong')),
         _esc(s.get('slogan')), _esc(s.get('color1')), _esc(s.get('color2')),
         _esc(s.get('graphics')), _esc(s.get('gm')),
         '|'.join(_esc(p) for p in s.get('participants', [])),
         '|'.join('~'.join([_esc(m.get('type')), _esc(m.get('a')),
                            _esc(m.get('b')), _esc(m.get('title', '')),
                            '1' if m.get('main') else '0'])
                  for m in s.get('card', [])),
         '|'.join(_esc(t.get('name')) + '=' + _esc(t.get('champion', ''))
                  for t in s.get('titles', [])),
         _esc(s.get('mitb', '')),
         '|'.join(_esc(t) + ':' + '+'.join(_esc(m) for m in members)
                  for t, members in (s.get('divisions') or {}).items()),
         '|'.join(_esc(t) + '=' + str(int(w) or 0)
                  for t, w in (s.get('matchTable') or {}).items()),
         '|'.join(_esc(p) for p in s.get('powerRankings', []))]
    return ','.join(f) + ';'


def parse_showprofile(text):
    fields = text.strip().rstrip(';').split(',')
    if len(fields) < MIN_FIELD_COUNT:
        raise ValueError('bad field count %d (need %d)' % (len(fields), MIN_FIELD_COUNT))
    if fields[0] != MAGIC:
        raise ValueError('bad magic %r' % fields[0])
    s = blank_show()
    s.update({'name': fields[2] or 'NEW SHOW', 'brand': fields[3] or 'CUSTOM',
              'day': fields[4] or 'FRIDAY', 'arenaKey': fields[5] or 'BUC',
              'themeSong': fields[6] or 'bannon_theme', 'slogan': fields[7] or '',
              'color1': fields[8] or '#e31837', 'color2': fields[9] or '#111111',
              'graphics': fields[10] or 'DEFAULT', 'gm': fields[11] or ''})
    s['participants'] = [p for p in fields[12].split('|') if p] if fields[12] else []
    s['card'] = []
    if fields[13]:
        for m in fields[13].split('|'):
            if not m:
                continue
            p = m.split('~')
            s['card'].append({'type': p[0] or 'Singles', 'a': p[1] if len(p) > 1 else '',
                              'b': p[2] if len(p) > 2 else '',
                              'title': p[3] if len(p) > 3 else '',
                              'main': len(p) > 4 and p[4] == '1'})
    s['titles'] = []
    if fields[14]:
        for t in fields[14].split('|'):
            if not t:
                continue
            p = t.split('=', 1)
            s['titles'].append({'name': p[0], 'champion': p[1] if len(p) > 1 else ''})
    s['mitb'] = fields[15] or ''
    s['divisions'] = {}
    if fields[16]:
        for d in fields[16].split('|'):
            if not d:
                continue
            p = d.split(':', 1)
            s['divisions'][p[0]] = [m for m in p[1].split('+') if m] if len(p) > 1 else []
    if fields[17]:
        for w in fields[17].split('|'):
            if not w:
                continue
            p = w.split('=', 1)
            if p[0]:
                s['matchTable'][p[0]] = int(p[1]) if len(p) > 1 and p[1].lstrip('-').isdigit() else 0
    # [18] powerRankings — absent in pre-v1.1 files; default to participant order
    if len(fields) > 18 and fields[18]:
        s['powerRankings'] = [p for p in fields[18].split('|') if p]
    else:
        s['powerRankings'] = list(s['participants'])
    return s


def main():
    if len(sys.argv) < 3 or sys.argv[1] not in ('parse', 'roundtrip'):
        print('usage: showprofile_parser.py parse|roundtrip <file.showprofile>')
        return 2
    text = open(sys.argv[2], encoding='utf-8').read()
    s = parse_showprofile(text)
    print('%s | %s | %s | arena %s | %d participants | %d matches | %d titles'
          % (s['name'], s['brand'], s['day'], s['arenaKey'],
             len(s['participants']), len(s['card']), len(s['titles'])))
    if sys.argv[1] == 'roundtrip':
        out = write_showprofile(s)
        s2 = parse_showprofile(out)
        assert s == s2, 'round-trip mismatch'
        print('round-trip OK')
    return 0


if __name__ == '__main__':
    sys.exit(main())
