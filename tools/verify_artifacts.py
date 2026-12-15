#!/usr/bin/env python3
"""Verify the distributable JAR and optional TaCZ ZIP after Gradle build."""
from __future__ import annotations

import hashlib
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / "build"
errors: list[str] = []


def require(condition: bool, message: str) -> None:
    if not condition:
        errors.append(message)


def inspect_archive(path: Path) -> set[str]:
    try:
        with zipfile.ZipFile(path) as archive:
            bad = archive.testzip()
            require(bad is None, f"{path.name}: corrupted member {bad}")
            return set(archive.namelist())
    except Exception as exc:
        errors.append(f"{path.name}: cannot read archive: {exc}")
        return set()


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def main() -> int:
    jars = sorted((BUILD / "libs").glob("wildwest-*.jar"))
    gunpacks = sorted((BUILD / "distributions").glob("WildWest-TaCZ-Gunpack.zip"))
    require(len(jars) == 1, f"expected exactly one wildwest JAR, found {len(jars)}")
    require(len(gunpacks) == 1, f"expected exactly one TaCZ gunpack ZIP, found {len(gunpacks)}")
    if errors:
        for error in errors:
            print(f" - {error}")
        return 1

    jar = jars[0]
    jar_members = inspect_archive(jar)
    required_jar = {
        "META-INF/mods.toml",
        "ru/makarkondrayenkosalym/cowboy/WildWestMod.class",
        "ru/makarkondrayenkosalym/cowboy/entity/BanditEntity.class",
        "ru/makarkondrayenkosalym/cowboy/client/renderer/layer/BanditHatLayer.class",
        "assets/cowboy/textures/entity/bandit.png",
        "assets/cowboy/textures/item/prospector_hat.png",
        "assets/cowboy/textures/item/morgan_hat.png",
        "assets/cowboy/textures/item/sheriff_hat.png",
        "data/cowboy/recipes/prospector_hat.json",
        "data/cowboy/recipes/morgan_hat.json",
        "data/cowboy/recipes/sheriff_hat.json",
    }
    for member in sorted(required_jar - jar_members):
        errors.append(f"{jar.name}: missing {member}")

    gunpack = gunpacks[0]
    gunpack_members = inspect_archive(gunpack)
    required_gunpack = {
        "gunpack.meta.json",
        "assets/cowboy/gunpack_info.json",
        "assets/cowboy/display/guns/frontier_revolver_display.json",
        "data/cowboy/index/guns/frontier_revolver.json",
        "data/cowboy/data/guns/frontier_revolver_data.json",
        "data/cowboy/recipes/gun/frontier_revolver.json",
        "assets/cowboy/lang/ru_ru.json",
        "assets/cowboy/lang/en_us.json",
    }
    for member in sorted(required_gunpack - gunpack_members):
        errors.append(f"{gunpack.name}: missing {member}")

    data_path = "data/cowboy/data/guns/frontier_revolver_data.json"
    if data_path in gunpack_members:
        with zipfile.ZipFile(gunpack) as archive:
            gun_data = json.loads(archive.read(data_path))
        require(gun_data.get("ammo_amount") == 5, "gunpack: revolver must have five rounds")
        require(gun_data.get("ammo") == "tacz:500mag", "gunpack: unexpected ammunition ID")

    if errors:
        print("ARTIFACT VALIDATION FAILED:")
        for error in errors:
            print(f" - {error}")
        return 1

    print(f"Verified {jar.name} ({jar.stat().st_size:,} bytes, SHA-256 {sha256(jar)})")
    print(f"Verified {gunpack.name} ({gunpack.stat().st_size:,} bytes, SHA-256 {sha256(gunpack)})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
