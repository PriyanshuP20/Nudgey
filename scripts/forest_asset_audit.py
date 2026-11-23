#!/usr/bin/env python3
"""Audit Living Forest art assets and enforce the production release gate.

Development builds may use classified prototype art. A release is allowed only
when every production contract has an approved file and an approved licence.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import sys
from collections import Counter
from pathlib import Path

try:
    from PIL import Image
except ImportError:
    print("Pillow is required: python3 -m pip install Pillow", file=sys.stderr)
    raise SystemExit(2)

SPECIES = ["oak", "pine", "maple", "cherry", "willow"]
STAGES = range(6)
ENV = [
    "bird", "butterfly", "daisies", "deer", "fallen_log", "fern", "flower_bush",
    "grass", "ground", "lantern", "leaf", "mushrooms", "rock_cluster", "shadow",
    "squirrel", "sunlight", "vignette",
]
TREE_BUDGET_MIB = 20.0
RUNTIME_BUDGET_MIB = 40.0


def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def runtime_name(eid: str) -> str:
    parts = eid.split(".")
    if eid.startswith("tree.") and ".stage_" in eid:
        return f"forest_{parts[1]}_{parts[2].split('_')[1]}.png"
    if eid.startswith("tree.") and eid.endswith(".lod"):
        return f"forest_{parts[1]}_lod.png"
    if eid.startswith("environment."):
        name = eid.split(".", 1)[1]
        return f"forest_{name}.png" if name in ("ground", "shadow", "sunlight", "vignette") else f"forest_env_{name}.png"
    raise ValueError(eid)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", default=".")
    parser.add_argument("--release", action="store_true", help="Fail unless production art and licences are approved")
    parser.add_argument("--json", action="store_true")
    args = parser.parse_args()
    root = Path(args.root).resolve()
    pack = root / "feature/forest/src/commonMain/composeResources/drawable"
    kit_png = root / "docs/Nudgey_Forest_Kit/art/png"
    kit_webp = root / "docs/Nudgey_Forest_Kit/androidApp/src/main/assets/forest"
    prototype_manifest_path = root / "docs/forest/art/forest_asset_manifest.prototype.json"
    production_spec_path = root / "docs/forest/art/production_assets.json"
    production_manifest_path = root / "docs/forest/art/production_manifest.json"
    licences_path = root / "docs/forest/art/asset_licenses.json"
    kit_manifest_path = kit_webp / "manifest.json"

    errors: list[str] = []
    warnings: list[str] = []
    if not prototype_manifest_path.exists():
        print("Missing prototype manifest; cannot audit classification.", file=sys.stderr)
        return 2
    if not production_spec_path.exists():
        print("Missing production contract; cannot audit release gate.", file=sys.stderr)
        return 2
    prototype = json.loads(prototype_manifest_path.read_text())
    production = json.loads(production_spec_path.read_text())
    licences = json.loads(licences_path.read_text()) if licences_path.exists() else {"assets": []}
    kit_manifest = json.loads(kit_manifest_path.read_text()) if kit_manifest_path.exists() else []
    kit_by_id = {e["id"]: e for e in kit_manifest}
    licence_by_id = {e["id"]: e for e in licences.get("assets", [])}

    if prototype.get("schemaVersion") != 1:
        errors.append("Prototype manifest schemaVersion must be 1")
    if production.get("schemaVersion") != 1:
        errors.append("Production contract schemaVersion must be 1")
    entries = prototype.get("assets", [])
    expected_ids = {
        f"tree.{sp}.stage_{n}.composite" for sp in SPECIES for n in STAGES
    } | {f"tree.{sp}.lod" for sp in SPECIES} | {f"environment.{n}" for n in ENV}
    actual_ids = {e["id"] for e in entries}
    for missing in sorted(expected_ids - actual_ids):
        errors.append(f"Missing prototype entry: {missing}")
    for extra in sorted(actual_ids - expected_ids):
        errors.append(f"Unexpected prototype entry: {extra}")

    decoded_total = 0
    decoded_trees = 0
    approved_runtime = 0
    prototype_count = 0
    for entry in entries:
        eid = entry["id"]
        path = pack / runtime_name(eid)
        if not path.exists():
            errors.append(f"Runtime file missing: {path.relative_to(root)}")
            continue
        try:
            image = Image.open(path)
            image.load()
        except Exception as exc:  # noqa: BLE001
            errors.append(f"Runtime image does not decode: {path.name}: {exc}")
            continue
        rgba = image.convert("RGBA")
        alpha = rgba.getchannel("A").getbbox()
        if alpha is None:
            errors.append(f"No visible alpha content: {path.name}")
        if entry["type"] == "tree_stage" and image.size != (384, 384):
            errors.append(f"{path.name}: expected 384x384, got {image.size}")
        if entry["type"] == "tree_lod" and image.size != (192, 192):
            errors.append(f"{path.name}: expected 192x192, got {image.size}")
        if entry["type"] == "environment":
            kit_entry = kit_by_id.get(f"environment/{eid.split('.',1)[1]}")
            if kit_entry and list(image.size) != kit_entry.get("size"):
                errors.append(f"{path.name}: size {image.size} != manifest {kit_entry.get('size')}")
            if kit_entry is not None and not kit_entry.get("anchor"):
                errors.append(f"{eid}: manifest anchor missing")
        if entry["classification"] != "PROTOTYPE":
            errors.append(f"{eid}: unexpected classification {entry['classification']} for current runtime")
        else:
            prototype_count += 1
        if entry.get("licenseStatus") == "APPROVED":
            approved_runtime += 1
        else:
            warnings.append(f"{eid}: licence status {entry.get('licenseStatus')}")
        decoded = image.width * image.height * 4
        decoded_total += decoded
        if entry["type"] == "tree_stage":
            decoded_trees += decoded
        # Packaged tree stages must still match the known kit source hashes.
        if entry["type"] in ("tree_stage", "tree_lod"):
            source = kit_png / eid.split(".", 1)[1].replace("stage_", "").replace(".composite", "")
            if entry["type"] == "tree_lod":
                source = kit_png / f"trees/{eid.split('.')[1]}/lod.png"
            else:
                sp = eid.split(".")[1]
                stage = eid.split("stage_")[1].split(".")[0]
                source = kit_png / f"trees/{sp}/{stage}.png"
            if source.exists() and sha256(path) != sha256(source):
                warnings.append(f"{path.name}: packaged hash differs from kit PNG source")

    # Starter pack and generated composite assets. These are separate from the
    # legacy 384px atlas entries above but are still runtime assets and must be
    # classified and licence-reviewed before release.
    starter_source = root / "docs/LivingForest_2_5D_Starter_Assets/composeResources/drawable"
    generated_names = [
        "forest_backdrop_day.png",
        "forest_canopy_oak.png",
        "forest_canopy_willow.png",
        "forest_canopy_cherry.png",
    ]
    starter_count = 0
    starter_present = 0
    starter_decoded = 0
    starter_sources = sorted(starter_source.glob("*.png")) if starter_source.exists() else []
    for source in starter_sources:
        runtime = pack / source.name
        starter_count += 1
        if not runtime.exists():
            errors.append(f"Starter runtime file missing: {runtime.relative_to(root)}")
            continue
        try:
            with Image.open(runtime) as image:
                image.load()
            with Image.open(source) as source_image:
                source_image.load()
                if image.size != source_image.size:
                    errors.append(f"Starter size mismatch: {runtime.name}")
        except Exception as exc:  # noqa: BLE001
            errors.append(f"Starter image failed to decode: {runtime.name}: {exc}")
            continue
        starter_present += 1
        starter_decoded += image.width * image.height * 4
    for name in generated_names:
        runtime = pack / name
        starter_count += 1
        if not runtime.exists():
            errors.append(f"Generated runtime file missing: {runtime.relative_to(root)}")
            continue
        try:
            with Image.open(runtime) as image:
                image.load()
        except Exception as exc:  # noqa: BLE001
            errors.append(f"Generated image failed to decode: {name}: {exc}")
            continue
        starter_present += 1
        starter_decoded += image.width * image.height * 4
    if starter_sources:
        warnings.append(
            f"Starter pack: {starter_present}/{starter_count} present, all PROTOTYPE/UNREVIEWED"
        )
    decoded_total += starter_decoded

    # Manifest anchors and source files.
    for entry in entries:
        if entry["type"] in ("tree_stage", "tree_lod"):
            sp = entry.get("species")
            stage = entry.get("stage")
            key = f"trees/{sp}/{stage}" if entry["type"] == "tree_stage" else f"trees/{sp}/lod"
            kit_entry = kit_by_id.get(key)
            if not kit_entry:
                errors.append(f"Kit manifest missing {key}")
                continue
            anchor = kit_entry.get("anchor")
            if not anchor or abs(anchor[0] - 0.5) > 0.001 or abs(anchor[1] - 0.92) > 0.002:
                errors.append(f"{key}: invalid root anchor {anchor}")
            webp_path = kit_webp / kit_entry["path"]
            if not webp_path.exists():
                errors.append(f"Kit runtime file missing: {kit_entry['path']}")
            else:
                try:
                    with Image.open(webp_path) as webp:
                        webp.load()
                        if list(webp.size) != kit_entry.get("size"):
                            errors.append(f"{kit_entry['path']}: decode size mismatch")
                except Exception as exc:  # noqa: BLE001
                    errors.append(f"{kit_entry['path']}: decode failed: {exc}")

    # Production contract and gate.
    production_assets = production.get("assets", [])
    authored = 0
    missing_by_type: Counter[str] = Counter()
    production_manifest = {}
    if production_manifest_path.exists():
        production_manifest = json.loads(production_manifest_path.read_text())
    approved_ids = {
        e["id"] for e in production_manifest.get("assets", [])
        if e.get("classification") == "APPROVED_PRODUCTION" and e.get("licenseStatus") == "APPROVED"
    }
    if production_manifest and production_manifest.get("schemaVersion") != 1:
        errors.append("Production manifest schemaVersion must be 1")
    for asset in production_assets:
        asset_path = root / asset["path"]
        if not asset_path.exists() or asset["id"] not in approved_ids:
            missing_by_type[asset["type"]] += 1
            continue
        if asset["type"] == "tree_rig":
            try:
                rig = json.loads(asset_path.read_text())
                if rig.get("status") != "AUTHORED":
                    errors.append(f"{asset['id']}: rig status must be AUTHORED")
                if not rig.get("nodes"):
                    errors.append(f"{asset['id']}: rig has no branch nodes")
                if rig.get("groundAnchor") != [0.5, 0.92]:
                    errors.append(f"{asset['id']}: rig ground anchor mismatch")
            except Exception as exc:  # noqa: BLE001
                errors.append(f"{asset['id']}: invalid rig JSON: {exc}")
        if asset["type"] == "tree_selection":
            try:
                selection = json.loads(asset_path.read_text())
                if not selection.get("bounds") and not selection.get("polygon"):
                    errors.append(f"{asset['id']}: selection bounds empty")
            except Exception as exc:  # noqa: BLE001
                errors.append(f"{asset['id']}: invalid selection JSON: {exc}")
        if asset["type"] != "audio" and asset["type"] not in ("tree_rig", "tree_selection"):
            try:
                with Image.open(asset_path) as image:
                    image.load()
                    if asset["requiredWidth"] and list(image.size) != [asset["requiredWidth"], asset["requiredHeight"]]:
                        errors.append(f"{asset['id']}: production dimensions {image.size} != contract")
            except Exception as exc:  # noqa: BLE001
                errors.append(f"{asset['id']}: production file failed to decode: {exc}")
        authored += 1
    missing_production = sum(missing_by_type.values())
    if decoded_trees / 1024 / 1024 > TREE_BUDGET_MIB:
        warnings.append(f"Decoded tree stages exceed {TREE_BUDGET_MIB} MiB")
    if decoded_total / 1024 / 1024 > RUNTIME_BUDGET_MIB:
        warnings.append(f"Decoded runtime pack exceeds {RUNTIME_BUDGET_MIB} MiB")

    unapproved_licences = sum(1 for e in entries if e.get("licenseStatus") != "APPROVED")
    unapproved_licences += starter_count
    release_ok = not errors and not missing_production and unapproved_licences == 0 and prototype.get("releaseApproved") is True

    summary = {
        "root": str(root),
        "runtimeAssets": len(entries) + starter_count,
        "runtimePresent": len(entries) - sum(1 for e in entries if not (pack / runtime_name(e["id"])).exists()) + starter_present,
        "prototypeRuntime": prototype_count + starter_count,
        "approvedRuntime": len(entries) - prototype_count,
        "starterAssets": starter_count,
        "starterPresent": starter_present,
        "starterDecodedMiB": round(starter_decoded / 1024 / 1024, 2),
        "decodedRuntimeMiB": round(decoded_total / 1024 / 1024, 2),
        "decodedTreeStagesMiB": round(decoded_trees / 1024 / 1024, 2),
        "productionRequired": len(production_assets),
        "productionAuthored": authored,
        "productionMissing": missing_production,
        "productionMissingByType": dict(missing_by_type),
        "licencesUnreviewed": unapproved_licences,
        "errors": errors,
        "warnings": warnings,
        "releaseGate": "PASS" if release_ok else "FAIL",
    }
    if args.json:
        print(json.dumps(summary, indent=2))
    else:
        print("Living Forest asset audit")
        print(f"  runtime: {summary['runtimePresent']}/{summary['runtimeAssets']} present, "
              f"{summary['prototypeRuntime']} PROTOTYPE, {summary['approvedRuntime']} APPROVED")
        print(f"  starter/generated: {starter_present}/{starter_count} present, "
              f"{summary['starterDecodedMiB']} MiB decoded")
        print(f"  decoded: {summary['decodedRuntimeMiB']} MiB total, "
              f"{summary['decodedTreeStagesMiB']} MiB legacy tree stages")
        print(f"  production contract: {authored}/{len(production_assets)} authored, "
              f"{missing_production} missing")
        if missing_by_type:
            print("  missing by type: " + ", ".join(f"{k}={v}" for k, v in sorted(missing_by_type.items())))
        print(f"  licences reviewed: {len(entries) + starter_count - unapproved_licences}/{len(entries) + starter_count}")
        print(f"  structural errors: {len(errors)}")
        for error in errors[:20]:
            print(f"    ERROR: {error}")
        if len(errors) > 20:
            print(f"    ... {len(errors) - 20} more")
        for warning in warnings[:10]:
            print(f"    warning: {warning}")
        print(f"  release gate: {summary['releaseGate']}")
    if args.release:
        if release_ok:
            return 0
        print("RELEASE GATE FAILED: production artwork/licences are not complete.", file=sys.stderr)
        return 1
    return 0 if not errors else 1


if __name__ == "__main__":
    raise SystemExit(main())
