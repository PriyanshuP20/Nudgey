#!/usr/bin/env python3
"""Validate Android distribution tags and resolve the build/distribution route.

This module is the single source of truth for the tag matrix. The workflow and
tests both use it; no tag value is ever interpolated into a shell command.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Any

MAX_VERSION_CODE = 2_100_000_000
MAX_TAG_LENGTH = 200

_SEMVER = r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)"
_TAG_RE = re.compile(
    rf"^(?P<flavour>[a-z][a-z0-9]*)-"
    rf"(?P<build_type>debug|release)-"
    rf"(?P<signing>signed|unsigned)-"
    rf"v(?P<version>{_SEMVER})\Z"
)
_VERSION_RE = re.compile(rf"^{_SEMVER}\Z")
DEFAULT_GRADLE_PROPERTIES = Path(__file__).resolve().parents[2] / "gradle.properties"
_GRADLE_CODE_RE = re.compile(r"^nudgey\.versionCode\s*=\s*([0-9]+)\s*$", re.MULTILINE)
_GRADLE_NAME_RE = re.compile(r"^nudgey\.versionName\s*=\s*(\S+)\s*$", re.MULTILINE)

# Central routing table. Adding a flavour here does NOT grant Play publishing;
# publish_eligible is computed only for prod/release/signed/AAB.
FLAVOURS: dict[str, dict[str, Any]] = {
    "prod": {
        "package_name": "com.littlebridge.nudgey",
        "app_slug": "nudgey",
        "publishing": {
            "track_variable": "GOOGLE_PLAY_CLOSED_TRACK",
        },
        "variants": {
            ("release", "signed"): {"artifact_type": "aab", "gradle_task": "bundleRelease"},
            ("release", "unsigned"): {"artifact_type": "apk", "gradle_task": "assembleRelease"},
            ("debug", "signed"): {"artifact_type": "apk", "gradle_task": "assembleDebug"},
            ("debug", "unsigned"): {"artifact_type": "apk", "gradle_task": "assembleDebug"},
        },
    },
}


class TagError(ValueError):
    """The tag is not a supported distribution tag."""


class VersionError(ValueError):
    """The version is not a strict semantic version or cannot be encoded."""


@dataclass(frozen=True)
class Distribution:
    tag: str
    flavour: str
    build_type: str
    signing: str
    version_name: str
    version_code: int
    artifact_type: str
    gradle_task: str
    package_name: str
    app_slug: str
    publish_eligible: bool
    artifact_filename: str


@dataclass(frozen=True)
class GradleVersion:
    version_name: str
    version_code: int


def validate_version_code(code: Any) -> int:
    if isinstance(code, bool) or not isinstance(code, int):
        raise VersionError("version code must be an integer")
    if code <= 0:
        raise VersionError("version code must be positive")
    if code > MAX_VERSION_CODE:
        raise VersionError(
            f"version code {code} exceeds the Android maximum {MAX_VERSION_CODE}"
        )
    return code


def read_gradle_version(path: str | Path = DEFAULT_GRADLE_PROPERTIES) -> GradleVersion:
    """Read the release version from the tagged commit's gradle.properties.

    The version code is a manually incremented counter, not a function of the
    semantic version. Rerunning the same tag therefore reuses the same code.
    """
    path = Path(path)
    try:
        text = path.read_text(encoding="utf-8")
    except OSError as error:
        raise VersionError(f"could not read {path}: {error}") from error
    code_match = _GRADLE_CODE_RE.search(text)
    if code_match is None:
        raise VersionError(f"nudgey.versionCode is missing from {path}")
    name_match = _GRADLE_NAME_RE.search(text)
    if name_match is None:
        raise VersionError(f"nudgey.versionName is missing from {path}")
    name = name_match.group(1)
    if not _VERSION_RE.fullmatch(name):
        raise VersionError(
            f"nudgey.versionName must be strict MAJOR.MINOR.PATCH without leading zeros: {name!r}"
        )
    return GradleVersion(
        version_name=name,
        version_code=validate_version_code(int(code_match.group(1))),
    )


def parse_tag(
    tag: str,
    version_code: int | None = None,
    previous_version_code: int | None = None,
    tag_merged: bool = False,
) -> Distribution:
    if not isinstance(tag, str) or not tag:
        raise TagError("tag is required")
    if len(tag) > MAX_TAG_LENGTH:
        raise TagError(f"tag is longer than {MAX_TAG_LENGTH} characters")
    if any(character in tag for character in ("\n", "\r", "\0")):
        raise TagError("tag contains control characters")

    match = _TAG_RE.fullmatch(tag)
    if not match:
        raise TagError(
            "tag must match <flavour>-<release|debug>-<signed|unsigned>-vMAJOR.MINOR.PATCH"
        )

    flavour = match.group("flavour")
    build_type = match.group("build_type")
    signing = match.group("signing")
    version_name = match.group("version")
    version_match = _VERSION_RE.fullmatch(version_name)
    if version_match is None:
        raise TagError("tag version must be strict MAJOR.MINOR.PATCH")
    if int(version_match.group(2)) > 999 or int(version_match.group(3)) > 999:
        raise TagError(
            "minor and patch must be between 0 and 999"
        )

    config = FLAVOURS.get(flavour)
    if config is None:
        raise TagError(f"Unsupported flavour: {flavour}")

    variant = config["variants"].get((build_type, signing))
    if variant is None:
        raise TagError(f"Unsupported build type/signing combination: {build_type}/{signing}")

    try:
        resolved_code = (
            read_gradle_version().version_code
            if version_code is None
            else validate_version_code(version_code)
        )
    except VersionError as error:
        raise TagError(str(error)) from error
    artifact_type = variant["artifact_type"]
    publish_eligible = (
        flavour == "prod"
        and build_type == "release"
        and signing == "signed"
        and artifact_type == "aab"
        and config["publishing"]["track_variable"] == "GOOGLE_PLAY_CLOSED_TRACK"
    )
    if previous_version_code is not None:
        previous = validate_version_code(previous_version_code)
        # A tag already contained in main has been released (or is being
        # rebuilt/rerun). Its committed code is frozen, so the +1 gate only
        # applies to new release tags; Play preflight still rejects any upload
        # at or below the highest accepted code.
        if publish_eligible and not tag_merged:
            expected = previous + 1
            if expected > MAX_VERSION_CODE:
                raise VersionError(
                    f"previous version code {previous} cannot be incremented "
                    "within the Android maximum"
                )
            if resolved_code != expected:
                raise VersionError(
                    f"version code {resolved_code} must be exactly {expected} "
                    f"(previous {previous} + 1); pass --tag-merged for an "
                    "already-released tag rerun"
                )

    result = Distribution(
        tag=tag,
        flavour=flavour,
        build_type=build_type,
        signing=signing,
        version_name=version_name,
        version_code=resolved_code,
        artifact_type=artifact_type,
        gradle_task=variant["gradle_task"],
        package_name=config["package_name"],
        app_slug=config["app_slug"],
        publish_eligible=publish_eligible,
        artifact_filename="",
    )
    return Distribution(**{**asdict(result), "artifact_filename": artifact_filename(result)})


def artifact_filename(config: Distribution) -> str:
    return (
        f"{config.app_slug}-{config.flavour}-{config.build_type}-"
        f"{config.signing}-v{config.version_name}.{config.artifact_type}"
    )


def _print_json(payload: dict[str, Any]) -> None:
    print(json.dumps(payload, sort_keys=True, separators=(",", ":")))


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    subparsers = parser.add_subparsers(dest="command", required=True)

    parse_parser = subparsers.add_parser("parse", help="validate a tag and print its route")
    parse_parser.add_argument("--tag", required=True)
    parse_parser.add_argument(
        "--version-code-file",
        type=Path,
        default=DEFAULT_GRADLE_PROPERTIES,
        help="gradle.properties read for nudgey.versionCode/versionName",
    )
    parse_parser.add_argument(
        "--previous-version-code-file",
        type=Path,
        default=None,
        help="previous release gradle.properties; publish tags must be exactly its code + 1",
    )
    parse_parser.add_argument(
        "--tag-merged",
        action="store_true",
        help="tag commit is already contained in main; allow a rerun to reuse its code",
    )

    args = parser.parse_args(argv)
    try:
        if args.command == "parse":
            gradle_version = read_gradle_version(args.version_code_file)
            previous_version_code = (
                read_gradle_version(args.previous_version_code_file).version_code
                if args.previous_version_code_file is not None
                else None
            )
            result = parse_tag(
                args.tag,
                version_code=gradle_version.version_code,
                previous_version_code=previous_version_code,
                tag_merged=args.tag_merged,
            )
            if gradle_version.version_name != result.version_name:
                raise VersionError(
                    f"tag version {result.version_name} does not match "
                    f"nudgey.versionName={gradle_version.version_name} in {args.version_code_file}"
                )
            _print_json(asdict(result))
            return 0
    except (TagError, VersionError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 2
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
