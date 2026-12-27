#!/usr/bin/env python3
"""Stamp every game script in play/index.html with a content version (?v=<hash>).

The server caches versioned scripts for a year, so a returning player loads the game without re-checking
thirty files, and a changed script gets a new URL at once. Run after editing any client script:
python3 scripts/version_scripts.py  (version_art.py runs it too). ScriptVersionsTest fails if a stamp is stale.
"""
import hashlib, os, re

ROOT = os.path.join(os.path.dirname(__file__), '..', 'resources', 'static')
INDEX = os.path.join(ROOT, 'play', 'index.html')


def main():
    html = open(INDEX, encoding='utf-8').read()
    n = 0
    def stamp(m):
        nonlocal n
        path = m.group(1)
        disk = os.path.join(ROOT, path.lstrip('/'))
        if not os.path.exists(disk):
            return m.group(0)
        n += 1
        data = open(disk, 'rb').read()
        if b'\r\n' in data:  # git stores LF, so a CRLF copy would get a stamp that is wrong everywhere else
            data = data.replace(b'\r\n', b'\n')
            open(disk, 'wb').write(data)
        return '<script src="' + path + '?v=' + hashlib.sha1(data).hexdigest()[:10] + '">'
    out = re.sub(r'<script src="(/play/[A-Za-z0-9_./-]+\.js)(?:\?v=[0-9a-f]*)?">', stamp, html)
    open(INDEX, 'w', encoding='utf-8', newline='\n').write(out)
    print(f'{n} scripts versioned')


if __name__ == '__main__':
    main()
