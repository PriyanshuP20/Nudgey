#!/usr/bin/env python3
"""Find exactly one built APK/AAB and copy it to a predictable distribution path."""

from __future__ import annotations

import argparse
import shutil
import sys
from pathlib import Path


class ArtifactError(RuntimeError):
    """The build output does not contain exactly one expected artifact."""


def find_artifact(outputs_dir: Path, artifact_type: str) -> Path:
    if artifact_type not in {"apk", "aab"}:
        raise ArtifactError(f"Unsupported artifact type: {artifact_type}")
    extension = f".{artifact_type}"
    candidates = sorted(
        path
        for path in outputs_dir.rglob(f"*{extension}")
        if path.is_file() and path.suffix.lower() == extension
    )
    label = artifact_type.upper()
    if not candidates:
        raise ArtifactError(f"Expected exactly one {label} under {outputs_dir}, found 0")
    if len(candidates) > 1:
        listing = "\n".join(f"  - {path}" for path in candidates)
        raise ArtifactError(
            f"Expected exactly one {label} under {outputs_dir}, found {len(candidates)}:\n{listing}"
        )
    return candidates[0]


def copy_artifact(source: Path, destination: Path) -> Path:
    destination.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(source, destination)
    return destination


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--outputs", required=True, type=Path)
    parser.add_argument("--type", required=True, choices=("apk", "aab"))
    parser.add_argument("--dest", required=True, type=Path)
    args = parser.parse_args(argv)
    try:
        source = find_artifact(args.outputs, args.type)
        copied = copy_artifact(source, args.dest)
    except ArtifactError as error:
        print(f"error: {error}", file=sys.stderr)
        return 2
    print(copied)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
