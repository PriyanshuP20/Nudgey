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


def version_code_for(version_name: str) -> int:
    if not isinstance(version_name, str) or not version_name:
        raise VersionError("version name is required")
    match = _VERSION_RE.fullmatch(version_name)
    if not match:
        raise VersionError(
            f"version must be strict MAJOR.MINOR.PATCH without leading zeros: {version_name!r}"
        )
    major, minor, patch = (int(value) for value in match.groups())
    if minor > 999 or patch > 999:
        raise VersionError(
            "minor and patch must be between 0 and 999 so the version code is unambiguous"
        )
    code = major * 1_000_000 + minor * 1_000 + patch
    if code <= 0:
        raise VersionError("version code must be positive")
    if code > MAX_VERSION_CODE:
        raise VersionError(
            f"version code {code} exceeds the Android maximum {MAX_VERSION_CODE}"
        )
    return code


def parse_tag(tag: str) -> Distribution:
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

    config = FLAVOURS.get(flavour)
    if config is None:
        raise TagError(f"Unsupported flavour: {flavour}")

    variant = config["variants"].get((build_type, signing))
    if variant is None:
        raise TagError(f"Unsupported build type/signing combination: {build_type}/{signing}")

    try:
        version_code = version_code_for(version_name)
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

    result = Distribution(
        tag=tag,
        flavour=flavour,
        build_type=build_type,
        signing=signing,
        version_name=version_name,
        version_code=version_code,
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

    version_parser = subparsers.add_parser("version-code", help="encode a version as a version code")
    version_parser.add_argument("--version", required=True)

    args = parser.parse_args(argv)
    try:
        if args.command == "parse":
            _print_json(asdict(parse_tag(args.tag)))
            return 0
        if args.command == "version-code":
            _print_json({"version": args.version, "version_code": version_code_for(args.version)})
            return 0
    except (TagError, VersionError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 2
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
