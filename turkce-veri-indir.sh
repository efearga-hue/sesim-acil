#!/usr/bin/env bash
# schematrix/HAS_Disk yayinlarindan yalnizca Turkiye verileri. Gerekli: GitHub CLI (gh auth login)
set -euo pipefail
R=schematrix/HAS_Disk
gh release download maps-tr-2020 -R $R -D veri/harita -p 'osm_turkey_*.mbtiles' -p SHA256SUMS
gh release download route-tr-2026-11 -R $R -D veri/rota
(cd veri/harita && sha256sum -c --ignore-missing SHA256SUMS)
