import re
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
WORKFLOW = ROOT / ".github/workflows/android-distribution.yml"
TEXT = WORKFLOW.read_text()

sys.path.insert(0, str(ROOT / "scripts/ci"))
import android_distribution as distribution  # noqa: E402


def block(start: str, end: str) -> str:
    begin = TEXT.index(start)
    finish = TEXT.index(end, begin)
    return TEXT[begin:finish]


class WorkflowContractTest(unittest.TestCase):
    def test_tag_only_trigger(self):
        self.assertIn("on:\n  push:\n    tags:\n      - 'prod-*'", TEXT)
        self.assertNotIn("pull_request:", TEXT)
        self.assertNotIn("workflow_dispatch:", TEXT)
        self.assertNotIn("branches:", TEXT)

    def test_tag_commit_branch_validation(self):
        self.assertIn("fetch-depth: 0", TEXT)
        self.assertIn("refs/heads/release/*:refs/remotes/origin/release/*", TEXT)
        self.assertIn('git rev-parse --verify "$GITHUB_SHA^{commit}"', TEXT)
        self.assertIn('git branch -r --contains "$TAG_COMMIT"', TEXT)
        self.assertIn('RELEASE_BRANCH="release/${VERSION_NAME//./\\\\.}"', TEXT)
        self.assertIn('grep -Eq "^origin/(main|${RELEASE_BRANCH})$"', TEXT)
        self.assertIn(
            'grep -Eq "^origin/(main|development|${RELEASE_BRANCH})$"', TEXT
        )
        self.assertIn("Publish-eligible tags must be on origin/main", TEXT)
        self.assertIn("Distribution tags must be on origin/main", TEXT)

    def test_publish_tags_require_strict_increment(self):
        validate = block("  validate:", "  build:")
        self.assertIn("Resolve previous release version code", validate)
        self.assertIn("git show origin/main:gradle.properties", validate)
        self.assertIn("--previous-version-code-file", validate)
        self.assertIn('"$RUNNER_TEMP/main-gradle.properties"', validate)
        self.assertIn(
            'git merge-base --is-ancestor "$TAG_COMMIT" origin/main', validate
        )
        self.assertIn('git rev-parse --verify "$GITHUB_SHA^{commit}"', validate)
        self.assertIn("tag_merged=true", validate)
        self.assertIn("TAG_MERGED", validate)
        self.assertIn("--tag-merged", validate)

    def test_expected_jobs_and_timeouts(self):
        for job in ("validate:", "build:", "verify:", "publish:", "summary:"):
            self.assertRegex(TEXT, rf"(?m)^  {re.escape(job)}")
        self.assertEqual(TEXT.count("    timeout-minutes:"), 5)
        self.assertEqual(TEXT.count("runs-on: ubuntu-24.04"), 5)
        self.assertNotIn("runs-on: ubuntu-latest", TEXT)

    def test_release_certificate_is_required_and_validated_before_build(self):
        self.assertIn(
            "ANDROID_UPLOAD_CERT_SHA256 is required for signed release verification",
            TEXT,
        )
        self.assertIn("64-character SHA-256 fingerprint", TEXT)

    def test_all_actions_are_pinned_to_commit_shas(self):
        uses = re.findall(r"^\s*uses:\s*(\S+)(?:\s+.*)?$", TEXT, re.MULTILINE)
        self.assertTrue(uses)
        for action in uses:
            with self.subTest(action=action):
                self.assertRegex(action, r"^[^@]+@[0-9a-f]{40}$")

    def test_least_privilege_permissions(self):
        self.assertIn("permissions:\n  contents: read", TEXT)
        self.assertNotIn(": write", TEXT)

    def test_build_environment_ternary_is_release_signed_only(self):
        self.assertIn(
            "name: ${{ needs.validate.outputs.signing == 'signed' && "
            "needs.validate.outputs.build_type == 'release' && 'android-signing' "
            "|| 'artifact-builds' }}",
            TEXT,
        )

    def test_build_uses_temporary_artifact_and_verify_downloads_it(self):
        build = block("  build:", "  verify:")
        verify = block("  verify:", "  publish:")
        self.assertIn("temp_artifact: ${{ steps.temp_artifact.outputs.name }}", build)
        self.assertIn("name: ${{ steps.temp_artifact.outputs.name }}", build)
        self.assertIn("name: ${{ needs.build.outputs.temp_artifact }}", verify)

    def test_artifact_name_has_one_source(self):
        self.assertEqual(TEXT.count("nudgey-distribution-"), 1)
        self.assertIn(
            "artifact_name: ${{ steps.artifact_name.outputs.artifact_name }}", TEXT
        )
        verify = block("  verify:", "  publish:")
        self.assertIn("name: ${{ needs.validate.outputs.artifact_name }}", verify)
        publish = block("  publish:", "  summary:")
        self.assertIn("name: ${{ needs.validate.outputs.artifact_name }}", publish)

    def test_publish_is_fail_closed_and_internal_testing_only(self):
        publish = block("  publish:", "  summary:")
        self.assertIn("environment: google-play-internal-testing", publish)
        self.assertIn("needs.validate.outputs.publish_eligible == 'true'", publish)
        self.assertIn("needs.verify.result == 'success'", publish)
        self.assertIn("cancel-in-progress: false", publish)
        self.assertIn("tracks: ${{ vars.GOOGLE_PLAY_TRACK }}", publish)
        self.assertIn("status: completed", publish)
        self.assertNotIn("tracks: production", publish)
        self.assertNotIn("track: production", publish)
        self.assertIn("google-github-actions/auth@", publish)
        self.assertIn("r0adkll/upload-google-play@", publish)
        self.assertIn("EXPECTED_PACKAGE", publish)
        self.assertIn("GOOGLE_PLAY_PACKAGE_NAME does not match", publish)
        self.assertIn(
            "serviceAccountJson: ${{ steps.auth.outputs.credentials_file_path }}",
            publish,
        )
        self.assertNotIn("serviceAccountJsonPlainText", publish)
        self.assertNotIn("committedEditId", publish)
        self.assertNotIn("edit_id:", publish)

    def test_preflight_cannot_fail_open_and_runs_before_upload(self):
        publish = block("  publish:", "  summary:")
        preflight = block(
            "      - name: Preflight Play destination and version code",
            "      - name: Upload AAB to Internal Testing",
        )
        self.assertLess(
            publish.index("Preflight Play destination"),
            publish.index("Upload AAB to Internal Testing"),
        )
        self.assertIn("shell: bash", preflight)
        self.assertIn("set -euo pipefail", preflight)
        self.assertIn('data.get("eligible") is not True', preflight)
        self.assertIn("Google Play preflight did not produce eligible=true", preflight)

    def test_publish_rechecks_artifact_digest(self):
        publish = block("  publish:", "  summary:")
        self.assertIn("Verify downloaded artifact checksum", publish)
        self.assertIn("sha256sum --check --status", publish)
        self.assertIn('metadata.get("verified") is not True', publish)
        self.assertIn('metadata.get("artifact_type") != "aab"', publish)
        self.assertIn('metadata.get("signing") != "signed"', publish)
        self.assertIn('metadata.get("sha256") != os.environ["EXPECTED_SHA256"]', publish)

    def test_uploads_are_retryable(self):
        self.assertEqual(TEXT.count("overwrite: true"), 3)

    def test_service_account_is_only_in_publish_job(self):
        before_publish, publish = TEXT.split("  publish:", 1)
        self.assertNotIn("GOOGLE_PLAY_SERVICE_ACCOUNT_JSON", before_publish)
        self.assertIn("GOOGLE_PLAY_SERVICE_ACCOUNT_JSON", publish)

    def test_signing_secrets_are_confined_to_signed_release_steps(self):
        before_signing = TEXT[: TEXT.index("      - name: Prepare release signing")]
        self.assertNotIn("NUDGEY_RELEASE_STORE_BASE64", before_signing)
        signing = block(
            "      - name: Prepare release signing",
            "      - name: Build selected variant",
        )
        self.assertIn(
            "if: needs.validate.outputs.signing == 'signed' && "
            "needs.validate.outputs.build_type == 'release'",
            signing,
        )
        self.assertIn("NUDGEY_RELEASE_STORE_BASE64", signing)
        self.assertIn("keystore_path=$KEYSTORE", signing)
        self.assertNotIn("NUDGEY_RELEASE_STORE_PASSWORD=$STORE_PASSWORD", signing)
        build = block("      - name: Build selected variant", "      - name: Collect artifact")
        self.assertIn("NUDGEY_RELEASE_STORE_PASSWORD:", build)
        self.assertIn("NUDGEY_RELEASE_KEY_PASSWORD:", build)
        self.assertIn('rm -f "$RUNNER_TEMP/nudgey-upload-keystore"', TEXT)
        cleanup = block("      - name: Remove temporary signing material", "  verify:")
        self.assertIn("if: always()", cleanup)
        self.assertIn("rm -f app/google-services.json", cleanup)

    def test_verification_uses_content_and_checksum(self):
        self.assertIn("verify_android_artifact.py", TEXT)
        self.assertIn("--expected-cert-sha256", TEXT)
        self.assertIn("SHA256SUMS", TEXT)
        self.assertIn("metadata.json", TEXT)
        self.assertIn('"$ARTIFACT_FILENAME" > SHA256SUMS', TEXT)

    def test_every_routed_task_is_handled_by_collection(self):
        tasks = {
            variant["gradle_task"]
            for config in distribution.FLAVOURS.values()
            for variant in config["variants"].values()
        }
        collection = block(
            "      - name: Collect artifact and metadata",
            "      - name: Name temporary artifact",
        )
        for task in tasks:
            with self.subTest(task=task):
                self.assertIn(f"{task})", collection)

    def test_build_tools_skips_previews(self):
        self.assertIn("-(alpha|beta|rc)[0-9]*$", TEXT)

    def test_summary_always_runs_and_reports_validate(self):
        summary = TEXT[TEXT.index("  summary:"):]
        self.assertIn("if: always()", summary)
        self.assertIn("GITHUB_STEP_SUMMARY", summary)
        self.assertIn("Tester availability", summary)
        self.assertIn("VALIDATE_RESULT", summary)
        self.assertIn('("validate", "VALIDATE_RESULT")', summary)


if __name__ == "__main__":
    unittest.main()
