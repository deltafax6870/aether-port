#!/usr/bin/env python3
"""Fetch only locked publisher artifacts; verify bytes before using dependencies."""
from pathlib import Path
import hashlib
import json
import urllib.parse
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
LOCK = json.loads((ROOT / 'tools/dependencies.json').read_text())

def checked_path(relative):
    path = (ROOT / relative).resolve()
    if not path.is_relative_to(ROOT / '.local'):
        raise ValueError('Dependency destination must stay in the ignored local directory')
    return path

def valid(path, algorithm, expected):
    return path.is_file() and hashlib.new(algorithm, path.read_bytes()).hexdigest() == expected

def download(url, path, algorithm, expected):
    if valid(path, algorithm, expected):
        return
    parsed = urllib.parse.urlparse(url)
    if parsed.scheme != 'https' or parsed.hostname != 'cdn.modrinth.com':
        raise ValueError('Unexpected publisher artifact host')
    request = urllib.request.Request(url, headers={'User-Agent': 'native-port-reproducible-build/1'})
    with urllib.request.urlopen(request, timeout=180) as response:
        data = response.read()
    if hashlib.new(algorithm, data).hexdigest() != expected:
        raise ValueError('Publisher artifact checksum mismatch')
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_suffix(path.suffix + '.part')
    temporary.write_bytes(data)
    temporary.replace(path)

for entry in LOCK['artifacts']:
    download(entry['url'], checked_path(entry['destination']), 'sha512', entry['sha512'])

parent = LOCK.get('dependency_archive')
if parent and any(not valid(checked_path(e['destination']), 'sha256', e['sha256']) for e in parent['extract']):
    archive = checked_path('.local/download-cache/' + parent['file'])
    download(parent['url'], archive, 'sha512', parent['sha512'])
    with zipfile.ZipFile(archive) as source:
        for entry in parent['extract']:
            matches = [n for n in source.namelist() if n.startswith('META-INF/jarjar/') and Path(n).name == entry['file']]
            if len(matches) != 1:
                raise ValueError('Expected exactly one nested dependency')
            data = source.read(matches[0])
            if hashlib.sha256(data).hexdigest() != entry['sha256']:
                raise ValueError('Nested dependency checksum mismatch')
            target = checked_path(entry['destination'])
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)

print('Locked publisher dependencies verified; no game server was started.')
