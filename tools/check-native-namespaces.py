#!/usr/bin/env python3
"""Reject compatibility classes that collide with separately loaded native libraries."""
import sys
import zipfile
from pathlib import Path
for name in sys.argv[1:]:
    path=Path(name)
    with zipfile.ZipFile(path) as archive:
        forbidden=[entry for entry in archive.namelist() if entry.endswith('.class') and entry.startswith(('net/fabricmc/','io/wispforest/accessories/','com/aetherteam/nitrogen/'))]
    if forbidden:
        raise SystemExit('Foreign API namespace in '+path.name+': '+', '.join(forbidden))
    print(path.name+': compatibility helpers remain in the mod-owned namespace')
if len(sys.argv)<2:
    raise SystemExit('Pass one or more production JAR paths')
