#!/usr/bin/env python3
"""Offline sanity checks for the mod's packaged resources.

This runs before Gradle so malformed JSON/PNG files fail CI with a useful message.
It intentionally uses only the Python standard library.
"""
from __future__ import annotations

import json
import struct
import sys
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "src" / "main" / "resources"
TACZ = ROOT / "integrations" / "tacz" / "frontier_gunpack"
errors: list[str] = []


def require(condition: bool, message: str) -> None:
    if not condition:
        errors.append(message)


def read_json(path: Path):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:  # report the file and exact parser error in CI
        errors.append(f"{path.relative_to(ROOT)}: invalid JSON: {exc}")
        return None


def png_info(path: Path):
    data = path.read_bytes()
    signature = b"\x89PNG\r\n\x1a\n"
    if not data.startswith(signature):
        errors.append(f"{path.relative_to(ROOT)}: invalid PNG signature")
        return None

    position = len(signature)
    dimensions = None
    seen_end = False
    while position + 12 <= len(data):
        length = struct.unpack(">I", data[position:position + 4])[0]
        chunk_type = data[position + 4:position + 8]
        chunk_end = position + 8 + length
        if chunk_end + 4 > len(data):
            errors.append(f"{path.relative_to(ROOT)}: truncated PNG chunk")
            return None
        payload = data[position + 8:chunk_end]
        expected_crc = struct.unpack(">I", data[chunk_end:chunk_end + 4])[0]
        actual_crc = zlib.crc32(chunk_type + payload) & 0xFFFFFFFF
        if actual_crc != expected_crc:
            errors.append(f"{path.relative_to(ROOT)}: CRC mismatch in {chunk_type.decode('ascii', 'replace')}")
            return None
        if chunk_type == b"IHDR":
            if length != 13:
                errors.append(f"{path.relative_to(ROOT)}: invalid IHDR length")
                return None
            dimensions = struct.unpack(">II", payload[:8])
        if chunk_type == b"IEND":
            seen_end = True
            position = chunk_end + 4
            break
        position = chunk_end + 4

    if not seen_end or position != len(data):
        errors.append(f"{path.relative_to(ROOT)}: missing IEND or trailing bytes")
        return None
    if dimensions is None:
        errors.append(f"{path.relative_to(ROOT)}: missing IHDR")
    return dimensions


def main() -> int:
    require((MAIN / "META-INF" / "mods.toml").is_file(), "missing META-INF/mods.toml")
    require((MAIN / "pack.mcmeta").is_file(), "missing pack.mcmeta")
    require((TACZ / "gunpack.meta.json").is_file(), "missing optional TaCZ gunpack metadata")

    json_paths = sorted(MAIN.rglob("*.json")) + sorted(TACZ.rglob("*.json"))
    parsed = {}
    for path in json_paths:
        parsed[path] = read_json(path)

    png_paths = sorted(MAIN.rglob("*.png")) + sorted(TACZ.rglob("*.png"))
    dimensions = {}
    for path in png_paths:
        info = png_info(path)
        if info:
            dimensions[path.relative_to(ROOT).as_posix()] = info

    # Core hat resources must agree on item IDs, icon files, armour UV dimensions and recipes.
    hats = ("prospector", "morgan", "sheriff")
    ru = read_json(MAIN / "assets/cowboy/lang/ru_ru.json") or {}
    en = read_json(MAIN / "assets/cowboy/lang/en_us.json") or {}
    for locale_name, locale in (("ru_ru", ru), ("en_us", en)):
        for key in ("item.cowboy.prospector_hat", "item.cowboy.morgan_hat", "item.cowboy.sheriff_hat"):
            require(bool(locale.get(key)), f"{locale_name} is missing translation {key}")
        for index in range(4):
            key = f"message.cowboy.bandit_shout.{index}"
            require(bool(locale.get(key)), f"{locale_name} is missing translation {key}")

    for hat in hats:
        model_path = MAIN / f"assets/cowboy/models/item/{hat}_hat.json"
        item_model = read_json(model_path) or {}
        texture_id = (item_model.get("textures") or {}).get("layer0", "")
        if texture_id and ":" in texture_id:
            namespace, resource_path = texture_id.split(":", 1)
            texture_path = MAIN / "assets" / namespace / "textures" / f"{resource_path}.png"
        else:
            texture_path = None
        require(texture_path is not None and texture_path.is_file(),
                f"{hat}: item model points to a missing icon texture")
        icon_key = f"src/main/resources/assets/cowboy/textures/item/{hat}_hat.png"
        armor_key = f"src/main/resources/assets/cowboy/textures/models/armor/{hat}_layer_1.png"
        require(dimensions.get(icon_key) == (32, 32), f"{hat}: item icon must be a valid 32x32 PNG")
        require(dimensions.get(armor_key) == (64, 32), f"{hat}: armour UV texture must be a valid 64x32 PNG")

        recipe = read_json(MAIN / f"data/cowboy/recipes/{hat}_hat.json") or {}
        result_id = ((recipe.get("result") or {}).get("item"))
        require(result_id == f"cowboy:{hat}_hat", f"{hat}: recipe result does not match its registered item")

    require(dimensions.get("src/main/resources/assets/cowboy/textures/entity/bandit.png") == (64, 64),
            "bandit entity texture must be a valid 64x64 PNG")

    pack_display = read_json(TACZ / "assets/cowboy/display/guns/frontier_revolver_display.json") or {}
    pack_index = read_json(TACZ / "data/cowboy/index/guns/frontier_revolver.json") or {}
    pack_data = read_json(TACZ / "data/cowboy/data/guns/frontier_revolver_data.json") or {}
    pack_recipe = read_json(TACZ / "data/cowboy/recipes/gun/frontier_revolver.json") or {}
    require(pack_index.get("type") == "pistol", "TaCZ index must register the Frontier Revolver as a pistol")
    require((pack_index.get("display") or "").startswith("cowboy:"), "TaCZ index display must use cowboy namespace")
    require(pack_data.get("ammo_amount") == 5, "Frontier Revolver must match the five-round Taurus 500 cylinder")
    require(pack_data.get("extended_mag_ammo_amount") == [5, 5, 5],
            "Frontier Revolver extended magazine capacities must match the five-round model")
    require(pack_data.get("ammo") == "tacz:500mag", "Frontier Revolver must use a registered TaCZ ammunition ID")
    require(pack_recipe.get("type") == "tacz:gun_smith_table_crafting",
            "Frontier Revolver must use a TaCZ gun smith table recipe")
    require(pack_display.get("model") == "tacz:gun/taurus500_geo",
            "Frontier Revolver must point to the supported TaCZ Taurus 500 model")
    require(pack_display.get("animation") == "tacz:taurus500",
            "Frontier Revolver must use the matching Taurus 500 reload/animation rig")

    if errors:
        print("RESOURCE VALIDATION FAILED:")
        for error in errors:
            print(f" - {error}")
        return 1

    print(f"Validated {len(json_paths)} JSON files and {len(png_paths)} PNG files.")
    print("Validated three hat recipes/models/textures, bandit texture and five-round optional TaCZ gunpack.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
